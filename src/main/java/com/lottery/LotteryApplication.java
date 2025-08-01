package com.lottery;

import com.lottery.service.LotteryService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LotteryApplication {

	public static void main(String[] args) {
		SpringApplication.run(LotteryApplication.class, args);
	}

	@Bean
	public CommandLineRunner initialDataLoad(LotteryService lotteryService) {
		return args -> {
			// Fetch lottery results on application startup
			lotteryService.fetchAndSaveLotteryResults();
		};
	}
}
