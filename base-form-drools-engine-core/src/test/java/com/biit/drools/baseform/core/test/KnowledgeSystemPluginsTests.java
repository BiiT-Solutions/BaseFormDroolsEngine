package com.biit.drools.baseform.core.test;

/*-
 * #%L
 * Base Form Drools Engine (Core)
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

import com.biit.plugins.PluginController;
import com.biit.plugins.exceptions.DuplicatedPluginFoundException;
import com.biit.plugins.interfaces.IPlugin;
import com.biit.plugins.interfaces.exceptions.NoPluginFoundException;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * For executing this test correctly the plugins must be placed in the specified
 * path by the settings.conf file
 */
@SpringBootTest
@Test(groups = {"helloWorldPluginTest"})
public class KnowledgeSystemPluginsTests extends AbstractTestNGSpringContextTests {
    private final static String KNOWLEDGE_SYSTEM_PLUGIN_NAME = "knowledge-base-drools-plugin";
    private final static String TEXT = "Text-123";
    private final static String KNOWLEDGE_SYSTEM_PLUGIN_RETURN = "$KnowledgeSystem{" + TEXT + "}";
    private final static String KNOWLEDGE_SYSTEM_PLUGIN_METHOD = "methodGetsKnowledgeSystemText";


    @Test
    public void knowledgeBasePluginSelectionTest1() throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException,
            NoPluginFoundException, DuplicatedPluginFoundException {
        // Calling the first plugin
        IPlugin pluginInterface = PluginController.getInstance().getPlugin(IPlugin.class, KNOWLEDGE_SYSTEM_PLUGIN_NAME);
        Assert.assertNotNull(pluginInterface);
        Method method = pluginInterface.getPluginMethod(KNOWLEDGE_SYSTEM_PLUGIN_METHOD, String.class);
        Assert.assertEquals(method.invoke(pluginInterface, TEXT), KNOWLEDGE_SYSTEM_PLUGIN_RETURN);
    }


    @Test
    public void helloWorldPluginOneCallTest() throws NoPluginFoundException, DuplicatedPluginFoundException {
        // Calling the hello world plugin with only one call
        Assert.assertEquals(PluginController.getInstance().executePluginMethod(IPlugin.class,
                KNOWLEDGE_SYSTEM_PLUGIN_NAME, KNOWLEDGE_SYSTEM_PLUGIN_METHOD, TEXT), KNOWLEDGE_SYSTEM_PLUGIN_RETURN);
    }


}
