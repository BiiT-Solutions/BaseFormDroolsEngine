package com.biit.drools.baseform.core.converters;

import com.biit.drools.baseform.core.converters.models.ProcessedFormConverterRequest;
import com.biit.drools.baseform.core.models.ProcessedFormDTO;
import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.server.controller.converters.ElementConverter;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class ProcessedFormConverter extends ElementConverter<ProcessedForm, ProcessedFormDTO, ProcessedFormConverterRequest> {


    @Override
    protected ProcessedFormDTO convertElement(ProcessedFormConverterRequest from) {
        final ProcessedFormDTO processedFormDTO = new ProcessedFormDTO();
        BeanUtils.copyProperties(from.getEntity(), processedFormDTO);
        return processedFormDTO;
    }

    @Override
    public ProcessedForm reverse(ProcessedFormDTO to) {
        if (to == null) {
            return null;
        }
        final ProcessedForm processedForm = new ProcessedForm();
        BeanUtils.copyProperties(to, processedForm);
        return processedForm;
    }
}
