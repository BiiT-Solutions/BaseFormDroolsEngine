package com.biit.drools.baseform.core.controllers;


import com.biit.drools.baseform.core.converters.ProcessedFormConverter;
import com.biit.drools.baseform.core.converters.models.ProcessedFormConverterRequest;
import com.biit.drools.baseform.core.exceptions.FormNotFoundException;
import com.biit.drools.baseform.core.models.ProcessedFormDTO;
import com.biit.drools.baseform.core.providers.ProcessedFormProvider;
import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.drools.baseform.persistence.repositories.ProcessedFormRepository;
import com.biit.server.controller.BasicElementController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ProcessedFormController extends BasicElementController<ProcessedForm, Long, ProcessedFormDTO, ProcessedFormRepository,
        ProcessedFormProvider, ProcessedFormConverterRequest, ProcessedFormConverter> {

    @Autowired
    protected ProcessedFormController(ProcessedFormProvider provider, ProcessedFormConverter converter) {
        super(provider, converter);
    }

    @Override
    protected ProcessedFormConverterRequest createConverterRequest(ProcessedForm processedForm) {
        return new ProcessedFormConverterRequest(processedForm);
    }

    public ProcessedFormDTO findLatest(String name, Integer version, Long organizationId, String createdBy) {
        return convert(getProvider()
                .findLatest(name, version, createdBy, organizationId)
                .orElseThrow(() -> new FormNotFoundException(this.getClass(),
                        "No form found with name '" + name + "', version '" + version + "', creator '"
                                + createdBy + "' and organization '" + organizationId + "'.")));
    }

    public List<ProcessedFormDTO> findBy(String name, Integer version, Long organizationId, String createdBy,
                                         LocalDateTime lowerTimeBoundary, LocalDateTime upperTimeBoundary) {
        return convertAll(getProvider().findBy(name, version, organizationId, createdBy, lowerTimeBoundary, upperTimeBoundary));
    }
}
