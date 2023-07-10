package com.biit.drools.baseform.core.controllers;


import com.biit.drools.baseform.core.converters.ProcessedFormConverter;
import com.biit.drools.baseform.core.converters.models.ProcessedFormConverterRequest;
import com.biit.drools.baseform.core.models.ProcessedFormDTO;
import com.biit.drools.baseform.core.providers.ProcessedFormProvider;
import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.drools.baseform.persistence.repositories.ProcessedFormRepository;
import com.biit.server.controller.BasicElementController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class ProcessedFormController extends BasicElementController<ProcessedForm, ProcessedFormDTO, ProcessedFormRepository,
        ProcessedFormProvider, ProcessedFormConverterRequest, ProcessedFormConverter> {

    @Autowired
    protected ProcessedFormController(ProcessedFormProvider provider, ProcessedFormConverter converter) {
        super(provider, converter);
    }

    @Override
    protected ProcessedFormConverterRequest createConverterRequest(ProcessedForm processedForm) {
        return new ProcessedFormConverterRequest(processedForm);
    }
}
