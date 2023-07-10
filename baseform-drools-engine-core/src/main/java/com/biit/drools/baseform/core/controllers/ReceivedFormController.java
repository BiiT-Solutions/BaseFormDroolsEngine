package com.biit.drools.baseform.core.controllers;


import com.biit.drools.baseform.core.converters.ReceivedFormConverter;
import com.biit.drools.baseform.core.converters.models.ReceivedFormConverterRequest;
import com.biit.drools.baseform.core.models.ReceivedFormDTO;
import com.biit.drools.baseform.core.providers.ReceivedFormProvider;
import com.biit.drools.baseform.persistence.entities.ReceivedForm;
import com.biit.drools.baseform.persistence.repositories.ReceivedFormRepository;
import com.biit.server.controller.BasicElementController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class ReceivedFormController extends BasicElementController<ReceivedForm, ReceivedFormDTO, ReceivedFormRepository,
        ReceivedFormProvider, ReceivedFormConverterRequest, ReceivedFormConverter> {

    @Autowired
    protected ReceivedFormController(ReceivedFormProvider provider, ReceivedFormConverter converter) {
        super(provider, converter);
    }

    @Override
    protected ReceivedFormConverterRequest createConverterRequest(ReceivedForm receivedForm) {
        return new ReceivedFormConverterRequest(receivedForm);
    }
}
