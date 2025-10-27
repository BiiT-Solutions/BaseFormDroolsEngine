package com.biit.drools.baseform.rest.api;

/*-
 * #%L
 * Base Form Drools Engine (Rest)
 * %%
 * Copyright (C) 2022 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

import com.biit.drools.baseform.core.controllers.FormResultController;
import com.biit.drools.baseform.core.controllers.SubmittedFormController;
import com.biit.drools.baseform.core.exceptions.NoResultGeneratedException;
import com.biit.drools.baseform.rest.api.exceptions.BadRequestException;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.result.FormResult;
import com.biit.form.result.dto.FormResultDTO;
import com.biit.form.result.dto.converter.FormResultConverter;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    private final FormResultConverter formResultConverter;

    @Autowired
    public DroolsEngineRestService(FormResultController formResultController, SubmittedFormController submittedFormController,
                                   FormResultConverter formResultConverter) {

        this.formResultController = formResultController;
        this.submittedFormController = submittedFormController;
        this.formResultConverter = formResultConverter;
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
        formResultController.execute(formResult, authentication.getName(), formResult.getOrganization()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        return generatedXMls;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Form Result.", description = "Accept a baseFormDrools as string. Return only one drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/result/plain/page/{index}", produces = MediaType.APPLICATION_XML, consumes = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.OK)
    public String executeFirstDroolsEngine(
            @PathVariable("index") Integer index,
            @RequestBody final String baseFormJson, Authentication authentication) {
        final FormResult formResult;
        try {
            formResult = FormResult.fromJson(baseFormJson);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Input cannot be converted to form result");
        }
        final List<String> generatedXMls = new ArrayList<>();
        formResultController.execute(formResult, authentication.getName(), formResult.getOrganization()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        if (generatedXMls.isEmpty()) {
            throw new NoResultGeneratedException("No result generated!");
        }
        if (index == null || generatedXMls.size() == 1) {
            return generatedXMls.get(0);
        }
        try {
            return generatedXMls.get(index);
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new com.biit.server.exceptions.BadRequestException(this.getClass(), "No index '" + index
                    + "' available. Total XML generated are '" + generatedXMls.size() + "'.");
        }
    }


    //@Hidden
    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Form Result.", description = "Accept a baseFormDrools. Return a list of drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/result", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public List<String> executeDroolsEngine(@Parameter(description = "Form Result", required = true,
                                                    content = @Content(schema = @Schema(implementation = FormResultDTO.class)))
                                                @RequestBody final FormResultDTO formResult,
                                            Authentication authentication) {
        if (formResult == null) {
            throw new BadRequestException("Invalid form.");
        }
        final List<String> generatedXMls = new ArrayList<>();
        formResultController.execute(formResultConverter.reverse(formResult), authentication.getName(), formResult.getOrganization()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        return generatedXMls;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Form Result.", description = "Accept a baseFormDrools. Return selected drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/result/page/{index}", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public String executeFirstDroolsEngine(
            @PathVariable("index") Integer index,
            @Parameter(description = "Form Result", required = true,
                    content = @Content(schema = @Schema(implementation = FormResultDTO.class))) @RequestBody final FormResultDTO formResult,
            Authentication authentication) {
        if (formResult == null) {
            throw new BadRequestException("Invalid form.");
        }
        final List<String> generatedXMls = new ArrayList<>();
        formResultController.execute(formResultConverter.reverse(formResult), authentication.getName(), formResult.getOrganization()).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        if (generatedXMls.isEmpty()) {
            throw new NoResultGeneratedException("No result generated!");
        }
        if (index == null || generatedXMls.size() == 1) {
            return generatedXMls.get(0);
        }
        try {
            return generatedXMls.get(index);
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new com.biit.server.exceptions.BadRequestException(this.getClass(), "No index '" + index
                    + "' available. Total XMLs generated are '" + generatedXMls.size() + "'.");
        }
    }

    //@Hidden
    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Submitted Form.", description = "Accept a SubmittedForm. Return a list of drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/submitted", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.OK)
    public List<String> executeDroolsEngineFromDroolsSubmittedForm(
            @RequestParam(value = "organization", required = false) String organization,
            @RequestBody final SubmittedForm inputForm, Authentication authentication) {
        if (inputForm == null) {
            throw new BadRequestException("Invalid form.");
        }
        final List<String> generatedXMls = new ArrayList<>();
        submittedFormController.execute(inputForm, authentication.getName(), organization).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        return generatedXMls;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Submitted Form.", description = "Accept a SubmittedForm. Return selected drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/submitted/page/{index}", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.OK)
    public String executeFirstDroolsEngineFromDroolsSubmittedForm(
            @PathVariable("index") Integer index,
            @RequestParam(value = "organization", required = false) String organization,
            @RequestBody final SubmittedForm inputForm, Authentication authentication) {
        if (inputForm == null) {
            throw new BadRequestException("Invalid form.");
        }
        final List<String> generatedXMls = new ArrayList<>();
        submittedFormController.execute(inputForm, authentication.getName(), organization).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        if (generatedXMls.isEmpty()) {
            throw new NoResultGeneratedException("No result generated!");
        }
        if (index == null || generatedXMls.size() == 1) {
            return generatedXMls.get(0);
        }
        try {
            return generatedXMls.get(index);
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new com.biit.server.exceptions.BadRequestException(this.getClass(), "No index '" + index
                    + "' available. Total XMLs generated are '" + generatedXMls.size() + "'.");
        }
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Submitted Form.",
            description = "Accept a SubmittedForm as string. Return a list of drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/submitted/plain", produces = MediaType.APPLICATION_JSON, consumes = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.OK)
    public List<String> executeDroolsEngineFromDroolsSubmittedFormPlain(
            @RequestParam(value = "organization", required = false) String organization,
            @RequestBody final String submittedFormJson, Authentication authentication) {
        final SubmittedForm submittedForm;
        try {
            submittedForm = SubmittedForm.getFromJson(submittedFormJson);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Input cannot be converted to form result");
        }
        final List<String> generatedXMls = new ArrayList<>();
        submittedFormController.execute(submittedForm, authentication.getName(), organization).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        return generatedXMls;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Submitted Form.", description = "Accept a SubmittedForm as string. Return only one drools answers as a XML",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/form/submitted/plain/page/{index}", produces = MediaType.APPLICATION_XML, consumes = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.OK)
    public String executeFirstDroolsEngineFromDroolsSubmittedFormPlain(
            @PathVariable("index") Integer index,
            @RequestParam(value = "organization", required = false) String organization,
            @RequestBody final String submittedFormJson, Authentication authentication) {
        final SubmittedForm submittedForm;
        try {
            submittedForm = SubmittedForm.getFromJson(submittedFormJson);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Input cannot be converted to form result");
        }
        final List<String> generatedXMls = new ArrayList<>();
        submittedFormController.execute(submittedForm, authentication.getName(), organization).forEach(droolsForm ->
                generatedXMls.add(((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).generateXML()));
        if (generatedXMls.isEmpty()) {
            throw new NoResultGeneratedException("No result generated!");
        }
        if (index == null || generatedXMls.size() == 1) {
            return generatedXMls.get(0);
        }
        try {
            return generatedXMls.get(index);
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new com.biit.server.exceptions.BadRequestException(this.getClass(), "No index '" + index
                    + "' available. Total XMLs generated are '" + generatedXMls.size() + "'.");
        }
    }
}
