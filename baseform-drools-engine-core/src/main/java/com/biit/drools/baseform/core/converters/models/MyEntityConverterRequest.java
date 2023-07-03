package com.biit.drools.baseform.core.converters.models;

import com.biit.server.converters.models.ConverterRequest;
import com.biit.drools.baseform.persistence.entities.MyEntity;

public class MyEntityConverterRequest extends ConverterRequest<MyEntity> {
    public MyEntityConverterRequest(MyEntity myEntity) {
        super(myEntity);
    }
}
