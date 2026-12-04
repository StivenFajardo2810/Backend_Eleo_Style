package com.eleostyle.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class BackendEleoStyleApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendEleoStyleApplication.class, args);
	}

}
