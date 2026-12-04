package by.bsuir.sales.service;

import by.bsuir.sales.dto.KpiMetricsDto;
import by.bsuir.sales.dto.MonthlySalesDto;
import by.bsuir.sales.entity.Deal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * Чистые (без обращения к БД) формулы расчёта KPI.
 * Вынесены отдельно, чтобы их было легко тестировать и переиспользовать.
 *
 * <ul>
 *     <li>Выручка — сумма сделок, успешно закрытых в периоде (по дате закрытия).</li>
 *     <li>Успешные сделки — количество сделок, успешно закрытых в периоде.</li>
 *     <li>Новые сделки — количество сделок, созданных в периоде.</li>
 *     <li>Конверсия, % — успешные / (успешные + проигранные) в периоде × 100.</li>
 *     <li>Средний чек — выручка / количество успешных сделок.</li>
 * </ul>
 */
public final class KpiCalculator {

    public static final String REVENUE = "REVENUE";
    public static final String WON_COUNT = "WON_COUNT";
    public static final String CONVERSION = "CONVERSION";
    public static final String AVG_CHECK = "AVG_CHECK";
    public static final String NEW_DEALS = "NEW_DEALS";

    /** Коды показателей, для которых система умеет считать факт. */
    public static final Set<String> SUPPORTED_CODES = Set.of(REVENUE, WON_COUNT, CONVERSION, AVG_CHECK, NEW_DEALS);

    /** Пороги цветовой индикации выполнения плана. */
    public static final BigDecimal SUCCESS_THRESHOLD = BigDecimal.valueOf(100);
    public static final BigDecimal WARNING_THRESHOLD = BigDecimal.valueOf(80);

    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_WARNING = "WARNING";
    public static final String STATUS_DANGER = "DANGER";

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private KpiCalculator() {
    }

    public static boolean isWon(Deal deal) {
        return deal.getStage() != null
                && Boolean.TRUE.equals(deal.getStage().getIsFinal())
                && Boolean.TRUE.equals(deal.getStage().getIsSuccess());
    }

    public static boolean isLost(Deal deal) {
        return deal.getStage() != null
                && Boolean.TRUE.equals(deal.getStage().getIsFinal())
                && !Boolean.TRUE.equals(deal.getStage().getIsSuccess());
    }

    public static boolean isOpen(Deal deal) {
        return deal.getStage() != null && !Boolean.TRUE.equals(deal.getStage().getIsFinal());
    }

    public static boolean inPeriod(LocalDate date, LocalDate start, LocalDate end) {
        return date != null && !date.isBefore(start) && !date.isAfter(end);
    }

    /**
     * Рассчитывает набор KPI по переданным сделкам за период [start; end] включительно.
     */
    public static KpiMetricsDto calculate(Collection<Deal> deals, LocalDate start, LocalDate end) {
        BigDecimal revenue = BigDecimal.ZERO;
        long won = 0;
        long lost = 0;
        long created = 0;

        for (Deal deal : deals) {
            if (inPeriod(deal.getCreatedDate(), start, end)) {
                created++;
            }
            if (inPeriod(deal.getClosedDate(), start, end)) {
                if (isWon(deal)) {
                    won++;
                    revenue = revenue.add(deal.getAmount());
                } else if (isLost(deal)) {
                    lost++;
                }
            }
        }

        return new KpiMetricsDto(
                revenue.setScale(2, RoundingMode.HALF_UP),
                won,
                lost,
                created,
                percent(won, won + lost),
                divide(revenue, won));
    }

    /**
     * Фактическое значение показателя по его коду. null — показатель не рассчитывается автоматически.
     */
    public static BigDecimal factValue(String kpiCode, KpiMetricsDto metrics) {
        if (kpiCode == null) {
            return null;
        }
        return switch (kpiCode) {
            case REVENUE -> metrics.revenue();
            case WON_COUNT -> BigDecimal.valueOf(metrics.wonCount());
            case NEW_DEALS -> BigDecimal.valueOf(metrics.newDeals());
            case CONVERSION -> metrics.conversion();
            case AVG_CHECK -> metrics.avgCheck();
            default -> null;
        };
    }

    /** Процент выполнения плана: факт / план × 100. */
    public static BigDecimal completionPercent(BigDecimal plan, BigDecimal fact) {
        if (plan == null || fact == null || plan.signum() <= 0) {
            return null;
        }
        return fact.multiply(HUNDRED).divide(plan, 2, RoundingMode.HALF_UP);
    }

    /** Отклонение факта от плана (в единицах показателя). */
    public static BigDecimal deviation(BigDecimal plan, BigDecimal fact) {
        if (plan == null || fact == null) {
            return null;
        }
        return fact.subtract(plan).setScale(2, RoundingMode.HALF_UP);
    }

    /** Цветовой статус выполнения: ≥100% — SUCCESS, ≥80% — WARNING, иначе DANGER. */
    public static String status(BigDecimal completionPercent) {
        if (completionPercent == null) {
            return null;
        }
        if (completionPercent.compareTo(SUCCESS_THRESHOLD) >= 0) {
            return STATUS_SUCCESS;
        }
        if (completionPercent.compareTo(WARNING_THRESHOLD) >= 0) {
            return STATUS_WARNING;
        }
        return STATUS_DANGER;
    }

    /**
     * Помесячная динамика за период: все месяцы диапазона, включая «пустые».
     */
    public static List<MonthlySalesDto> monthly(Collection<Deal> deals, LocalDate start, LocalDate end) {
        List<MonthlySalesDto> result = new ArrayList<>();
        YearMonth month = YearMonth.from(start);
        YearMonth last = YearMonth.from(end);
        while (!month.isAfter(last)) {
            LocalDate from = max(month.atDay(1), start);
            LocalDate to = min(month.atEndOfMonth(), end);
            KpiMetricsDto m = calculate(deals, from, to);
            result.add(new MonthlySalesDto(month.toString(), m.revenue(), m.wonCount(), m.newDeals()));
            month = month.plusMonths(1);
        }
        return result;
    }

    public static BigDecimal percent(long part, long total) {
        if (total == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(part).multiply(HUNDRED)
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    private static BigDecimal divide(BigDecimal value, long count) {
        if (count == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return value.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    public static LocalDate max(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }

    public static LocalDate min(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }
}
