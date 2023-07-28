package com.biit.drools.baseform.core.controllers.kafka;

import com.biit.drools.baseform.core.controllers.FormResultController;
import com.biit.drools.baseform.core.controllers.SubmittedFormController;
import com.biit.drools.baseform.core.converters.EventConverter;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.persistence.repositories.ReceivedFormRepository;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.kafka.consumers.EventListener;
import com.biit.kafka.events.Event;
import com.biit.kafka.events.EventCustomProperties;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.TimeZone;


@Controller
public class EventController {
    private static final String ORGANIZATION = "organization";
    private static final String PROCESS = "process";

    private final ReceivedFormRepository receivedFormRepository;

    private final FormResultController formResultController;

    private final EventConverter eventConverter;

    private final SubmittedFormController submittedFormController;


    public EventController(EventListener eventListener, ReceivedFormRepository receivedFormRepository,
                           FormResultController formResultController, EventConverter eventConverter,
                           SubmittedFormController submittedFormController) {
        this.receivedFormRepository = receivedFormRepository;
        this.formResultController = formResultController;
        this.eventConverter = eventConverter;
        this.submittedFormController = submittedFormController;

        //Listen to topic
        eventListener.addListener((event, offset, key, partition, topic, timeStamp) -> {
            eventHandler(event, key, partition, topic, timeStamp);
        });
    }

    private void eventHandler(Event event, String key, int partition, String topic, long timeStamp) {
        BaseFormDroolsEngineLogger.debug(this.getClass(), "Received event '{}' on topic '{}', key '{}', partition '{}' at '{}'",
                event, topic, key, partition, LocalDateTime.ofInstant(Instant.ofEpochMilli(timeStamp),
                        TimeZone.getDefault().toZoneId()));

        final String createdBy = event.getCustomProperties().get(EventCustomProperties.ISSUER.getTag()) != null
                ? event.getCustomProperties().get(EventCustomProperties.ISSUER.getTag())
                : event.getCreatedBy();

        try {
            //Event is a FormResult
            final FormResult formResult = getFomResult(event);
            BaseFormDroolsEngineLogger.debug(this.getClass(), "Received Form Result '{}'.", formResult.getName());
            receivedFormRepository.save(eventConverter.getReceivedForm(event, formResult));
            BaseFormDroolsEngineLogger.debug(this.getClass(), "Form '{}' saved.", formResult.getName());
            formResultController.process(formResult, createdBy);
        } catch (Exception e) {
            //Not a FormResult but maybe a SubmittedForm.
            try {
                final SubmittedForm submittedForm = getSubmittedForm(event);
                BaseFormDroolsEngineLogger.debug(this.getClass(), "Received Submitted Form '{}'.", submittedForm.getName());
                receivedFormRepository.save(eventConverter.getReceivedForm(event, submittedForm));
                BaseFormDroolsEngineLogger.debug(this.getClass(), "Form '{}' saved.", submittedForm.getName());
                submittedFormController.process(submittedForm, createdBy);
            } catch (Exception ignored) {
                BaseFormDroolsEngineLogger.severe(this.getClass(), "Invalid event received!!\n" + event);
            }
        }
    }


    private FormResult getFomResult(Event event) {
        return event.getEntity(FormResult.class);
    }

    private SubmittedForm getSubmittedForm(Event event) {
        return event.getEntity(SubmittedForm.class);
    }

}
