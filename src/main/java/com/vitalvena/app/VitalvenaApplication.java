package com.vitalvena.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class VitalvenaApplication {

	public static void main(String[] args) {
		SpringApplication.run(VitalvenaApplication.class, args);
	}

}
