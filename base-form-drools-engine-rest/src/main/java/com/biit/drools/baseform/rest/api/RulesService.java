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

import com.biit.drools.baseform.core.controllers.RulesController;
import com.biit.drools.baseform.persistence.entities.GlobalVariables;
import com.biit.drools.baseform.persistence.entities.Rules;
import com.biit.drools.global.variables.DroolsGlobalVariable;
import com.biit.form.entity.BaseFormMetadata;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.ws.rs.core.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/rules")
@SecurityRequirement(name = "bearerAuth")
public class RulesService {

    private final RulesController rulesController;

    public RulesService(RulesController rulesController) {
        this.rulesController = rulesController;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Add new stored rules in a zip. Will override any existing rule for the selected form",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/forms/zip", consumes = MediaType.MULTIPART_FORM_DATA, produces = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.CREATED)
    public Rules addRules(
            @Parameter(description = "Zip file containing the metadata and the ABCD rules file.", required = true)
            @RequestParam(value = "zip", required = false) MultipartFile zipContent,
            Authentication authentication) {

        return rulesController.save(zipContent, authentication.getName());
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Add new stored rules metadata. Will create the rules entity if does not exists.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/forms/metadata", consumes = MediaType.APPLICATION_JSON, produces = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.CREATED)
    public Rules addRulesMetadata(
            @RequestBody BaseFormMetadata metadata,
            Authentication authentication) {
        return rulesController.save(metadata, authentication.getName());
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Add new stored rules metadata. Will create the rules entity if does not exists.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/forms/{formName}/versions/{formVersion}/organizations/{organization}/drools",
            consumes = MediaType.TEXT_PLAIN, produces = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.CREATED)
    public Rules addRulesContent(
            @Parameter(description = "Form name.", required = true)
            @PathVariable("formName") String formName,
            @Parameter(description = "Form version.", required = true)
            @PathVariable("formVersion") int formVersion,
            @Parameter(description = "Organization.", required = true)
            @PathVariable("organization") String organization,
            @Parameter(description = "Metadata obtained from Webforms. Describes each form which rules can execute", required = true)
            @RequestBody String droolsRules,
            Authentication authentication) {

        return rulesController.save(formName, formVersion, organization, droolsRules, authentication.getName());
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Add new stored global variables. Will create the rules entity if does not exists.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/forms/{formName}/versions/{formVersion}/global-variables",
            consumes = MediaType.APPLICATION_JSON, produces = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.CREATED)
    public GlobalVariables addRulesGlobalVariables(
            @Parameter(description = "Form name.", required = true)
            @PathVariable("formName") String formName,
            @Parameter(description = "Form version.", required = true)
            @PathVariable("formVersion") int formVersion,
            @Parameter(description = "Array of global variables", required = true)
            @RequestBody List<DroolsGlobalVariable> globalVariables,
            Authentication authentication) {
        return rulesController.save(formName, formVersion, globalVariables, authentication.getName());
    }


    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Get the stored rules.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/forms/{formName}/versions/{formVersion}/organizations/{organization}", produces = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.OK)
    public Rules getRules(
            @Parameter(description = "Form name.", required = true)
            @PathVariable("formName") String formName,
            @Parameter(description = "Form version.", required = true)
            @PathVariable("formVersion") int formVersion,
            @Parameter(description = "Organization.", required = true)
            @PathVariable("organization") String organization,
            Authentication authentication) {
        return rulesController.findByNameAndVersion(formName, formVersion, organization);
    }


    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Get the stored rules.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/forms/{formName}/versions/{formVersion}/organizations/{organization}/plain", produces = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.OK)
    public String getRulesPlain(
            @Parameter(description = "Form name.", required = true)
            @PathVariable("formName") String formName,
            @Parameter(description = "Form version.", required = true)
            @PathVariable("formVersion") int formVersion,
            @Parameter(description = "Organization.", required = true)
            @PathVariable("organization") String organization,
            Authentication authentication) {
        return rulesController.findByNameAndVersion(formName, formVersion, organization).getDroolsRules();
    }


    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Get the stored global variables.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/forms/{formName}/versions/{formVersion}/global-variables", produces = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.OK)
    public GlobalVariables getGlobalVariables(
            @Parameter(description = "Form name.", required = true)
            @PathVariable("formName") String formName,
            @Parameter(description = "Form version.", required = true)
            @PathVariable("formVersion") int formVersion,
            Authentication authentication) {
        return rulesController.findGlobalVariablesByNameAndVersion(formName, formVersion);
    }
}
