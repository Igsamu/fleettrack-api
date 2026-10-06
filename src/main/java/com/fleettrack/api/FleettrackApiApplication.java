package com.fleettrack.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class FleettrackApiApplication {
	public static void main(String[] args) {
		System.out.println(new BCryptPasswordEncoder(12).encode("Test1234!"));
		SpringApplication.run(FleettrackApiApplication.class, args);
	}
}