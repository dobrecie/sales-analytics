package by.bsuir.sales;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class SalesAnalyticsApplication {

	public static void main(String[] args) {
		// Все «сегодня» (дата создания/закрытия сделки, периоды по умолчанию) считаются в часовом поясе
		// отдела продаж, а не сервера: в Docker-контейнере по умолчанию UTC.
		TimeZone.setDefault(TimeZone.getTimeZone(System.getenv().getOrDefault("APP_TIMEZONE", "Europe/Minsk")));
		SpringApplication.run(SalesAnalyticsApplication.class, args);
	}

}
