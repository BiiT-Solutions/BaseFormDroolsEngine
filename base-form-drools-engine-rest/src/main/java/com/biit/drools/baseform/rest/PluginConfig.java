package com.biit.drools.baseform.rest;

import com.biit.plugins.configuration.PluginConfiguration;
import com.biit.plugins.interfaces.ISpringPlugin;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.pf4j.spring.SpringPluginManager;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.DependsOn;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/***
 * Not working and not used. For loading plugins endpoints into the rest service.
 */
//@Configuration
public class PluginConfig extends PluginConfiguration {

    private final ApplicationContext applicationContext;
    private final SpringPluginManager pluginManager;
    private final RequestMappingHandlerMapping requestMappingHandlerMapping;
    private BeanFactory beanFactory;

    @Autowired
    public PluginConfig(SpringPluginManager pluginManager, ApplicationContext applicationContext, ObjectMapper objectMapper,
                        ApplicationContext applicationContext1, RequestMappingHandlerMapping requestMappingHandlerMapping) {
        super(pluginManager, applicationContext, objectMapper);
        this.pluginManager = pluginManager;
        this.applicationContext = applicationContext1;
        this.requestMappingHandlerMapping = requestMappingHandlerMapping;
    }

    @Bean
    @DependsOn("pluginManager")
    public void registerMvcEndpoints() {
        pluginManager.getExtensions(ISpringPlugin.class).stream()
                .flatMap(g -> g.restControllers().stream())
                .forEach(r -> ((ConfigurableBeanFactory) beanFactory)
                        .registerSingleton(r.getClass().getName(), r));

        applicationContext
                .getBeansOfType(RequestMappingHandlerMapping.class)
                .forEach((k, v) -> v.afterPropertiesSet());

//        requestMappingHandlerMapping.afterPropertiesSet();
//        customRequestMappingHandlerMapping.afterPropertiesSet();
    }
}

