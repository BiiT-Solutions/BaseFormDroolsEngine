package com.biit.drools.baseform.core.controllers;

import com.biit.drools.baseform.core.converters.EventConverter;
import com.biit.drools.baseform.core.engine.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.core.engine.DroolsSubmittedFormCreatorFromBaseForm;
import com.biit.drools.baseform.core.exceptions.NoResultGenerated;
import com.biit.drools.baseform.core.exceptions.RulesNotFoundException;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.persistence.repositories.GlobalVariablesRepository;
import com.biit.drools.baseform.persistence.repositories.ProcessedFormRepository;
import com.biit.drools.baseform.persistence.repositories.RulesRepository;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.kafka.events.KafkaEventTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class FormResultController {

    @Value("${spring.kafka.send.topic:}")
    private String sendTopic;

    private final ProcessedFormRepository processedFormRepository;

    private final KafkaEventTemplate kafkaTemplate;

    private final EventConverter eventConverter;

    private final RulesRepository rulesRepository;
    private final GlobalVariablesRepository globalVariablesRepository;

    public FormResultController(ProcessedFormRepository processedFormRepository, KafkaEventTemplate kafkaTemplate,
                                EventConverter eventConverter, RulesRepository rulesRepository, GlobalVariablesRepository globalVariablesRepository) {
        this.processedFormRepository = processedFormRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.eventConverter = eventConverter;
        this.rulesRepository = rulesRepository;
        this.globalVariablesRepository = globalVariablesRepository;
    }

    public void process(FormResult formResult, String executedBy) {
        final DroolsSubmittedForm response = execute(formResult, executedBy);
        BaseFormDroolsEngineLogger.info(this.getClass().getName(), "Drools for '{}' finished!", response.getName());
        sendResultEvents(response, executedBy);
    }

    private void sendResultEvents(DroolsSubmittedForm response, String executedBy) {
        if (sendTopic != null) {
            //Send the complete form as an event.
            kafkaTemplate.send(sendTopic, eventConverter.getEvent(response, executedBy));
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Event with results from '{}' send!", response.getName());

            //Send formVariables as event.
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Variables obtained by drools are:\n{}\n", response.getVariablesValue().entrySet());
            for (Map.Entry<String, Object> variable : response.getVariablesValue().entrySet()) {
                kafkaTemplate.send(sendTopic, eventConverter.getVariableEvent(variable.getKey(), variable.getValue(), executedBy));
                BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Event with variable '{}' and value '{}' send!",
                        variable.getKey(), variable.getValue());
            }
        } else {
            BaseFormDroolsEngineLogger.warning(this.getClass().getName(), "Send topic not defined!");
        }
    }

    public DroolsSubmittedForm execute(FormResult formResult, String executedBy) {
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        try {
            final ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(formResult);
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");


            if (submittedForm == null) {
                throw new NoResultGenerated("No result generated!");
            }

            final DroolsSubmittedForm droolsSubmittedForm = ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm());
            processedFormRepository.save(eventConverter.getProcessedForm(droolsSubmittedForm, executedBy));
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools result saved!");
            return droolsSubmittedForm;
        } catch (RulesNotFoundException | NoResultGenerated e) {
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "No drools to execute!");
            final DroolsSubmittedFormCreatorFromBaseForm formSubmittedCreator = new DroolsSubmittedFormCreatorFromBaseForm(formResult);
            return (DroolsSubmittedForm) formSubmittedCreator.getSubmittedForm();
        }
    }

}
