package com.jamkom.RegisterStudents;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RegisterStudentsApplication {

	public static void main(String[] args) {
		SpringApplication.run(RegisterStudentsApplication.class, args);
		SpringApplication application = new SpringApplication(RegisterStudentsApplication.class);
		application.setAdditionalProfiles("test");
		application.run(args);
	}

}
