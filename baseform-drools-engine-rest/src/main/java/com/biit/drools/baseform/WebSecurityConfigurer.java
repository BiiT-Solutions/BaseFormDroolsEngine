package com.biit.drools.baseform;

import com.biit.drools.baseform.webservice.BaseFormDroolsEngineRestAuthenticationFilter;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

@Configuration
public class WebSecurityConfigurer extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) {
        http.addFilterAfter(new BaseFormDroolsEngineRestAuthenticationFilter(), BasicAuthenticationFilter.class);
    }
}
