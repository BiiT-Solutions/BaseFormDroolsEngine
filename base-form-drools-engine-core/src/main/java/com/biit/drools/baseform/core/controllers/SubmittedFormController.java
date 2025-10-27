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
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.implementation.SubmittedForm;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
public class SubmittedFormController {
    private final ProcessedFormRepository processedFormRepository;

    private final EventConverter eventConverter;

    private final RulesRepository rulesRepository;

    private final GlobalVariablesRepository globalVariablesRepository;

    public SubmittedFormController(ProcessedFormRepository processedFormRepository,
                                   EventConverter eventConverter, RulesRepository rulesRepository,
                                   GlobalVariablesRepository globalVariablesRepository) {
        this.processedFormRepository = processedFormRepository;
        this.eventConverter = eventConverter;
        this.rulesRepository = rulesRepository;
        this.globalVariablesRepository = globalVariablesRepository;
    }

    public List<DroolsForm> process(SubmittedForm submittedForm, String executedBy, String organization) {
        return execute(submittedForm, executedBy, organization);
    }


    public synchronized List<DroolsForm> execute(SubmittedForm inputForm, String executedBy, String organization) {
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        try {
            final List<ISubmittedForm> submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(inputForm);
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

            if (submittedForms == null || submittedForms.isEmpty()) {
                throw new NoResultGeneratedException("No result generated!");
            }

            final List<DroolsForm> droolsSubmittedForms = new ArrayList<>();
            submittedForms.forEach(submittedForm -> {
                final DroolsForm droolsForm = ((DroolsForm) submittedForm);
                ((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm()).setOrganization(organization);
                processedFormRepository.save(eventConverter.getProcessedForm((DroolsSubmittedForm) droolsForm.getDroolsSubmittedForm(), executedBy));
                BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools result saved!");
                droolsForm.setSubmittedBy(inputForm.getSubmittedBy() != null ? inputForm.getSubmittedBy() : executedBy);
                droolsForm.setSubmittedAt(inputForm.getSubmittedAt() != null ? inputForm.getSubmittedAt() : LocalDateTime.now());
                droolsSubmittedForms.add(droolsForm);
            });
            return droolsSubmittedForms;
        } catch (RulesNotFoundException | NoResultGeneratedException e) {
            BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "No drools to execute!");
            return Collections.singletonList(new DroolsForm(inputForm));
        }
    }

}
