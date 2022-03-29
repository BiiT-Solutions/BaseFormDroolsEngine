package com.biit.drools.baseform;

import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.webservice.BaseFormDroolsEngineRestAuthenticationFilter;
import org.pf4j.spring.SpringPluginManager;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Service;

@SpringBootApplication
@Service
public class BaseFormDroolsServer {

    public static void main(String[] args) {
        SpringApplication.run(BaseFormDroolsServer.class, args);
    }

    @Bean
    public ApplicationListener<ContextRefreshedEvent> startupLoggingListener() {
        return event -> BaseFormDroolsEngineLogger.info(BaseFormDroolsServer.class.getName(), "### Server started ###");
    }

    @Bean
    public SpringPluginManager pluginManager() {
        return new SpringPluginManager();
    }

    @Bean
    public FilterRegistrationBean<BaseFormDroolsEngineRestAuthenticationFilter> authFilter() {
        FilterRegistrationBean<BaseFormDroolsEngineRestAuthenticationFilter> registrationBean
                = new FilterRegistrationBean<>();

        registrationBean.setFilter(new BaseFormDroolsEngineRestAuthenticationFilter());
        registrationBean.addUrlPatterns("/api/*", "/rest/*");

        return registrationBean;
    }
}
