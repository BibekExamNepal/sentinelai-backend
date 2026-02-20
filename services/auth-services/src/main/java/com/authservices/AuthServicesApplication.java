package com.authservices;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class AuthServicesApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServicesApplication.class, args);
    }

}
