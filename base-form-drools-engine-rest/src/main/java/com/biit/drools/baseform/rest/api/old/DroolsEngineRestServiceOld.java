package com.biit.drools.baseform.rest.api.old;

/*-
 * #%L
 * Base Form Drools Engine (Rest)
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

import com.biit.drools.baseform.core.engine.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.core.exceptions.NoResultGeneratedException;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.persistence.repositories.GlobalVariablesRepository;
import com.biit.drools.baseform.persistence.repositories.RulesRepository;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


@RestController
@RequestMapping("/rest")
@SecurityRequirement(name = "basicUserAndPassword")
public class DroolsEngineRestServiceOld {

    private final RulesRepository rulesRepository;
    private final GlobalVariablesRepository globalVariablesRepository;

    public DroolsEngineRestServiceOld(RulesRepository rulesRepository, GlobalVariablesRepository globalVariablesRepository) {
        this.rulesRepository = rulesRepository;
        this.globalVariablesRepository = globalVariablesRepository;
    }

    @Operation(summary = "Basic method to check if the server is online.")
    @RequestMapping(value = "/healthCheck", method = RequestMethod.GET)
    @ResponseStatus(HttpStatus.OK)
    @Deprecated
    public Response checkHealth() {
        return Response.ok().build();
    }

    @PostMapping(value = "/droolsEngineService", produces = MediaType.APPLICATION_XML, consumes = MediaType.TEXT_PLAIN)
    @Deprecated
    public String executeDroolsEngine(@RequestBody final String baseFormJson) {
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(),
                "Getting request from webservice 'droolsEngineService' with parameters '" + baseFormJson + "'.");
        final List<DroolsForm> submittedForms;
        final BaseForm baseForm;
        try {
            baseForm = FormResult.fromJson(baseFormJson);
        } catch (JsonProcessingException ex) {
            BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), ex);
            throw new BadRequestException();
        }

        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        if (baseForm != null) {
            submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
        } else {
            throw new NoResultGeneratedException("No result generated!");
        }
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForms != null && !submittedForms.isEmpty()) {
            final List<String> results = new ArrayList<>();
            submittedForms.forEach(submittedForm ->
                    results.add(((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                            .generateXML())
            );
            if (results.isEmpty()) {
                throw new NoResultGeneratedException("No result generated!");
            }
            return results.get(0);
        } else {
            BaseFormDroolsEngineLogger.severe(this.getClass().getName(), "No result generated!");
            throw new NoResultGeneratedException("No result generated!");
        }
    }

    @PostMapping(value = "/droolsEngineService/all", produces = MediaType.APPLICATION_JSON, consumes = MediaType.TEXT_PLAIN)
    @Deprecated
    public List<String> executeAllDroolsEngine(@RequestBody final String baseFormJson) {
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(),
                "Getting request from webservice 'droolsEngineService' with parameters '" + baseFormJson + "'.");
        final List<DroolsForm> submittedForms;
        final BaseForm baseForm;
        try {
            baseForm = FormResult.fromJson(baseFormJson);
        } catch (JsonProcessingException ex) {
            BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), ex);
            throw new BadRequestException();
        }

        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        if (baseForm != null) {
            submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
        } else {
            throw new NoResultGeneratedException("No result generated!");
        }
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForms != null && !submittedForms.isEmpty()) {
            final List<String> results = new ArrayList<>();
            submittedForms.forEach(submittedForm ->
                    results.add(((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                            .generateXML())
            );
            return results;
        } else {
            BaseFormDroolsEngineLogger.severe(this.getClass().getName(), "No result generated!");
            throw new NoResultGeneratedException("No result generated!");
        }
    }

    @PostMapping(value = "/droolsEngineServiceFromDroolsSubmittedForm", produces = MediaType.APPLICATION_XML, consumes = MediaType.APPLICATION_JSON)
    @Deprecated
    public String executeDroolsEngineFromDroolsSubmittedForm(@RequestBody final String baseFormJson) {
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(),
                "Getting request from webservice 'droolsEngineService' with parameters '" + baseFormJson + "'.");
        final List<ISubmittedForm> submittedForms;
        final SubmittedForm baseForm;
        try {
            baseForm = DroolsSubmittedForm.getFromJson(baseFormJson);
        } catch (JsonProcessingException ex) {
            BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), ex);
            throw new BadRequestException();
        }

        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        if (baseForm != null) {
            submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
        } else {
            throw new NoResultGeneratedException("No result generated!");
        }
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForms != null && !submittedForms.isEmpty()) {
            final List<String> results = new ArrayList<>();
            submittedForms.forEach(submittedForm ->
                    results.add(((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                            .generateXML())
            );
            if (results.isEmpty()) {
                throw new NoResultGeneratedException("No result generated!");
            }
            return results.get(0);
        } else {
            BaseFormDroolsEngineLogger.severe(this.getClass().getName(), "No result genereated!");
            throw new NoResultGeneratedException("No result generated!");
        }
    }

    @PostMapping(value = "/droolsEngineServiceFromDroolsSubmittedForm/all", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
    @Deprecated
    public List<String> executeAllDroolsEngineFromDroolsSubmittedForm(@RequestBody final String baseFormJson) {
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(),
                "Getting request from webservice 'droolsEngineService' with parameters '" + baseFormJson + "'.");
        final List<ISubmittedForm> submittedForms;
        final SubmittedForm baseForm;
        try {
            baseForm = DroolsSubmittedForm.getFromJson(baseFormJson);
        } catch (JsonProcessingException ex) {
            BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), ex);
            throw new BadRequestException();
        }

        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
        final BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        if (baseForm != null) {
            submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
        } else {
            throw new NoResultGeneratedException("No result generated!");
        }
        BaseFormDroolsEngineLogger.debug(this.getClass().getName(), "Drools engine rules execution finished");

        if (submittedForms != null && !submittedForms.isEmpty()) {
            final List<String> results = new ArrayList<>();
            submittedForms.forEach(submittedForm ->
                    results.add(((DroolsSubmittedForm) ((DroolsForm) submittedForm).getDroolsSubmittedForm())
                            .generateXML())
            );
            return results;
        } else {
            BaseFormDroolsEngineLogger.severe(this.getClass().getName(), "No result genereated!");
            throw new NoResultGeneratedException("No result generated!");
        }
    }

}
