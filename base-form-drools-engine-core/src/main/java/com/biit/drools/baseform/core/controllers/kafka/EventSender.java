package com.biit.drools.baseform.core.controllers.kafka;

import com.biit.drools.baseform.core.converters.EventConverter;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.kafka.events.KafkaEventTemplate;
import com.biit.kafka.logger.EventsLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@ConditionalOnExpression("${spring.kafka.enabled:false}")
public class EventSender {

    @Value("${spring.kafka.send.topic:}")
    private String sendTopic;

    @Value("${spring.kafka.send.variable.topic:#{null}}")
    private String sendVariableTopic;

    private final KafkaEventTemplate kafkaTemplate;

    private final EventConverter eventConverter;

    private EventSender() {
        this.kafkaTemplate = null;
        this.eventConverter = null;
    }

    @Autowired(required = false)
    public EventSender(KafkaEventTemplate kafkaTemplate, EventConverter eventConverter) {
        this.kafkaTemplate = kafkaTemplate;
        this.eventConverter = eventConverter;
    }

    public void sendResultEvents(DroolsForm response, String executedBy, String organization, UUID sessionId, String unit) {
        EventsLogger.debug(this.getClass().getName(), "Preparing for sending events...");
        if (kafkaTemplate != null && sendTopic != null && !sendTopic.isEmpty()) {
            //Send the complete form as an event.
            kafkaTemplate.send(sendTopic, eventConverter.getEvent(response, executedBy, organization, sessionId, unit));
            EventsLogger.debug(this.getClass().getName(), "Event with results from '{}' send!", response.getName());

            //Send formVariables as event.
            final DroolsSubmittedForm droolsSubmittedForm = ((DroolsSubmittedForm) response.getDroolsSubmittedForm());
            final Map<String, Object> formVariables = droolsSubmittedForm.getAllVariablesValue();
            if (formVariables != null) {
                EventsLogger.debug(this.getClass().getName(), "Variables obtained by drools are:\n{}\n", formVariables.entrySet());
                for (Map.Entry<String, Object> variable : formVariables.entrySet()) {
                    kafkaTemplate.send(sendVariableTopic != null ? sendVariableTopic : sendTopic,
                            eventConverter.getVariableEvent(response, variable.getKey(), variable.getValue(),
                                    executedBy, organization, sessionId, unit));
                    EventsLogger.debug(this.getClass().getName(), "Event with variable '{}' and value '{}' send!",
                            variable.getKey(), variable.getValue());
                }
            }
        } else {
            EventsLogger.warning(this.getClass().getName(), "Send topic not defined!");
        }
    }
}
