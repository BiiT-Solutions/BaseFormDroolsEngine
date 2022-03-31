package com.biit.drools.baseform;

import com.biit.drools.baseform.core.BaseFormDroolsRulesManager;
import com.biit.drools.engine.exceptions.DroolsRuleExecutionException;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.utils.file.FileReader;
import org.dom4j.DocumentException;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

@SpringBootTest
@Test(groups = { "examinationsTests" })
public class DroolsExaminationsTest extends AbstractTestNGSpringContextTests {
	private final static String FMS_SUBMITTED_FORM = "FMS_Submitted.json";
	private final static String FMS_INCOMPLETE_SUBMITTED_FORM = "FMS_incompleted_submitted.json";
	private final static String ENERGY_BALANCE = "Energy_Balance.json";

	public String executeDroolsEngine(String baseFormJson) {
		ISubmittedForm submittedForm = null;
		BaseForm baseForm = null;
		baseForm = FormResult.fromJson(baseFormJson);

		BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
		submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);

		return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm()).generateXML();
	}

	@Test
	public void fmsHasCorrectiveExercisesTest() throws DroolsRuleExecutionException, FileNotFoundException,
			UnsupportedEncodingException, DocumentException {
		String baseFormJson = FileReader.getResource(FMS_SUBMITTED_FORM, StandardCharsets.UTF_8);
		// Execution of the rules
		String result = executeDroolsEngine(baseFormJson);
		Assert.assertTrue(result.contains("<Exercises>"));
	}
	
	@Test
	public void fmsIncompleteHasNotCorrectiveExercisesTest() throws DroolsRuleExecutionException, FileNotFoundException,
			UnsupportedEncodingException, DocumentException {
		String baseFormJson = FileReader.getResource(FMS_INCOMPLETE_SUBMITTED_FORM, StandardCharsets.UTF_8);
		// Execution of the rules
		String result = executeDroolsEngine(baseFormJson);
		Assert.assertFalse(result.contains("<Exercises>"));
	}
	
	@Test(enabled = false)
	public void energyBalanceHasGeneralText() throws FileNotFoundException {
		String baseFormJson = FileReader.getResource(ENERGY_BALANCE, StandardCharsets.UTF_8);
		// Execution of the rules
		String result = executeDroolsEngine(baseFormJson);
		//System.out.println(result);
		Assert.assertTrue(result.contains("<GeneralText>"));
	}

}
