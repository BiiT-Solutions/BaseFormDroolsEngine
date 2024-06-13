package com.biit.drools.baseform.rest.api;

import com.biit.drools.baseform.core.controllers.FormResultController;
import com.biit.drools.baseform.core.controllers.ProcessedFormController;
import com.biit.drools.baseform.core.converters.ProcessedFormConverter;
import com.biit.drools.baseform.core.converters.models.ProcessedFormConverterRequest;
import com.biit.drools.baseform.core.models.ProcessedFormDTO;
import com.biit.drools.baseform.core.providers.ProcessedFormProvider;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.drools.baseform.persistence.repositories.ProcessedFormRepository;
import com.biit.drools.baseform.rest.api.exceptions.BadRequestException;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.jackson.serialization.ObjectMapperFactory;
import com.biit.form.result.FormResult;
import com.biit.server.rest.ElementServices;
import com.biit.server.rest.SecurityService;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/processed")
@SecurityRequirement(name = "bearerAuth")
public class ProcessedFormsService extends ElementServices<ProcessedForm, Long, ProcessedFormDTO, ProcessedFormRepository,
        ProcessedFormProvider, ProcessedFormConverterRequest, ProcessedFormConverter, ProcessedFormController> {

    private final SecurityService securityService;
    private final FormResultController formResultController;

    protected ProcessedFormsService(ProcessedFormController controller, SecurityService securityService, FormResultController formResultController) {
        super(controller);
        this.securityService = securityService;
        this.formResultController = formResultController;
    }

    @Operation(hidden = true)
    @Override
    public ProcessedFormDTO add(@RequestBody ProcessedFormDTO dto, Authentication authentication, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }

    @Operation(hidden = true)
    @Override
    public List<ProcessedFormDTO> add(@RequestBody Collection<ProcessedFormDTO> dtos, Authentication authentication, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }

    @Operation(hidden = true)
    @Override
    public ProcessedFormDTO update(@RequestBody ProcessedFormDTO dto, Authentication authentication, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }

    @Operation(hidden = true)
    @Override
    public void delete(@RequestBody ProcessedFormDTO dto, Authentication authentication, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }

    @Operation(hidden = true)
    @Override
    public void delete(Long id, Authentication authentication, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }

    @Operation(summary = "Process a form.", description = "Process a form result and return the result as a Json.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @ResponseStatus(value = HttpStatus.OK)
    @PostMapping(value = "/generate", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public List<ProcessedFormDTO> generateForm(@RequestBody final String baseFormJson, Authentication authentication, HttpServletRequest request) {
        final FormResult formResult;
        try {
            formResult = FormResult.fromJson(baseFormJson);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Input cannot be converted to form result");
        }
        final List<DroolsForm> droolsForms = formResultController.execute(formResult, authentication.getName(), formResult.getOrganization());
        final List<ProcessedFormDTO> processedFormDTOS = new ArrayList<>();
        droolsForms.forEach(droolsForm ->
                processedFormDTOS.add(new ProcessedFormDTO(formResult.getName(), formResult.getVersion(), formResult.getOrganization(),
                        authentication.getName(), droolsForm.getDroolsSubmittedForm().toJson())));
        return processedFormDTOS;
    }

    @Operation(summary = "Search forms processed by drools.", description = """
            Parameters:
            - form: the form name.
            - version: the form version.
            - createdBy: who has filled up the form. (Only available for some roles).
            - organization: which organization the form belongs to.
            - startDate: filtering forms from this day.
            - endDate: filtering facts to this day.
            """,
            security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(value = "/find", produces = MediaType.APPLICATION_JSON_VALUE)
    public Collection<ProcessedFormDTO> getForms(
            HttpServletRequest httpRequest,
            @Parameter(name = "form", required = false) @RequestParam(value = "form", required = false) String form,
            @Parameter(name = "version", required = false) @RequestParam(value = "version", required = false) Integer version,
            @Parameter(name = "createdBy", required = false) @RequestParam(value = "createdBy", required = false) String createdBy,
            @Parameter(name = "organization", required = false) @RequestParam(value = "organization", required = false) String organization,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @Parameter(description = "Forms until the selected date", example = "2023-01-01T00:00:00.00Z")
            @RequestParam(value = "from", required = false) OffsetDateTime from,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @Parameter(description = "Forms until the selected date", example = "2023-01-31T23:59:59.99Z")
            @RequestParam(value = "to", required = false) OffsetDateTime to,
            Authentication authentication, HttpServletRequest request) {

        canBeDoneForDifferentUsers(createdBy, authentication);

        return getController().findBy(form, version, organization, createdBy,
                from != null ? LocalDateTime.ofInstant(from.toInstant(), ZoneId.systemDefault()) : null,
                to != null ? LocalDateTime.ofInstant(to.toInstant(), ZoneId.systemDefault()) : null);
    }

    @Operation(summary = "Search forms processed by drools.", description = """
            Parameters:
            - form: the form name.
            - version: the form version.
            - createdBy: who has filled up the form. (Only available for some roles).
            - organization: which organization the form belongs to.
            - startDate: filtering forms from this day.
            - endDate: filtering facts to this day.
            """,
            security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(value = "/find/latest", produces = MediaType.APPLICATION_JSON_VALUE)
    public ProcessedFormDTO getLatest(
            HttpServletRequest httpRequest,
            @Parameter(name = "form", required = false) @RequestParam(value = "form", required = false) String form,
            @Parameter(name = "version", required = false) @RequestParam(value = "version", required = false) Integer version,
            @Parameter(name = "createdBy", required = false) @RequestParam(value = "createdBy", required = false) String createdBy,
            @Parameter(name = "organization", required = false) @RequestParam(value = "organization", required = false) String organization,
            Authentication authentication, HttpServletRequest request) {

        canBeDoneForDifferentUsers(createdBy, authentication);

        return getController().findLatest(form, version, organization, createdBy);
    }

    @Operation(summary = "Search drools submitted forms.", description = """
            Parameters:
            - form: the form name.
            - version: the form version.
            - createdBy: who has filled up the form. (Only available for some roles).
            - organization: which organization the form belongs to.
            - startDate: filtering forms from this day.
            - endDate: filtering facts to this day.
            """,
            security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(value = "/find/submitted", produces = MediaType.APPLICATION_JSON_VALUE)
    public Collection<DroolsSubmittedForm> getSubmittedForms(
            HttpServletRequest httpRequest,
            @Parameter(name = "form", required = false) @RequestParam(value = "form", required = false) String form,
            @Parameter(name = "version", required = false) @RequestParam(value = "version", required = false) Integer version,
            @Parameter(name = "createdBy", required = false) @RequestParam(value = "createdBy", required = false) String createdBy,
            @Parameter(name = "organization", required = false) @RequestParam(value = "organization", required = false) String organization,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @Parameter(description = "Forms until the selected date", example = "2023-01-01T00:00:00.00Z")
            @RequestParam(value = "from", required = false) OffsetDateTime from,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @Parameter(description = "Forms until the selected date", example = "2023-01-31T23:59:59.99Z")
            @RequestParam(value = "to", required = false) OffsetDateTime to,
            Authentication authentication, HttpServletRequest request) {

        canBeDoneForDifferentUsers(createdBy, authentication);

        final List<ProcessedFormDTO> processedFormDTOS = getController().findBy(form, version, organization, createdBy,
                from != null ? LocalDateTime.ofInstant(from.toInstant(), ZoneId.systemDefault()) : null,
                to != null ? LocalDateTime.ofInstant(to.toInstant(), ZoneId.systemDefault()) : null);

        final List<DroolsSubmittedForm> droolsSubmittedForms = new ArrayList<>();
        for (final ProcessedFormDTO processedFormDTO : processedFormDTOS) {
            try {
                droolsSubmittedForms.add(ObjectMapperFactory.getObjectMapper().readValue(processedFormDTO.getForm(), DroolsSubmittedForm.class));
            } catch (JsonProcessingException e) {
                BaseFormDroolsEngineLogger.errorMessage(this.getClass(), e);
            }
        }
        return droolsSubmittedForms;

    }

    @Operation(summary = "Search drools submitted forms.", description = """
            Parameters:
            - form: the form name.
            - version: the form version.
            - createdBy: who has filled up the form. (Only available for some roles).
            - organization: which organization the form belongs to.
            - startDate: filtering forms from this day.
            - endDate: filtering facts to this day.
            """,
            security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(value = "/find/submitted/latest", produces = MediaType.APPLICATION_JSON_VALUE)
    public DroolsSubmittedForm getLatestSubmitted(
            HttpServletRequest httpRequest,
            @Parameter(name = "form", required = false) @RequestParam(value = "form", required = false) String form,
            @Parameter(name = "version", required = false) @RequestParam(value = "version", required = false) Integer version,
            @Parameter(name = "createdBy", required = false) @RequestParam(value = "createdBy", required = false) String createdBy,
            @Parameter(name = "organization", required = false) @RequestParam(value = "organization", required = false) String organization,
            Authentication authentication, HttpServletRequest request) throws JsonProcessingException {

        canBeDoneForDifferentUsers(createdBy, authentication);

        final ProcessedFormDTO processedFormDTO = getController().findLatest(form, version, organization, createdBy);
        if (processedFormDTO == null) {
            return null;
        }
        return ObjectMapperFactory.getObjectMapper().readValue(processedFormDTO.getForm(), DroolsSubmittedForm.class);
    }

    @Operation(summary = "Search drools submitted forms as XML.", description = """
            Parameters:
            - form: the form name.
            - version: the form version.
            - createdBy: who has filled up the form. (Only available for some roles).
            - organization: which organization the form belongs to.
            - startDate: filtering forms from this day.
            - endDate: filtering facts to this day.
            """,
            security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(value = "/find/xml", produces = MediaType.TEXT_PLAIN_VALUE)
    public Collection<String> getXmls(
            HttpServletRequest httpRequest,
            @Parameter(name = "form", required = false) @RequestParam(value = "form", required = false) String form,
            @Parameter(name = "version", required = false) @RequestParam(value = "version", required = false) Integer version,
            @Parameter(name = "createdBy", required = false) @RequestParam(value = "createdBy", required = false) String createdBy,
            @Parameter(name = "organization", required = false) @RequestParam(value = "organization", required = false) String organization,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @Parameter(description = "Forms until the selected date", example = "2023-01-01T00:00:00.00Z")
            @RequestParam(value = "from", required = false) OffsetDateTime from,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @Parameter(description = "Forms until the selected date", example = "2023-01-31T23:59:59.99Z")
            @RequestParam(value = "to", required = false) OffsetDateTime to,
            Authentication authentication, HttpServletRequest request) {

        canBeDoneForDifferentUsers(createdBy, authentication);

        final List<ProcessedFormDTO> processedFormDTOS = getController().findBy(form, version, organization, createdBy,
                from != null ? LocalDateTime.ofInstant(from.toInstant(), ZoneId.systemDefault()) : null,
                to != null ? LocalDateTime.ofInstant(to.toInstant(), ZoneId.systemDefault()) : null);

        final List<String> droolsSubmittedForms = new ArrayList<>();
        for (final ProcessedFormDTO processedFormDTO : processedFormDTOS) {
            try {
                droolsSubmittedForms.add(ObjectMapperFactory.getObjectMapper().readValue(processedFormDTO.getForm(), DroolsSubmittedForm.class).generateXML());
            } catch (JsonProcessingException e) {
                BaseFormDroolsEngineLogger.errorMessage(this.getClass(), e);
            }
        }
        return droolsSubmittedForms;

    }

    @Operation(summary = "Search drools submitted forms as XML.", description = """
            Parameters:
            - form: the form name.
            - version: the form version.
            - createdBy: who has filled up the form. (Only available for some roles).
            - organization: which organization the form belongs to.
            - startDate: filtering forms from this day.
            - endDate: filtering facts to this day.
            """,
            security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(value = "/find/xml/latest", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getLatestXml(
            HttpServletRequest httpRequest,
            @Parameter(name = "form", required = false) @RequestParam(value = "form", required = false) String form,
            @Parameter(name = "version", required = false) @RequestParam(value = "version", required = false) Integer version,
            @Parameter(name = "createdBy", required = false) @RequestParam(value = "createdBy", required = false) String createdBy,
            @Parameter(name = "organization", required = false) @RequestParam(value = "organization", required = false) String organization,
            Authentication authentication, HttpServletRequest request) throws JsonProcessingException {

        canBeDoneForDifferentUsers(createdBy, authentication);

        final ProcessedFormDTO processedFormDTO = getController().findLatest(form, version, organization, createdBy);
        if (processedFormDTO == null) {
            return null;
        }
        return ObjectMapperFactory.getObjectMapper().readValue(processedFormDTO.getForm(), DroolsSubmittedForm.class).generateXML();
    }
}
