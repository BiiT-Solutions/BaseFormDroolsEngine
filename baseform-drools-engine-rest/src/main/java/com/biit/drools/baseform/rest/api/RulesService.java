package com.biit.drools.baseform.rest.api;

import com.biit.drools.baseform.core.controllers.RulesController;
import com.biit.drools.baseform.persistence.entities.Rules;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/rules")
@SecurityRequirement(name = "bearerAuth")
public class RulesService {

    private final RulesController rulesController;

    public RulesService(RulesController rulesController) {
        this.rulesController = rulesController;
    }

    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Add new stored rules. Will override any existing rule for the selected form",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/forms/{formName}/versions/{formVersion}", produces = MediaType.APPLICATION_JSON, consumes = MediaType.MULTIPART_FORM_DATA)
    @ResponseStatus(HttpStatus.CREATED)
    public void addRules(
            @Parameter(description = "Form name.", required = true)
            @PathVariable("formName") String formName,
            @Parameter(description = "Form version.", required = true)
            @PathVariable("formVersion") int formVersion,
            @Parameter(description = "Zip file containing the metadata and the ABCD rules file.", required = true)
            @RequestBody MultipartFile zipContent,
            Authentication authentication) {

        rulesController.save(zipContent, authentication.getName());

    }

    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Get the stored rules.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/forms/{formName}/versions/{formVersion}", produces = MediaType.APPLICATION_JSON)
    @ResponseStatus(HttpStatus.OK)
    public Rules getRules(
            @Parameter(description = "Form name.", required = true)
            @PathVariable("formName") String formName,
            @Parameter(description = "Form version.", required = true)
            @PathVariable("formVersion") int formVersion,
            Authentication authentication) {
        return rulesController.findByNameAndVersion(formName, formVersion);
    }

    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Get the stored rules.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/forms/{formName}/versions/{formVersion}/plain", produces = MediaType.TEXT_PLAIN)
    @ResponseStatus(HttpStatus.OK)
    public String getRulesPlain(
            @Parameter(description = "Form name.", required = true)
            @PathVariable("formName") String formName,
            @Parameter(description = "Form version.", required = true)
            @PathVariable("formVersion") int formVersion,
            Authentication authentication) {
        return rulesController.findByNameAndVersion(formName, formVersion).getDroolsRules();
    }
}
