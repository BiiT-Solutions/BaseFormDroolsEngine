package com.biit.drools.baseform.rest.api;


import com.biit.drools.baseform.core.controllers.ReceivedFormController;
import com.biit.drools.baseform.core.converters.ReceivedFormConverter;
import com.biit.drools.baseform.core.converters.models.ReceivedFormConverterRequest;
import com.biit.drools.baseform.core.models.ReceivedFormDTO;
import com.biit.drools.baseform.core.providers.ReceivedFormProvider;
import com.biit.drools.baseform.persistence.entities.ReceivedForm;
import com.biit.drools.baseform.persistence.repositories.ReceivedFormRepository;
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
@RequestMapping("/received")
public class ReceivedFormsService extends BasicServices<ReceivedForm, ReceivedFormDTO, ReceivedFormRepository,
        ReceivedFormProvider, ReceivedFormConverterRequest, ReceivedFormConverter, ReceivedFormController> {

    protected ReceivedFormsService(ReceivedFormController controller) {
        super(controller);
    }

    @Operation(hidden = true)
    @Override
    public ReceivedFormDTO add(@RequestBody ReceivedFormDTO dto, Authentication authentication, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }

    @Operation(hidden = true)
    @Override
    public List<ReceivedFormDTO> add(@RequestBody Collection<ReceivedFormDTO> dtos, Authentication authentication, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }

    @Operation(hidden = true)
    @Override
    public ReceivedFormDTO update(@RequestBody ReceivedFormDTO dto, Authentication authentication, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }

    @Operation(hidden = true)
    @Override
    public void delete(@RequestBody ReceivedFormDTO dto, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }

    @Operation(hidden = true)
    @Override
    public void delete(Long id, HttpServletRequest request) {
        throw new UnsupportedOperationException("Method not valid!");
    }
}
