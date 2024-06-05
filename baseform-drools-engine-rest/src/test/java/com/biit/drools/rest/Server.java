package com.biit.drools.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ConfigurationPropertiesScan({"com.biit.drools.baseform", "com.biit.kafka.config"})
@ComponentScan({"com.biit.drools.baseform", "com.biit.usermanager.client", "com.biit.server.client", "com.biit.factmanager.client", "com.biit.kafka"})
public class Server {
    public static void main(String[] args) {
        SpringApplication.run(Server.class, args);
    }
}