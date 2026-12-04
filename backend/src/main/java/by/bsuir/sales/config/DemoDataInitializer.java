package by.bsuir.sales.config;

import by.bsuir.sales.entity.Client;
import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.DealStage;
import by.bsuir.sales.entity.DealStageHistory;
import by.bsuir.sales.entity.Department;
import by.bsuir.sales.entity.KpiType;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.SalesPlan;
import by.bsuir.sales.entity.User;
import by.bsuir.sales.repository.ClientRepository;
import by.bsuir.sales.repository.DealRepository;
import by.bsuir.sales.repository.DealStageHistoryRepository;
import by.bsuir.sales.repository.DealStageRepository;
import by.bsuir.sales.repository.KpiTypeRepository;
import by.bsuir.sales.repository.SalesPlanRepository;
import by.bsuir.sales.repository.UserRepository;
import by.bsuir.sales.service.KpiCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Демонстрационные данные: менеджеры, клиенты, сделки за 12 месяцев с историей этапов и планы.
 * Выполняется один раз — если в БД ещё нет демо-пользователя {@code petrov}
 * (в том числе поверх базы, созданной старой версией проекта).
 * Отключается свойством app.demo-data.enabled=false.
 */
@Slf4j
@Order(2)
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataInitializer implements CommandLineRunner {

    private final DataInitializer base;
    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final DealRepository dealRepository;
    private final DealStageRepository stageRepository;
    private final DealStageHistoryRepository historyRepository;
    private final KpiTypeRepository kpiTypeRepository;
    private final SalesPlanRepository planRepository;

    /** Фиксированное зерно — одинаковые данные при каждом развёртывании. */
    private final Random random = new Random(2026);

    @Override
    @Transactional
    public void run(String... args) {
        // Маркер «демо уже создано» — пользователь petrov. Проверять «нет ни одной сделки» нельзя:
        // в БД, созданной старой версией проекта, могли быть сделки, и тогда демо не появлялось вовсе.
        if (userRepository.findByLogin("petrov").isPresent()) {
            return;
        }
        log.info("Заполнение демонстрационными данными...");

        var managerRole = base.role("MANAGER");
        Department corporate = base.department("Отдел корпоративных продаж");
        Department retail = base.department("Отдел розничных продаж");
        User head = userRepository.findByLogin("head").orElseThrow();
        LocalDate today = LocalDate.now();

        List<Manager> managers = List.of(
                base.ensureManager(userRepository.findByLogin("manager").orElseThrow(), corporate,
                        "Ведущий менеджер по продажам", today.minusYears(3)),
                base.ensureManager(base.createUserIfMissing("petrov", "Петров Алексей Викторович",
                        "petrov@sales.by", managerRole), corporate, "Менеджер по продажам", today.minusYears(2)),
                base.ensureManager(base.createUserIfMissing("sidorova", "Сидорова Анна Сергеевна",
                        "sidorova@sales.by", managerRole), retail, "Менеджер по продажам", today.minusMonths(18)),
                base.ensureManager(base.createUserIfMissing("kozlov", "Козлов Дмитрий Андреевич",
                        "kozlov@sales.by", managerRole), retail, "Младший менеджер по продажам", today.minusMonths(10)));

        List<Client> clients = createClients(managers);

        List<DealStage> stages = stageRepository.findAllByOrderByOrderIndexAsc();
        List<DealStage> openStages = stages.stream().filter(s -> !s.getIsFinal()).toList();
        DealStage won = stageRepository.findFirstByIsFinalTrueAndIsSuccessTrueOrderByOrderIndexAsc().orElseThrow();
        DealStage lost = stageRepository.findFirstByIsFinalTrueAndIsSuccessFalseOrderByOrderIndexAsc().orElseThrow();

        // Индивидуальная «сила» менеджеров: средний чек и вероятность выигрыша
        double[] winRate = {0.68, 0.55, 0.62, 0.45};
        int[] avgAmount = {42_000, 30_000, 18_000, 12_000};

        List<Deal> deals = new ArrayList<>();
        YearMonth firstMonth = YearMonth.from(today).minusMonths(11);
        for (int i = 0; i < managers.size(); i++) {
            Manager manager = managers.get(i);
            List<Client> ownClients = clients.stream()
                    .filter(c -> c.getManager() == null || c.getManager().getId().equals(manager.getId()))
                    .toList();
            for (YearMonth month = firstMonth; !month.isAfter(YearMonth.from(today)); month = month.plusMonths(1)) {
                int count = 3 + random.nextInt(4);
                for (int k = 0; k < count; k++) {
                    int maxDay = month.equals(YearMonth.from(today)) ? today.getDayOfMonth() : month.lengthOfMonth();
                    LocalDate created = month.atDay(1 + random.nextInt(maxDay));
                    Client client = ownClients.get(random.nextInt(ownClients.size()));
                    deals.add(createDeal(manager, client, created, avgAmount[i], winRate[i],
                            openStages, won, lost, head, today));
                }
            }
        }

        createPlans(managers, deals, today);
        log.info("Демо-данные созданы: {} менеджера, {} клиентов, {} сделок", managers.size(), clients.size(),
                deals.size());
    }

    private List<Client> createClients(List<Manager> managers) {
        String[][] data = {
                {"ООО «ТехноСтрой»", "190123456", "г. Минск, ул. Притыцкого, 29; +375 17 200-10-10"},
                {"ОАО «Белагропром»", "100234567", "г. Минск, пр-т Победителей, 7; +375 17 300-20-20"},
                {"ЗАО «МедТехника»", "190345678", "г. Гомель, ул. Советская, 12; +375 232 50-30-30"},
                {"ООО «ЛогистикПлюс»", "191456789", "г. Брест, ул. Московская, 210; +375 162 40-40-40"},
                {"ЧУП «ДомКомфорт»", "291567890", "г. Гродно, ул. Горького, 80; +375 152 60-50-50"},
                {"ООО «ИнфоСервис»", "192678901", "г. Минск, ул. Немига, 5; info@infoservice.by"},
                {"ОДО «ПромЭнерго»", "690789012", "г. Могилёв, пр-т Мира, 21; +375 222 70-70-70"},
                {"ООО «ЗеленыйСад»", "390890123", "г. Витебск, ул. Ленина, 44; sales@greengarden.by"},
                {"ИП Карпович А. В.", "791901234", "г. Минск, ул. Сурганова, 57; +375 29 123-45-67"},
                {"ООО «АвтоДеталь»", "193012345", "г. Борисов, ул. Чапаева, 3; +375 177 80-80-80"},
        };
        List<Client> result = new ArrayList<>();
        for (int i = 0; i < data.length; i++) {
            var existing = clientRepository.findByUnp(data[i][1]);
            if (existing.isPresent()) {
                result.add(existing.get());
                continue;
            }
            Client client = new Client();
            client.setName(data[i][0]);
            client.setUnp(data[i][1]);
            client.setContactInfo(data[i][2]);
            // Часть клиентов закреплена за менеджерами, часть — общие
            client.setManager(i < 8 ? managers.get(i % managers.size()) : null);
            result.add(clientRepository.save(client));
        }
        return result;
    }

    private Deal createDeal(Manager manager, Client client, LocalDate created, int avgAmount, double winRate,
                            List<DealStage> openStages, DealStage won, DealStage lost, User author,
                            LocalDate today) {
        BigDecimal amount = BigDecimal.valueOf(Math.max(1_000,
                Math.round(avgAmount * (0.4 + random.nextDouble() * 1.4) / 100.0) * 100));

        // Сделки старше ~45 дней как правило закрыты, свежие — чаще в работе
        long age = today.toEpochDay() - created.toEpochDay();
        boolean closed = age > 45 ? random.nextDouble() < 0.92 : random.nextDouble() < age / 60.0;

        DealStage finalStage;
        LocalDate closedDate = null;
        int reachedOpenStages;
        if (closed) {
            finalStage = random.nextDouble() < winRate ? won : lost;
            closedDate = created.plusDays(5 + random.nextInt(35));
            if (closedDate.isAfter(today)) {
                closedDate = today;
            }
            reachedOpenStages = finalStage == won ? openStages.size() : 1 + random.nextInt(openStages.size());
        } else {
            reachedOpenStages = 1 + random.nextInt(openStages.size());
            finalStage = openStages.get(reachedOpenStages - 1);
        }

        Deal deal = new Deal();
        deal.setName(dealName());
        deal.setClient(client);
        deal.setManager(manager);
        deal.setAmount(amount);
        deal.setStage(finalStage);
        deal.setCreatedDate(created);
        deal.setClosedDate(closedDate);
        deal = dealRepository.save(deal);

        // История: проход по открытым этапам и (если закрыта) финальный переход
        LocalDate lastDate = closedDate != null ? closedDate : today;
        long span = Math.max(1, lastDate.toEpochDay() - created.toEpochDay());
        DealStage previous = null;
        for (int s = 0; s < reachedOpenStages; s++) {
            LocalDate date = created.plusDays(span * s / (reachedOpenStages + 1));
            history(deal, previous, openStages.get(s), date, author, s == 0 ? "Сделка создана" : null);
            previous = openStages.get(s);
        }
        if (closed) {
            history(deal, previous, finalStage, closedDate, author,
                    finalStage == won ? "Договор подписан" : "Клиент выбрал другого поставщика");
        }
        return deal;
    }

    private void history(Deal deal, DealStage from, DealStage to, LocalDate date, User author, String comment) {
        DealStageHistory h = new DealStageHistory();
        h.setDeal(deal);
        h.setFromStage(from);
        h.setStage(to);
        h.setChangedAt(LocalDateTime.of(date, java.time.LocalTime.of(9 + random.nextInt(9), random.nextInt(60))));
        h.setChangedByUser(author);
        h.setComment(comment);
        historyRepository.save(h);
    }

    private String dealName() {
        String[] subjects = {"Поставка оборудования", "Внедрение CRM", "Сервисное обслуживание",
                "Поставка комплектующих", "Лицензии ПО", "Монтаж системы", "Годовой контракт",
                "Консалтинг", "Поставка расходных материалов", "Модернизация склада"};
        return subjects[random.nextInt(subjects.length)] + " №" + (100 + random.nextInt(900));
    }

    /**
     * Планы за последние 6 месяцев (выручка и количество успешных сделок, помесячно)
     * и квартальный план по конверсии. Плановые значения подобраны вокруг фактических,
     * чтобы в анализе были и выполненные, и проваленные планы.
     */
    private void createPlans(List<Manager> managers, List<Deal> deals, LocalDate today) {
        KpiType revenue = kpiTypeRepository.findByCode(KpiCalculator.REVENUE).orElseThrow();
        KpiType wonCount = kpiTypeRepository.findByCode(KpiCalculator.WON_COUNT).orElseThrow();
        KpiType conversion = kpiTypeRepository.findByCode(KpiCalculator.CONVERSION).orElseThrow();

        for (Manager manager : managers) {
            List<Deal> own = deals.stream().filter(d -> d.getManager().getId().equals(manager.getId())).toList();

            for (int back = 5; back >= 0; back--) {
                YearMonth month = YearMonth.from(today).minusMonths(back);
                LocalDate start = month.atDay(1);
                LocalDate end = month.atEndOfMonth();
                // Для текущего месяца ориентируемся на результаты прошлого
                var m = KpiCalculator.calculate(own, back == 0 ? start.minusMonths(1) : start,
                        back == 0 ? start.minusDays(1) : end);

                BigDecimal revenuePlan = m.revenue().multiply(BigDecimal.valueOf(0.8 + random.nextDouble() * 0.45))
                        .divide(BigDecimal.valueOf(1000), 0, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(1000));
                if (revenuePlan.signum() <= 0) {
                    revenuePlan = BigDecimal.valueOf(20_000);
                }
                plan(manager, revenue, revenuePlan, start, end);
                plan(manager, wonCount, BigDecimal.valueOf(Math.max(1, m.wonCount() + random.nextInt(3) - 1)),
                        start, end);
            }

            LocalDate quarterStart = LocalDate.of(today.getYear(), ((today.getMonthValue() - 1) / 3) * 3 + 1, 1);
            plan(manager, conversion, BigDecimal.valueOf(55 + random.nextInt(15)), quarterStart,
                    quarterStart.plusMonths(3).minusDays(1));
        }
    }

    private void plan(Manager manager, KpiType type, BigDecimal value, LocalDate start, LocalDate end) {
        SalesPlan plan = new SalesPlan();
        plan.setManager(manager);
        plan.setKpiType(type);
        plan.setPlanValue(value);
        plan.setStartDate(start);
        plan.setEndDate(end);
        planRepository.save(plan);
    }
}
