package com.biit.drools.baseform;

import com.biit.drools.baseform.security.BaseFormDroolsEngineAuthorizationService;
import com.biit.usermanager.entity.IUser;
import com.biit.usermanager.security.IAuthenticationService;
import com.biit.webservice.rest.RestServiceActivity;
import com.liferay.portal.model.User;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.naming.AuthenticationException;

@Configuration
public class WebSecurityConfigurer extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
//        auth.eraseCredentials(false);
//
//        String username = SecurityContextHolder.getContext().getAuthentication().getName();
//        Object password  = SecurityContextHolder.getContext().getAuthentication().getCredentials();
//        IUser<Long> user = getAuthenticationService().authenticate(username, (String) password);
//        if (!BaseFormDroolsEngineAuthorizationService.getInstance().isUserAuthorizedInAnyOrganization(user,
//                RestServiceActivity.USE_WEB_SERVICE)) {
//            throw new AuthenticationException("User not allowed");
//        }
    }

    public IAuthenticationService<Long, Long> getAuthenticationService() {
        return BaseFormDroolsEngineAuthorizationService.getInstance().getAuthenticationService();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.authorizeRequests()
                .antMatchers("/api/**")
                .authenticated()
                .and()
                .httpBasic();
    }
}
