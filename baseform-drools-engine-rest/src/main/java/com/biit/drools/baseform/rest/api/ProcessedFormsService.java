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
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/processed")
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
    public void delete(@RequestBody ProcessedFormDTO dto, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }

    @Operation(hidden = true)
    @Override
    public void delete(Long id, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }
}
