package com.biit.drools.baseform.core.controllers;

import com.biit.drools.baseform.core.engine.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.core.exceptions.NoResultGenerated;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.implementation.SubmittedForm;
import org.springframework.stereotype.Controller;

@Controller
public class FormResultController {

    public void process(FormResult formResult) {
        final DroolsSubmittedForm response = execute(formResult);

    }

    public DroolsSubmittedForm execute(FormResult formResult) {
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        final ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(formResult);
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForm == null) {
            throw new NoResultGenerated("No result generated!");
        }

        return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm());
    }

    public DroolsSubmittedForm execute(SubmittedForm inputForm) {
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        final ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(inputForm);
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm());
    }

}
