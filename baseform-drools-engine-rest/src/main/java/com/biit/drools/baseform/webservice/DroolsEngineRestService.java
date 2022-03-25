package com.biit.drools.baseform.webservice;

import com.biit.drools.baseform.core.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.webservice.exceptions.BadRequestException;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@RestController
@RequestMapping("/api/v2/drools")
@SecurityRequirement(name = "BiiTBasicSecurity")
public class DroolsEngineRestService {

    private final BaseFormDroolsRulesManager baseFormDroolsRulesManager;

    @Autowired
    public DroolsEngineRestService(BaseFormDroolsRulesManager baseFormDroolsRulesManager) {
        this.baseFormDroolsRulesManager = baseFormDroolsRulesManager;
    }


    @Operation(summary = "Execute drools rules on a Form Result.")
    @PostMapping(value = "/form/result/plain", produces = MediaType.APPLICATION_XML, consumes = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public String executeDroolsEngine(@RequestBody final String baseFormJson) {
        FormResult formResult;
        try {
            formResult = FormResult.fromJson(baseFormJson);
        } catch (JsonSyntaxException ex) {
            throw new BadRequestException("Input cannot be converted to form result");
        }
        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(formResult);
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForm == null) {
            throw new NoResultGenerated("No result generated!");
        }

        return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                .generateXML();
    }

    @Operation(summary = "Execute drools rules on a Form Result.")
    @PostMapping(value = "/form/result", produces = MediaType.APPLICATION_XML, consumes = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public String executeDroolsEngine(@RequestBody final FormResult formResult) {
        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(formResult);
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForm == null) {
            throw new NoResultGenerated("No result generated!");
        }

        return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                .generateXML();
    }

    @Operation(summary = "Execute drools rules on a Submitted Form.")
    @PostMapping(value = "/form/submitted", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public String executeDroolsEngineFromDroolsSubmittedForm(@RequestBody final SubmittedForm baseForm) {
        if (baseForm == null) {
            throw new BadRequestException("Invalid form.");
        }
        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                .generateXML();
    }

}