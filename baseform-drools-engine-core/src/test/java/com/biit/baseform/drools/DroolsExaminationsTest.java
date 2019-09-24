package com.biit.baseform.drools;

import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import org.dom4j.DocumentException;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.biit.baseform.drools.core.BaseFormDroolsRulesManager;
import com.biit.drools.engine.exceptions.DroolsRuleExecutionException;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.utils.file.FileReader;

@Test(groups = { "examinationsTests" })
public class DroolsExaminationsTest {
	private final static String FMS_SUBMITTED_FORM = "FMS_Submitted.json";
	private final static String FMS_INCOMPLETE_SUBMITTED_FORM = "FMS_incompleted_submitted.json";

	public String executeDroolsEngine(String baseFormJson) {
		ISubmittedForm submittedForm = null;
		BaseForm baseForm = null;
		baseForm = FormResult.fromJson(baseFormJson);

		BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
		submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);

		return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm()).generateXML();
	}

	@Test(groups = { "droolsResultGenerator" })
	public void fmsHasCorrectiveExercisesTest() throws DroolsRuleExecutionException, FileNotFoundException,
			UnsupportedEncodingException, DocumentException {
		String baseFormJson = FileReader.getResource(FMS_SUBMITTED_FORM, StandardCharsets.UTF_8);
		// Execution of the rules
		String result = executeDroolsEngine(baseFormJson);
		Assert.assertTrue(result.contains("<Exercises>"));
	}
	
	@Test(groups = { "droolsResultGenerator" })
	public void fmsIncompleteHasCorrectiveExercisesTest() throws DroolsRuleExecutionException, FileNotFoundException,
			UnsupportedEncodingException, DocumentException {
		String baseFormJson = FileReader.getResource(FMS_INCOMPLETE_SUBMITTED_FORM, StandardCharsets.UTF_8);
		// Execution of the rules
		String result = executeDroolsEngine(baseFormJson);
		System.out.println(result);
		Assert.assertTrue(result.contains("<Exercises>"));
	}

}
