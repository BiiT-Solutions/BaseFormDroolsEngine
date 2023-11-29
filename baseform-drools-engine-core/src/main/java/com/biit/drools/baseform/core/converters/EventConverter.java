package com.biit.drools.baseform.core.converters;

import com.biit.drools.baseform.core.controllers.kafka.payloads.DroolsSubmittedFormPayload;
import com.biit.drools.baseform.core.controllers.kafka.payloads.DroolsVariablePayload;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.drools.baseform.persistence.entities.ReceivedForm;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.jackson.serialization.ObjectMapperFactory;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.kafka.events.Event;
import com.biit.kafka.events.EventCustomProperties;
import com.biit.kafka.events.EventSubject;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class EventConverter {

    private static final String DROOLS_VARIABLE_EVENT_TYPE = "DroolsVariable";
    private static final String DROOLS_RESULT_EVENT_TYPE = "DroolsResultForm";

    @Value("${spring.application.name:#{null}}")
    private String applicationName;

    public ProcessedForm getProcessedForm(DroolsSubmittedForm droolsSubmittedForm, String executedBy) {
        final ProcessedForm processedForm = new ProcessedForm();
        try {
            processedForm.setForm(ObjectMapperFactory.getObjectMapper().writeValueAsString(droolsSubmittedForm));
        } catch (JsonProcessingException e) {
            BaseFormDroolsEngineLogger.errorMessage(this.getClass(), e);
            return null;
        }
        processedForm.setCreatedBy(executedBy);
        processedForm.setFormName(droolsSubmittedForm.getName());
        if (droolsSubmittedForm.getVersion() != null) {
            processedForm.setFormVersion(droolsSubmittedForm.getVersion());
        } else {
            processedForm.setFormVersion(1);
        }
        processedForm.setOrganizationId(droolsSubmittedForm.getOrganizationId());
        return processedForm;
    }

    public ReceivedForm getReceivedForm(Event event, FormResult formResult) {
        final ReceivedForm receivedForm = new ReceivedForm();
        //receivedForm.setForm(ObjectMapperFactory.getObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(event.getPayload()));
        receivedForm.setForm(event.getPayload());
        receivedForm.setCreatedBy(event.getCreatedBy());
        receivedForm.setFormName(formResult.getName());
        receivedForm.setFormVersion(formResult.getVersion());
        receivedForm.setOrganizationId(formResult.getOrganizationId());
        return receivedForm;
    }

    public ReceivedForm getReceivedForm(Event event, SubmittedForm formResult) {
        final ReceivedForm receivedForm = new ReceivedForm();
        receivedForm.setForm(event.getPayload());
        receivedForm.setCreatedBy(event.getCreatedBy());
        receivedForm.setFormName(formResult.getName());
        if (formResult.getVersion() != null) {
            receivedForm.setFormVersion(formResult.getVersion());
        } else {
            receivedForm.setFormVersion(1);
        }
        receivedForm.setOrganizationId(formResult.getOrganizationId());
        return receivedForm;
    }

    public Event getEvent(DroolsForm droolsForm, String createdBy) {
        final Event event = new Event(new DroolsSubmittedFormPayload((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()));
        event.setCreatedBy(createdBy);
        event.setMessageId(UUID.randomUUID());
        event.setSubject(EventSubject.CREATED.toString());
        event.setContentType(MediaType.APPLICATION_ATOM_XML_VALUE);
        event.setCreatedAt(LocalDateTime.now());
        event.setReplyTo(applicationName);
        if (droolsForm.getLinkedLabel() != null && !droolsForm.getLinkedLabel().isBlank()) {
            event.setTag(droolsForm.getLinkedLabel());
        } else {
            event.setTag(droolsForm.getName());
        }
        event.setCustomProperty(EventCustomProperties.FACT_TYPE, DROOLS_RESULT_EVENT_TYPE);
        event.setCustomProperty(EventCustomProperties.SOURCE_TAG, droolsForm.getName());
        return event;
    }

    public Event getVariableEvent(DroolsForm droolsForm, String variableName, Object value, String createdBy) {
        final Event event = new Event(new DroolsVariablePayload(variableName, value.toString()));
        event.setCreatedBy(createdBy);
        event.setMessageId(UUID.randomUUID());
        event.setSubject(EventSubject.CREATED.toString());
        event.setContentType(MediaType.APPLICATION_JSON_VALUE);
        event.setCreatedAt(LocalDateTime.now());
        event.setReplyTo(applicationName);
        if (droolsForm.getLinkedLabel() != null && !droolsForm.getLinkedLabel().isBlank()) {
            event.setTag(droolsForm.getLinkedLabel());
        } else {
            event.setTag(droolsForm.getName());
        }
        event.setCustomProperty(EventCustomProperties.FACT_TYPE, DROOLS_VARIABLE_EVENT_TYPE);
        event.setCustomProperty(EventCustomProperties.SOURCE_TAG, droolsForm.getName());
        return event;
    }
}
