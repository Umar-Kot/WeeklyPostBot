package kotto.dev.project.WeeklyPostBot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WeeklyPostBotApplication {

	public static void main(String[] args) {
		SpringApplication.run(WeeklyPostBotApplication.class, args);
	}

}
