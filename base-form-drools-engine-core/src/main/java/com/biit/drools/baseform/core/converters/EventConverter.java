package com.biit.drools.baseform.core.converters;

/*-
 * #%L
 * Base Form Drools Engine (Core)
 * %%
 * Copyright (C) 2022 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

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
        processedForm.setOrganization(droolsSubmittedForm.getOrganization());
        return processedForm;
    }

    public ReceivedForm getReceivedForm(Event event, FormResult formResult) {
        final ReceivedForm receivedForm = new ReceivedForm();
        receivedForm.setForm(event.getPayload());
        receivedForm.setCreatedBy(event.getCreatedBy());
        receivedForm.setFormName(formResult.getName());
        receivedForm.setFormVersion(formResult.getVersion());
        receivedForm.setOrganization(formResult.getOrganization());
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
        receivedForm.setOrganization(formResult.getOrganization());
        return receivedForm;
    }

    public Event getEvent(DroolsForm droolsForm, String createdBy, String organization, UUID sessionId, String unit) {
        final Event event = new Event(droolsForm.getDroolsSubmittedForm());
        event.setContentType(MediaType.APPLICATION_JSON_VALUE);
        return populateFields(event, droolsForm, createdBy, organization, sessionId, DROOLS_RESULT_EVENT_TYPE, unit);
    }

    public Event getVariableEvent(DroolsForm droolsForm, String variableName, Object value, String createdBy, String organization,
                                  UUID sessionId, String unit) {
        final Event event = new Event(new DroolsVariablePayload(variableName, value.toString()));
        event.setContentType(MediaType.APPLICATION_JSON_VALUE);
        event.setCustomProperty(EventCustomProperties.PARAMETER_TAG, variableName);
        return populateFields(event, droolsForm, createdBy, organization, sessionId, DROOLS_VARIABLE_EVENT_TYPE, unit);
    }

    private Event populateFields(Event event, DroolsForm droolsForm, String createdBy, String organization, UUID sessionId,
                                 String eventType, String unit) {
        event.setMessageId(UUID.randomUUID());
        event.setSubject(EventSubject.CREATED.toString());
        event.setCreatedBy(createdBy);
        event.setCreatedAt(LocalDateTime.now());
        event.setOrganization(organization);
        event.setSessionId(sessionId);
        event.setReplyTo(applicationName);
        event.setUnit(unit);
        if (droolsForm.getLinkedLabel() != null && !droolsForm.getLinkedLabel().isBlank()) {
            event.setTag(droolsForm.getLinkedLabel());
        } else {
            event.setTag(droolsForm.getName());
        }
        event.setCustomProperty(EventCustomProperties.FACT_TYPE, eventType);
        event.setCustomProperty(EventCustomProperties.SOURCE_TAG, droolsForm.getName());
        return event;
    }
}
