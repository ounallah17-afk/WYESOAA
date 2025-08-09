package com.bonplan.tunisie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class BonPlanTunisieApplication {

    public static void main(String[] args) {
        SpringApplication.run(BonPlanTunisieApplication.class, args);
    }
}