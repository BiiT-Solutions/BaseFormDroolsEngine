package com.biit.drools.baseform.core.converters.models;

import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.server.converters.models.ConverterRequest;

public class ProcessedFormConverterRequest extends ConverterRequest<ProcessedForm> {
    public ProcessedFormConverterRequest(ProcessedForm myEntity) {
        super(myEntity);
    }
}
