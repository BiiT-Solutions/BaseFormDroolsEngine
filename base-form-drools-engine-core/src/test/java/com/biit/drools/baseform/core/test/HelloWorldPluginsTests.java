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
 * 
 */
@SpringBootTest
@Test(groups = { "helloWorldPluginTest" })
public class HelloWorldPluginsTests extends AbstractTestNGSpringContextTests {
	private final static String KNOWLEDGE_SYSTEM_PLUGIN_NAME = "hello-world";
	private final static String KNOWLEDGE_SYSTEM_PLUGIN_RETURN = "Hello World";
	private final static String KNOWLEDGE_SYSTEM_PLUGIN_METHOD = "methodHelloWorld";

	private final static String PLUGIN_ID = "hello-world";
	
	@Test
	public void helloWorldPluginSelectionTest1() throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException,
			NoPluginFoundException, DuplicatedPluginFoundException {
		// Calling the first plugin
		IPlugin pluginInterface = PluginController.getInstance().getPlugin(IPlugin.class, PLUGIN_ID);
		Assert.assertNotNull(pluginInterface);
		Method method = pluginInterface.getPluginMethod(KNOWLEDGE_SYSTEM_PLUGIN_METHOD);
		Assert.assertEquals(method.invoke(pluginInterface), KNOWLEDGE_SYSTEM_PLUGIN_RETURN);
	}

	@Test
	public void helloWorldPluginOneCallTest() throws NoPluginFoundException, DuplicatedPluginFoundException {
		// Calling the hello world plugin with only one call
		Assert.assertEquals(PluginController.getInstance().executePluginMethod(IPlugin.class,
				KNOWLEDGE_SYSTEM_PLUGIN_NAME, KNOWLEDGE_SYSTEM_PLUGIN_METHOD), KNOWLEDGE_SYSTEM_PLUGIN_RETURN);
	}


	
	
}
