package com.biit.drools.baseform.core.controllers;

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

import com.biit.drools.baseform.core.converters.EventConverter;
import com.biit.drools.baseform.core.engine.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.core.exceptions.NoResultGeneratedException;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
public class FormResultController {

    private final ProcessedFormRepository processedFormRepository;

    private final EventConverter eventConverter;

    private final RulesRepository rulesRepository;
    private final GlobalVariablesRepository globalVariablesRepository;

    public FormResultController(ProcessedFormRepository processedFormRepository,
                                EventConverter eventConverter, RulesRepository rulesRepository,
                                GlobalVariablesRepository globalVariablesRepository) {
        this.processedFormRepository = processedFormRepository;
        this.eventConverter = eventConverter;
        this.rulesRepository = rulesRepository;
        this.globalVariablesRepository = globalVariablesRepository;
    }

    public List<DroolsForm> process(FormResult formResult, String executedBy, String organization) {
        return execute(formResult, executedBy, organization);
    }

    public synchronized List<DroolsForm> execute(FormResult formResult, String executedBy, String organization) {
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        try {
            final List<DroolsForm> submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(formResult);
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

            if (submittedForms == null || submittedForms.isEmpty()) {
                throw new NoResultGeneratedException("No result generated!");
            }

            final List<DroolsForm> droolsSubmittedForms = new ArrayList<>();
            submittedForms.forEach(submittedForm -> {
                final DroolsSubmittedForm droolsSubmittedForm = (DroolsSubmittedForm) submittedForm.getDroolsSubmittedForm();
                droolsSubmittedForm.setSubmittedBy(formResult.getSubmittedBy() != null ? formResult.getSubmittedBy() : executedBy);
                droolsSubmittedForm.setSubmittedAt(formResult.getSubmittedAt() != null ? formResult.getSubmittedAt() : LocalDateTime.now());
                droolsSubmittedForm.setOrganization(organization);
                processedFormRepository.save(eventConverter.getProcessedForm(droolsSubmittedForm, executedBy));
                BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools result saved!");
                submittedForm.setSubmittedBy(formResult.getSubmittedBy() != null ? formResult.getSubmittedBy() : executedBy);
                submittedForm.setSubmittedAt(formResult.getSubmittedAt() != null ? formResult.getSubmittedAt() : LocalDateTime.now());
                droolsSubmittedForms.add(submittedForm);
            });
            return droolsSubmittedForms;
        } catch (RulesNotFoundException | NoResultGeneratedException e) {
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "No drools to execute!");
            return Collections.singletonList(DroolsFormProvider.createStructure(formResult));
        }
    }

}
