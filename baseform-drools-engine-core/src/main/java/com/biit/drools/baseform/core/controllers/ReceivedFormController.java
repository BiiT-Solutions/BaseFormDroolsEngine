package com.biit.drools.baseform.core.controllers;


import com.biit.drools.baseform.core.converters.ReceivedFormConverter;
import com.biit.drools.baseform.core.converters.models.ReceivedFormConverterRequest;
import com.biit.drools.baseform.core.exceptions.FormNotFoundException;
import com.biit.drools.baseform.core.models.ReceivedFormDTO;
import com.biit.drools.baseform.core.providers.ReceivedFormProvider;
import com.biit.drools.baseform.persistence.entities.ReceivedForm;
import com.biit.drools.baseform.persistence.repositories.ReceivedFormRepository;
import com.biit.server.controller.BasicElementController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ReceivedFormController extends BasicElementController<ReceivedForm, Long, ReceivedFormDTO, ReceivedFormRepository,
        ReceivedFormProvider, ReceivedFormConverterRequest, ReceivedFormConverter> {

    @Autowired
    protected ReceivedFormController(ReceivedFormProvider provider, ReceivedFormConverter converter) {
        super(provider, converter);
    }

    @Override
    protected ReceivedFormConverterRequest createConverterRequest(ReceivedForm receivedForm) {
        return new ReceivedFormConverterRequest(receivedForm);
    }

    public ReceivedFormDTO findLatest(String name, Integer version, Long organizationId, String createdBy) {
        return convert(getProvider()
                .findLatest(name, version, createdBy, organizationId)
                .orElseThrow(() -> new FormNotFoundException(this.getClass(),
                        "No form found with name '" + name + "', version '" + version + "', creator '"
                                + createdBy + "' and organization '" + organizationId + "'.")));
    }

    public List<ReceivedFormDTO> findBy(String name, Integer version, Long organizationId, String createdBy,
                                        LocalDateTime lowerTimeBoundary, LocalDateTime upperTimeBoundary) {
        return convertAll(getProvider().findBy(name, version, organizationId, createdBy, lowerTimeBoundary, upperTimeBoundary));
    }
}
