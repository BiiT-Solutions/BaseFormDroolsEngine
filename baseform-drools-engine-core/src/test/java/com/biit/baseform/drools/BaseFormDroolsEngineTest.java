package com.biit.baseform.drools;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.Assert;
import org.testng.annotations.Test;

import com.biit.baseform.drools.core.BaseFormDroolsRulesManager;
import com.biit.baseform.drools.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.persistence.dao.exceptions.UnexpectedDatabaseException;
import com.biit.utils.file.FileReader;

public class BaseFormDroolsEngineTest {

	private final static String BASE_FORM_FILE_PATH = "baseFormTest.json";
	private final static Double DROOLS_ANSWER = 23.515579071134628;

	@Test(groups = { "droolsResultGenerator" })
	public void checkDroolsresult() {
		try {
			BaseForm baseForm = FormResult.fromJson(FileReader.getResource(BASE_FORM_FILE_PATH, StandardCharsets.UTF_8));
			BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
			BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
			BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
			ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
			BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
					"Drools engine rules execution finished");

			if (submittedForm != null) {
				
				System.out.println("BMI: " + ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
						.getVariableValue("FormBmi"));
				
				Assert.assertEquals(((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
						.getVariableValue("FormBmi"), DROOLS_ANSWER);

			} else {
				Assert.fail();
			}

		} catch (IOException | UnexpectedDatabaseException e) {
			e.printStackTrace();
			Assert.fail();
		}
	}
}
