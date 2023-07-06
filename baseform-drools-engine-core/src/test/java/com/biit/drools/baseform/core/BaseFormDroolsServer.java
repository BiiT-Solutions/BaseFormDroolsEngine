package com.biit.drools.baseform.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ConfigurationPropertiesScan({"com.biit.drools.baseform"})
@EnableJpaRepositories({"com.biit.drools.baseform.persistence.repositories"})
@EntityScan({"com.biit.drools.baseform.persistence.entities"})
@ComponentScan({"com.biit.drools", "com.biit.plugins", "com.biit.usermanager.client", "com.biit.server.client", "com.biit.kafka"})
public class BaseFormDroolsServer {

    public static void main(String[] args) {
        SpringApplication.run(BaseFormDroolsServer.class, args);
    }

}
