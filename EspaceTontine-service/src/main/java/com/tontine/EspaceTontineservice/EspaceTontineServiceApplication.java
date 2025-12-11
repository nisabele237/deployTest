package com.tontine.EspaceTontineservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class EspaceTontineServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(EspaceTontineServiceApplication.class, args);
	}

}
