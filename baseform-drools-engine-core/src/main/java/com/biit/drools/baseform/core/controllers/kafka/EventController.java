package com.biit.drools.baseform.core.controllers.kafka;

import com.biit.drools.baseform.core.controllers.FormResultController;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.form.result.FormResult;
import com.biit.kafka.consumers.EventListener;
import com.biit.kafka.events.Event;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.TimeZone;


@Controller
public class EventController {
    private static final String ORGANIZATION = "organization";
    private static final String PROCESS = "process";

    private final EventListener eventListener;
    private final EventConsumerListener eventConsumerListener;
    private final ObjectMapper objectMapper;

    private final FormResultController formResultController;


    public EventController(EventListener eventListener, EventConsumerListener eventConsumerListener, ObjectMapper objectMapper,
                           FormResultController formResultController) {
        this.eventListener = eventListener;
        this.eventConsumerListener = eventConsumerListener;
        this.objectMapper = objectMapper;
        this.formResultController = formResultController;

        //Listen to topic
        eventListener.addListener((event, offset, key, partition, topic, timeStamp) -> {
            BaseFormDroolsEngineLogger.debug(this.getClass(), "Received event '{}' on topic '{}', key '{}', partition '{}' at '{}'",
                    event, topic, key, partition, LocalDateTime.ofInstant(Instant.ofEpochMilli(timeStamp),
                            TimeZone.getDefault().toZoneId()));

            formResultController.execute(convert(event, topic));
        });
    }


    private FormResult convert(Event event, String topic) {
        return event.getEntity(FormResult.class);
    }
}
