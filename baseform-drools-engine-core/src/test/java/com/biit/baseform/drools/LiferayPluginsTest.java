package com.biit.baseform.drools;

import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import org.dom4j.DocumentException;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.biit.drools.engine.exceptions.DroolsRuleExecutionException;
import com.biit.plugins.PluginController;
import com.biit.plugins.exceptions.DuplicatedPluginFoundException;
import com.biit.plugins.exceptions.InvalidMethodParametersException;
import com.biit.plugins.exceptions.MethodInvocationException;
import com.biit.plugins.exceptions.NoMethodFoundException;
import com.biit.plugins.exceptions.NoPluginFoundException;
import com.biit.plugins.interfaces.IPlugin;
import com.biit.utils.file.FileReader;

/**
 * For executing this test correctly the plugins must be placed in the specified
 * path by the settings.conf file
 * 
 */
@Test(groups = { "liferayPluginsTest" })
public class LiferayPluginsTest extends DroolsEngineFormGenerator {
	private final static String LIFERAY_PLUGIN_DROOLS_FILE = "rules/USMO Appendix_v1.drl";

	private final static String LIFERAY_PLUGIN_NAME = "liferay-article";
	// private final static String LIFERAY_PLUGIN_NAME =
	// "liferay-knowledge-base-plugin";
	private final static String LIFERAY_PLUGIN_METHOD = "methodGetLatestArticleContentByProperty";
	private final static String LIFERAY_ARTICLE_PROPERTY = "Appendix-Antropometrie";
	private final static String LIFERAY_PLUGIN_RETURN = "A short description to explain the graphics below and what is this intended to achieve.";

	@Test
	public void liferayPluginDroolsCallWithParametersTest()
			throws NoPluginFoundException, DuplicatedPluginFoundException, NoMethodFoundException,
			InvalidMethodParametersException, MethodInvocationException {
		// Calling the hello world plugin with only one call
		Assert.assertEquals(PluginController.getInstance().executePluginMethod(IPlugin.class, LIFERAY_PLUGIN_NAME,
				LIFERAY_PLUGIN_METHOD, LIFERAY_ARTICLE_PROPERTY), LIFERAY_PLUGIN_RETURN);
	}

	@Test
	public void LiferayArticleDroolsCall() throws FileNotFoundException, DroolsRuleExecutionException,
			UnsupportedEncodingException, DocumentException {
		String drlFile = FileReader.getResource(LIFERAY_PLUGIN_DROOLS_FILE, StandardCharsets.UTF_8);
		// Execution of the rules
		runDroolsRules(drlFile);
	}
}
