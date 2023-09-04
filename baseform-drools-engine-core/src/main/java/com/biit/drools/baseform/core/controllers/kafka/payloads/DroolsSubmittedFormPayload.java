package com.biit.drools.baseform.core.controllers.kafka.payloads;

import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.jackson.serialization.ObjectMapperFactory;
import com.biit.kafka.events.EventPayload;
import com.fasterxml.jackson.core.JsonProcessingException;

public class DroolsSubmittedFormPayload implements EventPayload {

    private String json;

    public DroolsSubmittedFormPayload(DroolsSubmittedForm droolsSubmittedForm) {
        try {
            setJson(ObjectMapperFactory.getObjectMapper().writeValueAsString(droolsSubmittedForm));
        } catch (JsonProcessingException e) {
            BaseFormDroolsEngineLogger.errorMessage(this.getClass(), e);
            throw new RuntimeException(e);
        }
    }

    public String getJson() {
        return json;
    }

    public void setJson(String json) {
        this.json = json;
    }
}
