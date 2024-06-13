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
import com.biit.drools.form.provider.DroolsFormProvider;
import com.biit.form.result.FormResult;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
public class FormResultController {

    private final ProcessedFormRepository processedFormRepository;

    private final EventConverter eventConverter;

    private final EventSender eventSender;

    private final RulesRepository rulesRepository;
    private final GlobalVariablesRepository globalVariablesRepository;

    public FormResultController(ProcessedFormRepository processedFormRepository,
                                EventConverter eventConverter, EventSender eventSender, RulesRepository rulesRepository,
                                GlobalVariablesRepository globalVariablesRepository) {
        this.processedFormRepository = processedFormRepository;
        this.eventConverter = eventConverter;
        this.eventSender = eventSender;
        this.rulesRepository = rulesRepository;
        this.globalVariablesRepository = globalVariablesRepository;
    }

    public List<DroolsForm> process(FormResult formResult, String executedBy, String organization) {
        final List<DroolsForm> response = execute(formResult, executedBy, organization);
        response.forEach(droolsForm -> {
            BaseFormDroolsEngineLogger.info(this.getClass().getName(), "Drools for '{}' finished!", droolsForm.getName());
            eventSender.sendResultEvents(droolsForm, executedBy, organization);
        });
        return response;
    }

    public List<DroolsForm> execute(FormResult formResult, String executedBy, String organization) {
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        try {
            final List<DroolsForm> submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(formResult);
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

            if (submittedForms == null || submittedForms.isEmpty()) {
                throw new NoResultGenerated("No result generated!");
            }

            final List<DroolsForm> droolsSubmittedForms = new ArrayList<>();
            submittedForms.forEach(submittedForm -> {
                final DroolsSubmittedForm droolsSubmittedForm = (DroolsSubmittedForm) submittedForm.getDroolsSubmittedForm();
                droolsSubmittedForm.setSubmittedBy(formResult.getSubmittedBy() != null ? formResult.getSubmittedBy() : executedBy);
                droolsSubmittedForm.setOrganization(organization);
                processedFormRepository.save(eventConverter.getProcessedForm(droolsSubmittedForm, executedBy));
                BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools result saved!");
                submittedForm.setSubmittedBy(formResult.getSubmittedBy() != null ? formResult.getSubmittedBy() : executedBy);
                droolsSubmittedForms.add(submittedForm);
            });
            return droolsSubmittedForms;
        } catch (RulesNotFoundException | NoResultGenerated e) {
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "No drools to execute!");
            return Collections.singletonList(new DroolsForm(DroolsFormProvider.createStructure(formResult)));
        }
    }

}
