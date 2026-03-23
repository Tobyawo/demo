package com.example.demo;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.function.BiConsumer;


/**
 * Main application class.
 * Follows Single Responsibility Principle by handling only application startup concerns.
 */
@SpringBootApplication(scanBasePackages = {"com.example.demo", "com.example.secureapi"})
@ConfigurationPropertiesScan(basePackages = "com.example.secureapi.config")
@EntityScan(basePackages = "com.example.secureapi.domain")
@EnableJpaRepositories(basePackages = "com.example.secureapi.repository")
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class DemoApplication {





	public static void main(String[] args) {

		BiConsumer<String, String> func = (a, b) ->{
			System.out.println(a + "" + b);
		};


		SpringApplication.run(DemoApplication.class, args);

	}












}
