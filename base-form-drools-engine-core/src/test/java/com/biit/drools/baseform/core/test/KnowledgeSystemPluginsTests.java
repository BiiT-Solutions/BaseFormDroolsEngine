package com.biit.drools.baseform.core.test;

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
