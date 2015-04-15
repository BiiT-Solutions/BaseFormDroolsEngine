package com.biit.baseform.drools.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.biit.baseform.drools.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.DroolsRulesEngine;
import com.biit.drools.exceptions.DroolsRuleExecutionException;
import com.biit.drools.global.variables.DroolsGlobalVariable;
import com.biit.drools.global.variables.json.DroolsGlobalVariablesFromJson;
import com.biit.form.BaseForm;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.persistence.dao.exceptions.UnexpectedDatabaseException;
import com.biit.utils.file.FileReader;

public class BaseFormDroolsRulesManager {

	/**
	 * Receives a base form and a form result and creates a submitted form.<br>
	 * After that executes the drools rules specified in the file
	 * 'droolsRulesFile'
	 * 
	 * @param webformsForm
	 * @param formResult
	 * @param droolsRulesFilePath
	 * @param globalVariableFilePath
	 * @return
	 * @throws IOException
	 * @throws UnexpectedDatabaseException
	 */
	public static ISubmittedForm updateDroolsRules(BaseForm submittedBaseForm,
			String droolsRulesFilePath, String globalVariableFilePath) throws IOException, UnexpectedDatabaseException {
		// Load global Variables.
		List<DroolsGlobalVariable> droolsGlobalVariables = new ArrayList<>();
		if (globalVariableFilePath != null) {
			droolsGlobalVariables = DroolsGlobalVariablesFromJson.fromJson(globalVariableFilePath);
			BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Actual values: "
					+ droolsGlobalVariables);
		}

		try {
			String result = FileReader.getResource(droolsRulesFilePath, StandardCharsets.UTF_8);
			DroolsSubmittedFormCreator formSubmittedCreator = new DroolsSubmittedFormCreator(submittedBaseForm);
			ISubmittedForm submittedForm = formSubmittedCreator.getSubmitedForm();
			DroolsRulesEngine droolsEngine = new DroolsRulesEngine();
			ISubmittedForm resultsOfForm = droolsEngine.applyDrools(submittedForm, result.toString(),
					droolsGlobalVariables);
			return resultsOfForm;

		} catch (IOException e) {
			BaseFormDroolsEngineLogger.errorMessage(BaseFormDroolsRulesManager.class.getName(), e);
		} catch (DroolsRuleExecutionException e) {
			BaseFormDroolsEngineLogger.errorMessage(BaseFormDroolsRulesManager.class.getName(), e);
		}
		return null;
	}
}
