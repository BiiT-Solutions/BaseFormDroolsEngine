package com.biit.drools.baseform.webservice.old;

import com.biit.drools.baseform.core.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.google.gson.JsonSyntaxException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@RestController
@RequestMapping("/rest")
@SecurityRequirement(name = "BiiTBasicSecurity")
public class DroolsEngineRestServiceOld {

    @Operation(summary = "Basic method to check if the server is online.")
    @RequestMapping(value = "/healthCheck", method = RequestMethod.GET)
    @ResponseStatus(HttpStatus.OK)
    @Deprecated
    public Response checkHealth() {
        return Response.ok().build();
    }

    @PostMapping(value = "/droolsEngineService", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    @Deprecated
    public Response executeDroolsEngine(@RequestBody final String baseFormJson) {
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

    @PostMapping(value = "/droolsEngineServiceFromDroolsSubmittedForm", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    @Deprecated
    public Response executeDroolsEngineFromDroolsSubmittedForm(@RequestBody final String baseFormJson) {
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