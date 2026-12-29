package com.senla.test;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SenlaTestApplication {

	public static void main(String[] args) {
		SpringApplication.run(SenlaTestApplication.class, args);
	}

}
