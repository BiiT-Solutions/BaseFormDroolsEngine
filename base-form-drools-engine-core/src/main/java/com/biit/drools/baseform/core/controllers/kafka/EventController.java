package com.biit.drools.baseform.core.controllers.kafka;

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

import com.biit.drools.baseform.core.controllers.FormResultController;
import com.biit.drools.baseform.core.controllers.SubmittedFormController;
import com.biit.drools.baseform.core.converters.EventConverter;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.persistence.repositories.ReceivedFormRepository;
import com.biit.drools.form.DroolsForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.kafka.consumers.EventListener;
import com.biit.kafka.events.Event;
import com.biit.kafka.events.EventCustomProperties;
import com.biit.kafka.logger.EventsLogger;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;


@Controller
@ConditionalOnExpression("${spring.kafka.enabled:false}")
public class EventController {

    private final ReceivedFormRepository receivedFormRepository;

    private final FormResultController formResultController;

    private final EventConverter eventConverter;

    private final SubmittedFormController submittedFormController;

    private final EventSender eventSender;

    @Value("${spring.application.name:#{null}}")
    private String applicationName;

    private EventController() {
        this.receivedFormRepository = null;
        this.formResultController = null;
        this.eventConverter = null;
        this.submittedFormController = null;
        this.eventSender = null;
    }

    @Autowired(required = false)
    public EventController(EventListener eventListener, ReceivedFormRepository receivedFormRepository,
                           FormResultController formResultController, EventConverter eventConverter,
                           SubmittedFormController submittedFormController, EventSender eventSender) {
        this.receivedFormRepository = receivedFormRepository;
        this.formResultController = formResultController;
        this.eventConverter = eventConverter;
        this.submittedFormController = submittedFormController;
        this.eventSender = eventSender;

        //Listen to topic
        if (eventListener != null) {
            eventListener.addListener((event, offset, groupId, key, partition, topic, timeStamp) ->
                    eventHandler(event, groupId, key, partition, topic, timeStamp));
        }
    }

    public synchronized void eventHandler(Event event, String groupId, String key, int partition, String topic, long timeStamp) {
        EventsLogger.debug(this.getClass(), "Received event on topic '{}', group '{}', key '{}', partition '{}' at '{}'",
                topic, groupId, key, partition, LocalDateTime.ofInstant(Instant.ofEpochMilli(timeStamp),
                        TimeZone.getDefault().toZoneId()));

        if (Objects.equals(event.getReplyTo(), applicationName)) {
            EventsLogger.debug(this.getClass(), "Ignoring events sent by myself.");
            return;
        }

        final String createdBy = event.getCustomProperties().get(EventCustomProperties.ISSUER.getTag()) != null
                ? event.getCustomProperties().get(EventCustomProperties.ISSUER.getTag())
                : event.getCreatedBy();

        try {
            //Event is a FormResult
            final FormResult formResult = getFomResult(event, createdBy);
            EventsLogger.info(this.getClass(), "Received Form Result '{}'.", formResult.getLabel());
            EventsLogger.debug(this.getClass(), "With content:\n '{}'.", formResult.toJson());
            receivedFormRepository.save(eventConverter.getReceivedForm(event, formResult));
            EventsLogger.debug(this.getClass(), "Form '{}' saved.", formResult.getLabel());
            final List<DroolsForm> droolsForms = formResultController.process(formResult, createdBy, event.getOrganization());
            droolsForms.forEach(droolsForm -> {
                BaseFormDroolsEngineLogger.info(this.getClass().getName(), "Drools for '{}' finished!", droolsForm.getName());
                eventSender.sendResultEvents(droolsForm, createdBy, event.getOrganization(), event.getSessionId(), event.getUnit());
            });
        } catch (Exception e) {
            if (!(e.getCause() instanceof JsonProcessingException)) {
                EventsLogger.errorMessage(this.getClass(), e);
            }
            //Not a FormResult but maybe a SubmittedForm.
            try {
                final SubmittedForm submittedForm = getSubmittedForm(event, createdBy);
                EventsLogger.info(this.getClass(), "Received Submitted Form '{}'.", submittedForm.getName());
                EventsLogger.debug(this.getClass(), "With content:\n '{}'.", submittedForm.toJson());
                receivedFormRepository.save(eventConverter.getReceivedForm(event, submittedForm));
                EventsLogger.debug(this.getClass(), "Form '{}' saved.", submittedForm.getName());
                final List<DroolsForm> droolsForms = submittedFormController.process(submittedForm, createdBy, event.getOrganization());
                droolsForms.forEach(droolsForm -> {
                    BaseFormDroolsEngineLogger.info(this.getClass().getName(), "Drools for '{}' finished!", droolsForm.getName());
                    eventSender.sendResultEvents(droolsForm, createdBy, event.getOrganization(), event.getSessionId(), event.getUnit());
                });
            } catch (Exception e2) {
                if (!(e2.getCause() instanceof JsonProcessingException)) {
                    EventsLogger.errorMessage(this.getClass(), e);
                }
                EventsLogger.severe(this.getClass(), "Invalid event received!!\n" + event);
            }
        }
    }


    private FormResult getFomResult(Event event, String createdBy) {
        final FormResult formResult = event.getEntity(FormResult.class);
        formResult.setSubmittedBy(createdBy);
        formResult.setSubmittedAt(formResult.getSubmittedAt() != null ? formResult.getSubmittedAt() : event.getCreatedAt());
        formResult.setOrganization(formResult.getOrganization() != null ? formResult.getOrganization() : event.getOrganization());
        return formResult;
    }


    private SubmittedForm getSubmittedForm(Event event, String createdBy) {
        final SubmittedForm submittedForm = event.getEntity(SubmittedForm.class);
        submittedForm.setSubmittedBy(createdBy);
        submittedForm.setSubmittedAt(submittedForm.getSubmittedAt() != null ? submittedForm.getSubmittedAt() : event.getCreatedAt());
        submittedForm.setOrganization(submittedForm.getOrganization() != null ? submittedForm.getOrganization() : event.getOrganization());
        return submittedForm;
    }

}
