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
import com.biit.form.submitted.implementation.SubmittedForm;
import com.google.gson.JsonSyntaxException;

@Path("/")
public class DroolsEngineRestService {

	@GET
	@Produces(MediaType.TEXT_PLAIN)
	@Path("/checkHealth")
	public Response checkHealth() {
		return Response.ok().build();
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_XML)
	@Path("/droolsEngineService")
	public Response executeDroolsEngine(String baseFormJson) {
		BaseFormDroolsEngineLogger.debug(this.getClass().getName(),
				"Getting request from webservice 'droolsEngineService' with parameters '" + baseFormJson + "'.");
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
			return Response.status(422).entity("{\"error\":\"Error loading the form result\"}").build();
		}
		BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

		if (submittedForm != null) {
			String resultXML = ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
					.generateXML();
			return Response.ok(resultXML, MediaType.APPLICATION_XML).build();
		} else {
			BaseFormDroolsEngineLogger.severe(this.getClass().getName(), "No result genereated! " + submittedForm);
			return Response.status(406).entity("{\"error\":\"No result genereated!\"}").build();
		}
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_XML)
	@Path("/droolsEngineServiceFromDroolsSubmittedForm")
	public Response executeDroolsEngineFromDroolsSubmittedForm(String baseFormJson) {
		BaseFormDroolsEngineLogger.debug(this.getClass().getName(),
				"Getting request from webservice 'droolsEngineService' with parameters '" + baseFormJson + "'.");
		ISubmittedForm submittedForm = null;
		SubmittedForm baseForm = null;
		try {
			baseForm = DroolsSubmittedForm.getFromJson(baseFormJson);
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
			return Response.status(422).entity("{\"error\":\"Error loading the form result\"}").build();
		}
		BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

		if (submittedForm != null) {
			String resultXML = ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
					.generateXML();
			return Response.ok(resultXML, MediaType.APPLICATION_XML).build();
		} else {
			BaseFormDroolsEngineLogger.severe(this.getClass().getName(), "No result genereated! " + submittedForm);
			return Response.status(406).entity("{\"error\":\"No result genereated!\"}").build();
		}
	}

}