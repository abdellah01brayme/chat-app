package com.awal.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.awal.demo.userPart.security.EnvConfig;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {

		// loading Envirement 
		EnvConfig.loadEnv();
		
		SpringApplication.run(DemoApplication.class, args);
	}

}
