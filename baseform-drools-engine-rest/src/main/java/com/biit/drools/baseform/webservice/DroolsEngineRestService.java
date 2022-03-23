package com.biit.drools.baseform.webservice;

import com.biit.drools.baseform.core.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.webservice.exceptions.BadRequestException;
import com.biit.drools.baseform.webservice.exceptions.NoResultGenerated;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.implementation.SubmittedForm;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.ws.rs.core.MediaType;

@RestController
@RequestMapping("/api/v2/drools")
@SecurityRequirement(name = "BiiT Basic Security")
public class DroolsEngineRestService {

    private final BaseFormDroolsRulesManager baseFormDroolsRulesManager;

    @Autowired
    public DroolsEngineRestService(BaseFormDroolsRulesManager baseFormDroolsRulesManager) {
        this.baseFormDroolsRulesManager = baseFormDroolsRulesManager;
    }


    @PostMapping(value = "/form/base", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    public String executeDroolsEngine(FormResult baseForm) {
        if (baseForm == null) {
            throw new BadRequestException("Invalid form.");
        }
        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForm == null) {
            throw new NoResultGenerated("No result genereated!");
        }

        return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                .generateXML();
    }

    @PostMapping(value = "/form/submitted", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    public String executeDroolsEngineFromDroolsSubmittedForm(SubmittedForm baseForm) {
        if (baseForm == null) {
            throw new BadRequestException("Invalid form.");
        }
        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager();
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        ISubmittedForm submittedForm = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        return ((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                .generateXML();
    }

}