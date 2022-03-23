package com.biit.drools.baseform;

import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.webservice.BaseFormDroolsEngineRestAuthenticationFilter;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Service;

@SpringBootApplication
@Service
@SecurityScheme(name = "BiiT Basic Security", scheme = "basic", type = SecuritySchemeType.HTTP, in = SecuritySchemeIn.HEADER)
public class BaseformDroolsServer {

    public static void main(String[] args) {
        SpringApplication.run(BaseformDroolsServer.class, args);
    }

    @Bean
    public ApplicationListener<ContextRefreshedEvent> startupLoggingListener() {
        return event -> BaseFormDroolsEngineLogger.info(BaseformDroolsServer.class.getName(), "### Server started ###");
    }

    @Bean
    public FilterRegistrationBean<BaseFormDroolsEngineRestAuthenticationFilter> authFilter() {
        FilterRegistrationBean<BaseFormDroolsEngineRestAuthenticationFilter> registrationBean
                = new FilterRegistrationBean<>();

        registrationBean.setFilter(new BaseFormDroolsEngineRestAuthenticationFilter());
        registrationBean.addUrlPatterns("/drools/v2/*", "/rest/*");

        return registrationBean;
    }
}
