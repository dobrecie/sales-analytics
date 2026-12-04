package by.bsuir.sales;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SalesAnalyticsApplicationTests {

    /** Контекст поднимается, миграции Flyway применяются, сущности совпадают со схемой (ddl-auto=validate). */
    @Test
    void contextLoads() {
    }
}
