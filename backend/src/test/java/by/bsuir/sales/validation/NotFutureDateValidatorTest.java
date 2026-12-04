package by.bsuir.sales.validation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class NotFutureDateValidatorTest {

    private final NotFutureDateValidator validator = new NotFutureDateValidator();

    @Test
    void acceptsPastTodayAndNextDayBecauseOfTimeZones() {
        assertThat(validator.isValid(null, null)).isTrue();
        assertThat(validator.isValid(LocalDate.now().minusYears(1), null)).isTrue();
        assertThat(validator.isValid(LocalDate.now(), null)).isTrue();
        // после полуночи у пользователя на сервере может быть ещё вчера
        assertThat(validator.isValid(LocalDate.now().plusDays(1), null)).isTrue();
    }

    @Test
    void rejectsRealFuture() {
        assertThat(validator.isValid(LocalDate.now().plusDays(2), null)).isFalse();
    }
}
