package com.biit.drools.baseform.rest.api;

import com.biit.drools.baseform.core.controllers.FormResultController;
import com.biit.drools.baseform.core.controllers.SubmittedFormController;
import com.biit.drools.baseform.core.exceptions.NoResultGenerated;
import com.biit.drools.baseform.rest.api.exceptions.BadRequestException;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.ws.rs.core.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


@RestController
@RequestMapping("/drools")
@SecurityRequirement(name = "bearerAuth")
public class DroolsEngineRestService {
    private final FormResultController formResultController;
    private final SubmittedFormController submittedFormController;

    @Autowired
    public DroolsEngineRestService(FormResultController formResultController, SubmittedFormController submittedFormController) {

        this.formResultController = formResultController;
        this.submittedFormController = submittedFormController;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Form Result.", description = "Accept a baseFormDrools as string. Return a list of drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/result/plain", produces = MediaType.APPLICATION_JSON, consumes = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.OK)
    public List<String> executeDroolsEngine(@RequestBody final String baseFormJson, Authentication authentication) {
        final FormResult formResult;
        try {
            formResult = FormResult.fromJson(baseFormJson);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Input cannot be converted to form result");
        }
        final List<String> generatedXMls = new ArrayList<>();
        formResultController.execute(formResult, authentication.getName()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        return generatedXMls;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Form Result.", description = "Accept a baseFormDrools as string. Return only one drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/result/plain/first", produces = MediaType.APPLICATION_XML, consumes = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.OK)
    public String executeFirstDroolsEngine(@RequestBody final String baseFormJson, Authentication authentication) {
        final FormResult formResult;
        try {
            formResult = FormResult.fromJson(baseFormJson);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Input cannot be converted to form result");
        }
        final List<String> generatedXMls = new ArrayList<>();
        formResultController.execute(formResult, authentication.getName()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        if (generatedXMls.isEmpty()) {
            throw new NoResultGenerated("No result generated!");
        }
        return generatedXMls.get(0);
    }


    //@Hidden
    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Form Result.", description = "Accept a baseFormDrools. Return a list of drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/result", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public List<String> executeDroolsEngine(@Parameter(description = "Form Result", required = true,
            content = @Content(schema = @Schema(implementation = FormResult.class))) @RequestBody final FormResult formResult,
                                            Authentication authentication) {
        if (formResult == null) {
            throw new BadRequestException("Invalid form.");
        }
        final List<String> generatedXMls = new ArrayList<>();
        formResultController.execute(formResult, authentication.getName()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        return generatedXMls;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Form Result.", description = "Accept a baseFormDrools. Return only one drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/result/first", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public String executeFirstDroolsEngine(@Parameter(description = "Form Result", required = true,
            content = @Content(schema = @Schema(implementation = FormResult.class))) @RequestBody final FormResult formResult,
                                           Authentication authentication) {
        if (formResult == null) {
            throw new BadRequestException("Invalid form.");
        }
        final List<String> generatedXMls = new ArrayList<>();
        formResultController.execute(formResult, authentication.getName()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        if (generatedXMls.isEmpty()) {
            throw new NoResultGenerated("No result generated!");
        }
        return generatedXMls.get(0);
    }

    //@Hidden
    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Submitted Form.", description = "Accept a SubmittedForm. Return a list of drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/submitted", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.OK)
    public List<String> executeDroolsEngineFromDroolsSubmittedForm(@RequestBody final SubmittedForm inputForm, Authentication authentication) {
        if (inputForm == null) {
            throw new BadRequestException("Invalid form.");
        }
        final List<String> generatedXMls = new ArrayList<>();
        submittedFormController.execute(inputForm, authentication.getName()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        return generatedXMls;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Submitted Form.", description = "Accept a SubmittedForm. Return only one drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/submitted/first", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.OK)
    public String executeFirstDroolsEngineFromDroolsSubmittedForm(@RequestBody final SubmittedForm inputForm, Authentication authentication) {
        if (inputForm == null) {
            throw new BadRequestException("Invalid form.");
        }
        final List<String> generatedXMls = new ArrayList<>();
        submittedFormController.execute(inputForm, authentication.getName()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        if (generatedXMls.isEmpty()) {
            throw new NoResultGenerated("No result generated!");
        }
        return generatedXMls.get(0);
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Submitted Form.",
            description = "Accept a SubmittedForm as string. Return a list of drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/submitted/plain", produces = MediaType.APPLICATION_JSON, consumes = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.OK)
    public List<String> executeDroolsEngineFromDroolsSubmittedFormPlain(@RequestBody final String submittedFormJson, Authentication authentication) {
        final SubmittedForm submittedForm;
        try {
            submittedForm = SubmittedForm.getFromJson(submittedFormJson);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Input cannot be converted to form result");
        }
        final List<String> generatedXMls = new ArrayList<>();
        submittedFormController.execute(submittedForm, authentication.getName()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        return generatedXMls;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Submitted Form.", description = "Accept a SubmittedForm as string. Return only one drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/submitted/plain/first", produces = MediaType.APPLICATION_XML, consumes = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.OK)
    public String executeFirstDroolsEngineFromDroolsSubmittedFormPlain(@RequestBody final String submittedFormJson, Authentication authentication) {
        final SubmittedForm submittedForm;
        try {
            submittedForm = SubmittedForm.getFromJson(submittedFormJson);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Input cannot be converted to form result");
        }
        final List<String> generatedXMls = new ArrayList<>();
        submittedFormController.execute(submittedForm, authentication.getName()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        if (generatedXMls.isEmpty()) {
            throw new NoResultGenerated("No result generated!");
        }
        return generatedXMls.get(0);
    }
}
