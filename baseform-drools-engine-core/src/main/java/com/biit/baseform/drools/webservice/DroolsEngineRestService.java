package com.biit.baseform.drools.webservice;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.biit.baseform.drools.core.BaseFormDroolsRulesManager;
import com.biit.baseform.drools.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.google.gson.JsonSyntaxException;

@Path("/")
public class DroolsEngineRestService {

	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_XML)
	@Path("/droolsEngineService")
	public Response executeDroolsEngine(String baseFormJson) {
		BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Getting petition to webservice 'droolsEngineService' with parameters '" + baseFormJson
				+ "'.");
		ISubmittedForm submittedForm = null;
		BaseForm baseForm = null;
		try {
			baseForm = FormResult.fromJson(baseFormJson);
		} catch (JsonSyntaxException ex) {
			BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), ex);
			return Response.serverError().entity("{\"error\":\"Json syntax error\"}").build();
		}

		BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
		BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
		BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
		if (baseForm != null) {
			submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
		} else {
			return Response.serverError().entity("{\"error\":\"Error loading the form result\"}").build();
		}
		BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

		return generateResult(submittedForm);
	}

	@GET
	@Produces(MediaType.TEXT_PLAIN)
	@Path("/checkHealth")
	public Response checkHealth() {
		return Response.ok().build();
	}

	private Response generateResult(ISubmittedForm submittedForm) {
		if (submittedForm != null) {
			String resultXML = ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm()).generateXML();
			return Response.ok(resultXML, MediaType.APPLICATION_XML).build();
		} else {
			BaseFormDroolsEngineLogger.severe(this.getClass().getName(), "Submitted form not generated! " + submittedForm);
			return Response.serverError().entity("{\"error\":\"Submitted form not generated\"}").build();
		}
	}
}