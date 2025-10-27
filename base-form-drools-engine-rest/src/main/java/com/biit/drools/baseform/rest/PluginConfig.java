package com.biit.drools.baseform.rest;

/*-
 * #%L
 * Base Form Drools Engine (Rest)
 * %%
 * Copyright (C) 2022 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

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
    private BeanFactory beanFactory;

    @Autowired
    public PluginConfig(SpringPluginManager pluginManager, ApplicationContext applicationContext, ObjectMapper objectMapper) {
        super(pluginManager, applicationContext, objectMapper);
        this.pluginManager = pluginManager;
        this.applicationContext = applicationContext;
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
    }
}

