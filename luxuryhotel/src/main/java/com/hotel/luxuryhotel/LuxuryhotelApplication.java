package com.hotel.luxuryhotel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.hotel.luxuryhotel.repository")
public class LuxuryhotelApplication {

	public static void main(String[] args) {
		SpringApplication.run(LuxuryhotelApplication.class, args);
	}
}