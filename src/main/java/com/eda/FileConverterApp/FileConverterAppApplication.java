package com.eda.FileConverterApp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FileConverterAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(FileConverterAppApplication.class, args);
	}

}
