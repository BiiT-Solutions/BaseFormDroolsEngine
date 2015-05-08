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
import com.biit.form.submitted.ISubmittedCategory;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.ISubmittedFormElement;
import com.biit.persistence.dao.exceptions.UnexpectedDatabaseException;
import com.biit.utils.file.FileReader;

public class BaseFormDroolsEngineTests {

	private final static String BASE_FORM_FILE_PATH = "forms/baseFormTest.json";
	private final static String MULTI_ANSWER_FORM_FILE_PATH = "forms/multiAnswerFormTest.json";
	private final static Double DROOLS_ANSWER = 23.515579071134628;
	private final static Double MULTI_SELECT_ANSWER = 3.0;

	@Test(groups = { "droolsResultGenerator" })
	public void checkDroolsresult() throws IOException, UnexpectedDatabaseException {
		BaseForm baseForm = FormResult.fromJson(FileReader.getResource(BASE_FORM_FILE_PATH, StandardCharsets.UTF_8));
		BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
		BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
		BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
		ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
		BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
				"Drools engine rules execution finished");

		if (submittedForm != null) {
			Assert.assertEquals(DROOLS_ANSWER, ((DroolsSubmittedForm) ((DroolsForm) submittedForm)
					.getDroolsSubmittedForm()).getVariableValue("FormBmi"));

		} else {
			Assert.fail();
		}
	}

	@Test(groups = { "droolsResultGenerator" })
	public void checkMultiSelectAnswer() throws IOException, UnexpectedDatabaseException {
		BaseForm baseForm = FormResult.fromJson(FileReader.getResource(MULTI_ANSWER_FORM_FILE_PATH,
				StandardCharsets.UTF_8));
		BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
		BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
		BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
		ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
		BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
				"Drools engine rules execution finished");

		if (submittedForm != null) {
			Assert.assertEquals(MULTI_SELECT_ANSWER,
					((ISubmittedFormElement) ((DroolsSubmittedForm) ((DroolsForm) submittedForm)
							.getDroolsSubmittedForm()).getChild(ISubmittedCategory.class, "Category1"))
							.getVariableValue("score"));

		} else {
			Assert.fail();
		}
	}
}
