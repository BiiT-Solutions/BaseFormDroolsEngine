package com.biit.baseform.drools;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.biit.plugins.PluginController;
import com.biit.plugins.exceptions.DuplicatedPluginFoundException;
import com.biit.plugins.exceptions.InvalidMethodParametersException;
import com.biit.plugins.exceptions.MethodInvocationException;
import com.biit.plugins.exceptions.NoMethodFoundException;
import com.biit.plugins.exceptions.NoPluginFoundException;
import com.biit.plugins.interfaces.IPlugin;

/**
 * For executing this test correctly the plugins must be placed in the specified
 * path by the settings.conf file
 * 
 */
@Test(groups = { "helloWorldpluginTest" })
public class PluginsTests {
	private final static String HELLO_WORLD_PLUGIN_NAME = "hello-world";
	private final static String HELLO_WORLD_PLUGIN_RETURN = "Hello World";
	private final static String HELLO_WORLD_PLUGIN_METHOD = "methodHelloWorld";

	private final static String PLUGIN_ID = "hello-world";
	
	@Test
	public void helloWorldPluginSelectionTest1() throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException,
			NoPluginFoundException, DuplicatedPluginFoundException {
		// Calling the first plugin
		IPlugin pluginInterface = PluginController.getInstance().getPlugin(IPlugin.class, PLUGIN_ID);
		Assert.assertNotNull(pluginInterface);
		Method method = ((IPlugin) pluginInterface).getPluginMethod(HELLO_WORLD_PLUGIN_METHOD);
		Assert.assertEquals(method.invoke(pluginInterface), HELLO_WORLD_PLUGIN_RETURN);
	}

	@Test
	public void helloWorldPluginOneCallTest() throws NoPluginFoundException, DuplicatedPluginFoundException, NoMethodFoundException, InvalidMethodParametersException, MethodInvocationException {
		// Calling the hello world plugin with only one call
		Assert.assertEquals(PluginController.getInstance().executePluginMethod(IPlugin.class,
				HELLO_WORLD_PLUGIN_NAME, HELLO_WORLD_PLUGIN_METHOD), HELLO_WORLD_PLUGIN_RETURN);
	}


	
	
}
