package com.biit.drools.baseform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Service;

@SpringBootApplication
@ComponentScan({"com.biit.plugins", "com.biit.drools"})
@Service
public class BaseFormDroolsServer {

    public static void main(String[] args) {
        SpringApplication.run(BaseFormDroolsServer.class, args);
    }

}
