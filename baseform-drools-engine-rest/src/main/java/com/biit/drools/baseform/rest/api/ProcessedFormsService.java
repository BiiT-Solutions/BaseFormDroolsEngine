package com.biit.drools.baseform.rest.api;

import com.biit.drools.baseform.core.controllers.ProcessedFormController;
import com.biit.drools.baseform.core.converters.ProcessedFormConverter;
import com.biit.drools.baseform.core.converters.models.ProcessedFormConverterRequest;
import com.biit.drools.baseform.core.models.ProcessedFormDTO;
import com.biit.drools.baseform.core.providers.ProcessedFormProvider;
import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.drools.baseform.persistence.repositories.ProcessedFormRepository;
import com.biit.server.rest.BasicServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/processed")
@SecurityRequirement(name = "bearerAuth")
public class ProcessedFormsService extends BasicServices<ProcessedForm, ProcessedFormDTO, ProcessedFormRepository,
        ProcessedFormProvider, ProcessedFormConverterRequest, ProcessedFormConverter, ProcessedFormController> {

    protected ProcessedFormsService(ProcessedFormController controller) {
        super(controller);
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
    public void delete(Long id, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }

    @Operation(summary = "Search forms processed by drools.", description = """
            Parameters:
            - form: the form name.
            - version: the form version.
            - createdBy: who has filled up the form.
            - organization: which organization the form belongs to.
            - startDate: filtering forms from this day.
            - endDate: filtering facts to this day.
            """,
            security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(value = "/find", produces = MediaType.APPLICATION_JSON_VALUE)
    public Collection<ProcessedFormDTO> getForms(
            HttpServletRequest httpRequest,
            @Parameter(name = "form", required = false) @RequestParam(value = "form", required = false) String form,
            @Parameter(name = "version", required = false) @RequestParam(value = "version", required = false) Integer version,
            @Parameter(name = "createdBy", required = false) @RequestParam(value = "createdBy", required = false) String createdBy,
            @Parameter(name = "organization", required = false) @RequestParam(value = "organization", required = false) Long organization,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @Parameter(description = "Forms until the selected date", example = "2023-01-01T00:00:00.00Z")
            @RequestParam(value = "from", required = false) OffsetDateTime from,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @Parameter(description = "Forms until the selected date", example = "2023-01-31T23:59:59.99Z")
            @RequestParam(value = "to", required = false) OffsetDateTime to,
            Authentication authentication, HttpServletRequest request) {

        return getController().findBy(form, version, organization, createdBy,
                from != null ? LocalDateTime.ofInstant(from.toInstant(), ZoneId.systemDefault()) : null,
                to != null ? LocalDateTime.ofInstant(to.toInstant(), ZoneId.systemDefault()) : null);
    }

    @Operation(summary = "Search forms processed by drools.", description = """
            Parameters:
            - form: the form name.
            - version: the form version.
            - createdBy: who has filled up the form.
            - organization: which organization the form belongs to.
            - startDate: filtering forms from this day.
            - endDate: filtering facts to this day.
            """,
            security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(value = "/find/latest", produces = MediaType.APPLICATION_JSON_VALUE)
    public ProcessedFormDTO getLatest(
            HttpServletRequest httpRequest,
            @Parameter(name = "form", required = false) @RequestParam(value = "form", required = false) String form,
            @Parameter(name = "version", required = false) @RequestParam(value = "version", required = false) Integer version,
            @Parameter(name = "createdBy", required = false) @RequestParam(value = "createdBy", required = false) String createdBy,
            @Parameter(name = "organization", required = false) @RequestParam(value = "organization", required = false) Long organization,
            Authentication authentication, HttpServletRequest request) {

        return getController().findLatest(form, version, organization, createdBy);
    }
}
