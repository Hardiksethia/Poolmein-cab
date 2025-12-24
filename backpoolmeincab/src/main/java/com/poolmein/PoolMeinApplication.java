package com.poolmein;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.poolmein.repository")
@EntityScan(basePackages = "com.poolmein.model")
@ComponentScan(basePackages = {"com.poolmein"})
public class PoolMeinApplication {
    public static void main(String[] args) {
        SpringApplication.run(PoolMeinApplication.class, args);
    }
}
