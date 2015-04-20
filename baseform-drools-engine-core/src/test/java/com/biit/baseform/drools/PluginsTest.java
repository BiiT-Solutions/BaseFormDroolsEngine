package com.biit.baseform.drools;

import java.lang.reflect.Method;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.biit.drools.plugins.PluginController;
import com.biit.plugins.interfaces.IPlugin;

/**
 * For executing this test correctly the plugins must be placed in the specified
 * path by the settings.conf file
 * 
 */
public class PluginsTest {

	private final static Class<?> PLUGIN_INTERFACE = com.biit.plugins.interfaces.IPlugin.class;
	private final static String HELLO_WORLD_PLUGIN_NAME = "HelloWorld";
	private final static String HELLO_WORLD_PLUGIN_RETURN = "Hello World";
	private final static String HELLO_WORLD_PLUGIN_METHOD = "methodHelloWorld";

	@Test(groups = { "pluginsTest" })
	public void helloWorldPluginSelectionTest1() {
		try {
			// Calling the first plugin
			IPlugin pluginInterface = PluginController.getInstance().getPlugin(PLUGIN_INTERFACE,
					HELLO_WORLD_PLUGIN_NAME);
			Method method = ((IPlugin) pluginInterface).getPluginMethod(HELLO_WORLD_PLUGIN_METHOD);
			Assert.assertEquals(method.invoke(pluginInterface), HELLO_WORLD_PLUGIN_RETURN);
		} catch (Exception e) {
			Assert.fail("Exception in test");
		}
	}
	
	@Test(groups = { "pluginsTest" })
	public void helloWorldPluginOneCallTest() {
		try {
			// Calling the hello world plugin with only one call
			Assert.assertEquals(
					PluginController.getInstance().executePluginMethod(PLUGIN_INTERFACE, HELLO_WORLD_PLUGIN_NAME,
							HELLO_WORLD_PLUGIN_METHOD), HELLO_WORLD_PLUGIN_RETURN);
		} catch (Exception e) {
			Assert.fail("Exception in test");
		}
	}
}
