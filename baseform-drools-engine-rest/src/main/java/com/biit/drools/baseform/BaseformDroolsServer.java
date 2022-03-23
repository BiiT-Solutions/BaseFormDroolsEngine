package com.biit.drools.baseform;

import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Service;

@SpringBootApplication
@Service
public class BaseformDroolsServer {

    public static void main(String[] args) {
        SpringApplication.run(BaseformDroolsServer.class, args);
    }

    @Bean
    public ApplicationListener<ContextRefreshedEvent> startupLoggingListener() {
        return event -> BaseFormDroolsEngineLogger.info(BaseformDroolsServer.class.getName(), "### Server started ###");
    }
}
