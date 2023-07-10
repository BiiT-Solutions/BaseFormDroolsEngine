package com.biit.drools.baseform.core.converters.models;

import com.biit.drools.baseform.persistence.entities.ReceivedForm;
import com.biit.server.converters.models.ConverterRequest;

public class ReceivedFormConverterRequest extends ConverterRequest<ReceivedForm> {
    public ReceivedFormConverterRequest(ReceivedForm myEntity) {
        super(myEntity);
    }
}
