package com.biit.drools.baseform.core.controllers;

import com.biit.drools.baseform.core.controllers.kafka.EventSender;
import com.biit.drools.baseform.core.converters.EventConverter;
import com.biit.drools.baseform.core.engine.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.core.exceptions.NoResultGenerated;
import com.biit.drools.baseform.core.exceptions.RulesNotFoundException;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.persistence.repositories.GlobalVariablesRepository;
import com.biit.drools.baseform.persistence.repositories.ProcessedFormRepository;
import com.biit.drools.baseform.persistence.repositories.RulesRepository;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.implementation.SubmittedForm;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
public class SubmittedFormController {
    private final ProcessedFormRepository processedFormRepository;

    private final EventConverter eventConverter;

    private final EventSender eventSender;

    private final RulesRepository rulesRepository;

    private final GlobalVariablesRepository globalVariablesRepository;

    public SubmittedFormController(ProcessedFormRepository processedFormRepository,
                                   EventConverter eventConverter, EventSender eventSender, RulesRepository rulesRepository,
                                   GlobalVariablesRepository globalVariablesRepository) {
        this.processedFormRepository = processedFormRepository;
        this.eventConverter = eventConverter;
        this.eventSender = eventSender;
        this.rulesRepository = rulesRepository;
        this.globalVariablesRepository = globalVariablesRepository;
    }

    public List<DroolsForm> process(SubmittedForm submittedForm, String executedBy, String organization) {
        final List<DroolsForm> response = execute(submittedForm, executedBy);
        response.forEach(droolsSubmittedForm -> {
            BaseFormDroolsEngineLogger.info(this.getClass().getName(), "Drools for '{}' finished!", droolsSubmittedForm.getName());
            eventSender.sendResultEvents(droolsSubmittedForm, executedBy, organization);
        });
        return response;
    }


    public List<DroolsForm> execute(SubmittedForm inputForm, String executedBy) {
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        try {
            final List<ISubmittedForm> submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(inputForm);
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

            if (submittedForms == null || submittedForms.isEmpty()) {
                throw new NoResultGenerated("No result generated!");
            }

            final List<DroolsForm> droolsSubmittedForms = new ArrayList<>();
            submittedForms.forEach(submittedForm -> {
                final DroolsForm droolsForm = ((DroolsForm) submittedForm);
                processedFormRepository.save(eventConverter.getProcessedForm((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm(), executedBy));
                BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools result saved!");
                droolsForm.setSubmittedBy(inputForm.getSubmittedBy() != null ? inputForm.getSubmittedBy() : executedBy);
                droolsSubmittedForms.add(droolsForm);
            });
            return droolsSubmittedForms;
        } catch (RulesNotFoundException | NoResultGenerated e) {
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "No drools to execute!");
            return Collections.singletonList(new DroolsForm(inputForm));
        }
    }

}
