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

import java.util.List;

@RestController
@RequestMapping("/drools/element")
@SecurityRequirement(name = "bearerAuth")
public class DroolsSubmittedFormsService {


    private final FormResultController formResultController;
    private final SubmittedFormController submittedFormController;
    private final FormResultConverter formResultConverter;

    @Autowired
    public DroolsSubmittedFormsService(FormResultController formResultController, SubmittedFormController submittedFormController,
                                       FormResultConverter formResultConverter) {
        this.formResultController = formResultController;
        this.submittedFormController = submittedFormController;
        this.formResultConverter = formResultConverter;
    }


    //@Hidden
    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Form Result.", description = "Accept a baseFormDrools. Return drools answers as a JSON",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/forms/results", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public List<DroolsSubmittedForm> executeDroolsEngine(@Parameter(description = "Form Result", required = true,
                                                                 content = @Content(schema = @Schema(implementation = FormResult.class)))
                                                         @RequestBody final FormResultDTO formResult,
                                                         Authentication authentication) {
        if (formResult == null) {
            throw new BadRequestException("Invalid form.");
        }
        return formResultController.execute(formResultConverter.reverse(formResult), authentication.getName(),
                formResult.getOrganization()).stream().map(droolsForm ->
                (DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).toList();
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Form Result.", description = "Accept a baseFormDrools. Return selected drools answers as a JSON",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/forms/results/page/{index}", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DroolsSubmittedForm executeFirstDroolsEngine(
            @PathVariable("index") Integer index,
            @Parameter(description = "Form Result", required = true,
                    content = @Content(schema = @Schema(implementation = FormResult.class))) @RequestBody final FormResultDTO formResult,
            Authentication authentication) {
        if (formResult == null) {
            throw new BadRequestException("Invalid form.");
        }
        final List<DroolsSubmittedForm> forms = formResultController.execute(formResultConverter.reverse(formResult), authentication.getName(),
                formResult.getOrganization()).stream().map(droolsForm ->
                (DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).toList();
        if (forms.isEmpty()) {
            throw new NoResultGeneratedException("No result generated!");
        }
        if (index == null || forms.size() == 1) {
            return forms.get(0);
        }
        try {
            return forms.get(index);
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new com.biit.server.exceptions.BadRequestException(this.getClass(), "No index '" + index
                    + "' available. Total Forms generated are '" + forms.size() + "'.");
        }
    }


    //@Hidden
    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Submitted Form.", description = "Accept a SubmittedForm. Return a list of drools answers as a JSON",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/forms/submitted", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.OK)
    public List<DroolsSubmittedForm> executeDroolsEngineFromDroolsSubmittedForm(
            @RequestParam(value = "organization", required = false) String organization,
            @RequestBody final SubmittedForm inputForm, Authentication authentication) {
        if (inputForm == null) {
            throw new BadRequestException("Invalid form.");
        }
        return submittedFormController.execute(inputForm, authentication.getName(), organization).stream().map(droolsForm ->
                (DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).toList();
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Execute drools rules on a Submitted Form.",
            description = "Accept a SubmittedForm. Return selected element from drools answers as a JSON",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/forms/submitted/page/{index}", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.OK)
    public DroolsSubmittedForm executeFirstDroolsEngineFromDroolsSubmittedForm(
            @PathVariable("index") Integer index,
            @RequestParam(value = "organization", required = false) String organization,
            @RequestBody final SubmittedForm inputForm, Authentication authentication) {
        if (inputForm == null) {
            throw new BadRequestException("Invalid form.");
        }
        final List<DroolsSubmittedForm> forms = submittedFormController.execute(inputForm, authentication.getName(), organization).stream().map(droolsForm ->
                (DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).toList();
        if (forms.isEmpty()) {
            throw new NoResultGeneratedException("No result generated!");
        }
        if (index == null || forms.size() == 1) {
            return forms.get(0);
        }
        try {
            return forms.get(index);
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new com.biit.server.exceptions.BadRequestException(this.getClass(), "No index '" + index
                    + "' available. Total Forms generated are '" + forms.size() + "'.");
        }
    }
}
