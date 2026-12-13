package com.technod;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TechnodApplication {

	public static void main(String[] args) {
		SpringApplication.run(TechnodApplication.class, args);
	}

}
