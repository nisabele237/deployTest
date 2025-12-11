package com.tontine.userTontineservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class UserTontineServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserTontineServiceApplication.class, args);
	}


/*	@Bean
	CommandLineRunner start(RepositoryRestConfiguration restConfiguration)
	{
		return Args->{
			//restConfiguration.exposeIdsFor(Depot.class);



		};
	}*/

}
