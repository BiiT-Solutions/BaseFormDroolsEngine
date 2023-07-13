package com.biit.drools.baseform.core.json;

import com.biit.form.entity.BaseFormMetadata;
import com.biit.form.jackson.serialization.ObjectMapperFactory;
import com.fasterxml.jackson.core.JsonProcessingException;

/**
 * This class takes a java class and transforms it to a json string<br>
 * Used to convert the global variables array to a json string and store it
 */
public final class BaseFormMetadataFromJson {

    private BaseFormMetadataFromJson() {

    }

    public static BaseFormMetadata fromJson(String jsonString) throws JsonProcessingException {
            return ObjectMapperFactory.getObjectMapper().readValue(jsonString, BaseFormMetadata.class);
    }
}
