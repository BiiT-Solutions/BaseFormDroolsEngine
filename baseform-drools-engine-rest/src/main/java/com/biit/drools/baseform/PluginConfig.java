package com.biit.drools.baseform;

import com.biit.plugins.interfaces.ISpringPlugin;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.pf4j.PluginManager;
import org.pf4j.spring.SpringPluginManager;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

@Configuration
public class PluginConfig implements BeanFactoryAware {


    private final SpringPluginManager pluginManager;
    private final ApplicationContext applicationContext;
    private final ObjectMapper objectMapper;
    private final RequestMappingHandlerMapping requestMappingHandlerMapping;
    private BeanFactory beanFactory;

    @Autowired
    public PluginConfig(SpringPluginManager pluginManager, ApplicationContext applicationContext,
                        RequestMappingHandlerMapping requestMappingHandlerMapping) {
        this.pluginManager = pluginManager;
        this.applicationContext = applicationContext;
        this.requestMappingHandlerMapping = requestMappingHandlerMapping;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    @PostConstruct
    public void initializeEndpoints() {
        registerMvcEndpoints(pluginManager);
    }

    private void registerMvcEndpoints(PluginManager pluginManager) {
        pluginManager.getExtensions(ISpringPlugin.class).stream()
                .flatMap(g -> g.restControllers().stream())
                .forEach(r -> ((ConfigurableBeanFactory) beanFactory)
                        .registerSingleton(r.getClass().getName(), r));

        applicationContext
                .getBeansOfType(RequestMappingHandlerMapping.class)
                .forEach((k, v) -> v.afterPropertiesSet());
    }

    @PreDestroy
    public void cleanup() {
        pluginManager.stopPlugins();
    }
}

