package com.biit.drools.baseform.webservice.old;

import com.biit.drools.baseform.core.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.webservice.exceptions.NoResultGenerated;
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
@SecurityRequirement(name = "basicUserAndPassword")
public class DroolsEngineRestServiceOld {

    @Operation(summary = "Basic method to check if the server is online.")
    @RequestMapping(value = "/healthCheck", method = RequestMethod.GET)
    @ResponseStatus(HttpStatus.OK)
    @Deprecated
    public Response checkHealth() {
        return Response.ok().build();
    }

    @PostMapping(value = "/droolsEngineService", produces = MediaType.APPLICATION_XML, consumes = MediaType.TEXT_PLAIN)
    @Deprecated
    public String executeDroolsEngine(@RequestBody final String baseFormJson) {
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(),
                "Getting request from webservice 'droolsEngineService' with parameters '" + baseFormJson + "'.");
        ISubmittedForm submittedForm;
        BaseForm baseForm;
        try {
            baseForm = FormResult.fromJson(baseFormJson);
        } catch (JsonSyntaxException ex) {
            BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), ex);
            throw new BadRequestException();
        }

        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        if (baseForm != null) {
            submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
        } else {
            throw new NoResultGenerated("No result generated!");
        }
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForm != null) {
            return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                    .generateXML();
        } else {
            BaseFormDroolsEngineLogger.severe(this.getClass().getName(), "No result generated!");
            throw new NoResultGenerated("No result generated!");
        }
    }

    @PostMapping(value = "/droolsEngineServiceFromDroolsSubmittedForm", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    @Deprecated
    public String executeDroolsEngineFromDroolsSubmittedForm(@RequestBody final String baseFormJson) {
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(),
                "Getting request from webservice 'droolsEngineService' with parameters '" + baseFormJson + "'.");
        ISubmittedForm submittedForm = null;
        SubmittedForm baseForm = null;
        try {
            baseForm = DroolsSubmittedForm.getFromJson(baseFormJson);
        } catch (JsonSyntaxException ex) {
            BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), ex);
            throw new BadRequestException();
        }

        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        if (baseForm != null) {
            submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
        } else {
            throw new NoResultGenerated("No result generated!");
        }
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForm != null) {
            return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                    .generateXML();
        } else {
            BaseFormDroolsEngineLogger.severe(this.getClass().getName(), "No result genereated!");
            throw new NoResultGenerated("No result generated!");
        }
    }

}