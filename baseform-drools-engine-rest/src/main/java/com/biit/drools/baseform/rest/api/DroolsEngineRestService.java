package com.biit.drools.baseform.rest.api;

import com.biit.drools.baseform.core.engine.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.rest.api.exceptions.BadRequestException;
import com.biit.drools.baseform.rest.api.exceptions.NoResultGenerated;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.google.gson.JsonSyntaxException;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.ws.rs.core.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v2/drools")
@SecurityRequirement(name = "basicUserAndPassword")
public class DroolsEngineRestService {

    private final BaseFormDroolsRulesManager baseFormDroolsRulesManager;

    @Autowired
    public DroolsEngineRestService(BaseFormDroolsRulesManager baseFormDroolsRulesManager) {
        this.baseFormDroolsRulesManager = baseFormDroolsRulesManager;
    }

    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Form Result.")
    @PostMapping(value = "/form/result/plain", produces = MediaType.APPLICATION_XML, consumes = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.OK)
    public String executeDroolsEngine(@RequestBody final String baseFormJson) {
        final FormResult formResult;
        try {
            formResult = FormResult.fromJson(baseFormJson);
        } catch (JsonSyntaxException ex) {
            throw new BadRequestException("Input cannot be converted to form result");
        }
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        final ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(formResult);
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForm == null) {
            throw new NoResultGenerated("No result generated!");
        }

        return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                .generateXML();
    }

    @Hidden
    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Form Result.")
    @PostMapping(value = "/form/result", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.OK)
    public String executeDroolsEngine(@Parameter(description = "Form Result", required = true,
            content = @Content(schema = @Schema(implementation = FormResult.class))) @RequestBody final FormResult formResult) {
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        final ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(formResult);
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForm == null) {
            throw new NoResultGenerated("No result generated!");
        }

        return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                .generateXML();
    }

    //@Hidden
    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Submitted Form.")
    @PostMapping(value = "/form/submitted", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.OK)
    public String executeDroolsEngineFromDroolsSubmittedForm(@RequestBody final SubmittedForm inputForm) {
        if (inputForm == null) {
            throw new BadRequestException("Invalid form.");
        }
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        final ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(inputForm);
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                .generateXML();
    }
}
