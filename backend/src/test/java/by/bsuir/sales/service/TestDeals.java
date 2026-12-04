package by.bsuir.sales.service;

import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.DealStage;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.User;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Фабрика тестовых сделок и этапов. */
final class TestDeals {

    static final DealStage OPEN = stage(1, "Квалификация", false, false);
    static final DealStage WON = stage(4, "Успешно закрыта", true, true);
    static final DealStage LOST = stage(5, "Проиграна", true, false);

    private TestDeals() {
    }

    static DealStage stage(int id, String name, boolean isFinal, boolean isSuccess) {
        DealStage s = new DealStage();
        s.setId(id);
        s.setName(name);
        s.setOrderIndex(id);
        s.setIsFinal(isFinal);
        s.setIsSuccess(isSuccess);
        return s;
    }

    static Manager manager(int id, String name) {
        User user = new User();
        user.setId(100 + id);
        user.setFullName(name);
        Manager m = new Manager();
        m.setId(id);
        m.setUser(user);
        m.setIsActive(true);
        return m;
    }

    static Deal deal(Manager manager, DealStage stage, String amount, String created, String closed) {
        Deal d = new Deal();
        d.setManager(manager);
        d.setStage(stage);
        d.setAmount(new BigDecimal(amount));
        d.setCreatedDate(LocalDate.parse(created));
        d.setClosedDate(closed == null ? null : LocalDate.parse(closed));
        return d;
    }
}
