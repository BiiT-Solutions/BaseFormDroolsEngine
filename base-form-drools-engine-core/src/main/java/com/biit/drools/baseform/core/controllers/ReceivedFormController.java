package com.biit.drools.baseform.core.controllers;


import com.biit.drools.baseform.core.converters.ReceivedFormConverter;
import com.biit.drools.baseform.core.converters.models.ReceivedFormConverterRequest;
import com.biit.drools.baseform.core.exceptions.FormNotFoundException;
import com.biit.drools.baseform.core.models.ReceivedFormDTO;
import com.biit.drools.baseform.core.providers.ReceivedFormProvider;
import com.biit.drools.baseform.persistence.entities.ReceivedForm;
import com.biit.drools.baseform.persistence.repositories.ReceivedFormRepository;
import com.biit.server.controller.ElementController;
import com.biit.server.security.IUserOrganizationProvider;
import com.biit.server.security.model.IUserOrganization;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ReceivedFormController extends ElementController<ReceivedForm, Long, ReceivedFormDTO, ReceivedFormRepository,
        ReceivedFormProvider, ReceivedFormConverterRequest, ReceivedFormConverter> {

    @Autowired
    protected ReceivedFormController(ReceivedFormProvider provider, ReceivedFormConverter converter,
                                     List<IUserOrganizationProvider<? extends IUserOrganization>> userOrganizationProvider) {
        super(provider, converter, userOrganizationProvider);
    }

    @Override
    protected ReceivedFormConverterRequest createConverterRequest(ReceivedForm receivedForm) {
        return new ReceivedFormConverterRequest(receivedForm);
    }

    public ReceivedFormDTO findLatest(String name, Integer version, String organization, String createdBy) {
        return convert(getProvider()
                .findLatest(name, version, createdBy, organization)
                .orElseThrow(() -> new FormNotFoundException(this.getClass(),
                        "No form found with name '" + name + "', version '" + version + "', creator '"
                                + createdBy + "' and organization '" + organization + "'.")));
    }

    public List<ReceivedFormDTO> findBy(String name, Integer version, String organization, String createdBy,
                                        LocalDateTime lowerTimeBoundary, LocalDateTime upperTimeBoundary) {
        return convertAll(getProvider().findBy(name, version, organization, createdBy, lowerTimeBoundary, upperTimeBoundary));
    }
}
