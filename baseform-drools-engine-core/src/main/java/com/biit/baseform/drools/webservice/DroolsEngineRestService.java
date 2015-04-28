package com.biit.baseform.drools.webservice;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map.Entry;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import org.junit.Assert;

import com.biit.baseform.drools.core.BaseFormDroolsRulesManager;
import com.biit.baseform.drools.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.persistence.dao.exceptions.UnexpectedDatabaseException;

@Path("/droolsEngineService")
public class DroolsEngineRestService {

	// This method is called if XML is request
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.TEXT_XML)
	public String executeDroolsEngine(String baseFormJson) {
		ISubmittedForm submittedForm = null;
		try {
			BaseForm baseForm = FormResult.fromJson(baseFormJson);
			BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
			BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
			BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
			submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
			BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
					"Drools engine rules execution finished");

		} catch (IOException | UnexpectedDatabaseException e) {
			e.printStackTrace();
			Assert.fail();
		}

		return generateXmlResult(submittedForm);
	}

	private String generateXmlResult(ISubmittedForm submittedForm) {
		String xmlResult = "";
		HashMap<Object, HashMap<String, Object>> formVariables = ((DroolsSubmittedForm) ((DroolsForm) submittedForm)
				.getDroolsSubmittedForm()).getFormVariables();

		for (Entry<Object, HashMap<String, Object>> treeObjectMap : formVariables.entrySet()) {
			treeObjectMap.getKey();
			xmlResult = "\t<" + treeObjectMap.getKey().toString() + ">\n";
			for (Entry<String, Object> variableValue : treeObjectMap.getValue().entrySet()) {
				xmlResult += "\t\t<" + variableValue.getKey().toString() + ">";
				xmlResult += variableValue.getValue().toString();
				xmlResult += "</" + variableValue.getKey().toString() + ">\n";
			}
			xmlResult += "\t</" + treeObjectMap.getKey().toString() + ">\n";
		}
		return xmlResult;
	}
}