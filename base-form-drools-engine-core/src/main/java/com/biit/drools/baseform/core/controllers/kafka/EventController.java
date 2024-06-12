package com.biit.drools.baseform.core.controllers.kafka;

import com.biit.drools.baseform.core.controllers.FormResultController;
import com.biit.drools.baseform.core.controllers.SubmittedFormController;
import com.biit.drools.baseform.core.converters.EventConverter;
import com.biit.drools.baseform.persistence.repositories.ReceivedFormRepository;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.kafka.consumers.EventListener;
import com.biit.kafka.events.Event;
import com.biit.kafka.events.EventCustomProperties;
import com.biit.kafka.logger.EventsLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.TimeZone;


@Controller
public class EventController {

    private final ReceivedFormRepository receivedFormRepository;

    private final FormResultController formResultController;

    private final EventConverter eventConverter;

    private final SubmittedFormController submittedFormController;


    public EventController(@Autowired(required = false) EventListener eventListener, ReceivedFormRepository receivedFormRepository,
                           FormResultController formResultController, EventConverter eventConverter,
                           SubmittedFormController submittedFormController) {
        this.receivedFormRepository = receivedFormRepository;
        this.formResultController = formResultController;
        this.eventConverter = eventConverter;
        this.submittedFormController = submittedFormController;

        //Listen to topic
        if (eventListener != null) {
            eventListener.addListener((event, offset, groupId, key, partition, topic, timeStamp) ->
                    eventHandler(event, groupId, key, partition, topic, timeStamp));
        }
    }

    public void eventHandler(Event event, String groupId, String key, int partition, String topic, long timeStamp) {
        EventsLogger.debug(this.getClass(), "Received event '{}' on topic '{}', group '{}', key '{}', partition '{}' at '{}'",
                event, topic, groupId, key, partition, LocalDateTime.ofInstant(Instant.ofEpochMilli(timeStamp),
                        TimeZone.getDefault().toZoneId()));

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
            formResultController.process(formResult, createdBy, event.getOrganization());
        } catch (Exception e) {
            //Not a FormResult but maybe a SubmittedForm.
            try {
                final SubmittedForm submittedForm = getSubmittedForm(event, createdBy);
                EventsLogger.info(this.getClass(), "Received Submitted Form '{}'.", submittedForm.getName());
                EventsLogger.debug(this.getClass(), "With content:\n '{}'.", submittedForm.toJson());
                receivedFormRepository.save(eventConverter.getReceivedForm(event, submittedForm));
                EventsLogger.debug(this.getClass(), "Form '{}' saved.", submittedForm.getName());
                submittedFormController.process(submittedForm, createdBy, event.getOrganization());
            } catch (Exception ignored) {
                EventsLogger.severe(this.getClass(), "Invalid event received!!\n" + event);
            }
        }
    }


    private FormResult getFomResult(Event event, String createdBy) {
        final FormResult formResult = event.getEntity(FormResult.class);
        formResult.setSubmittedBy(createdBy);
        return formResult;
    }

    private SubmittedForm getSubmittedForm(Event event, String createdBy) {
        final SubmittedForm submittedForm = event.getEntity(SubmittedForm.class);
        submittedForm.setSubmittedBy(createdBy);
        return submittedForm;
    }

}
