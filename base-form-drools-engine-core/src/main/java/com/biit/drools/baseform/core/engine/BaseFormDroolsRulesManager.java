package com.biit.drools.baseform.core.engine;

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

import com.biit.drools.baseform.core.exceptions.GlobalVariablesNotFoundException;
import com.biit.drools.baseform.core.exceptions.MetadataNotFoundException;
import com.biit.drools.baseform.core.exceptions.RulesNotFoundException;
import com.biit.drools.baseform.core.json.BaseFormMetadataFromJson;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.persistence.entities.GlobalVariables;
import com.biit.drools.baseform.persistence.entities.Rules;
import com.biit.drools.baseform.persistence.repositories.GlobalVariablesRepository;
import com.biit.drools.baseform.persistence.repositories.RulesRepository;
import com.biit.drools.engine.DroolsRulesEngine;
import com.biit.drools.engine.exceptions.DroolsRuleExecutionException;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.drools.form.provider.DroolsFormProvider;
import com.biit.drools.global.variables.DroolsGlobalVariable;
import com.biit.drools.global.variables.interfaces.IGlobalVariable;
import com.biit.drools.global.variables.serialization.DroolsGlobalVariablesFromJson;
import com.biit.form.entity.BaseForm;
import com.biit.form.entity.BaseFormMetadata;
import com.biit.form.jackson.serialization.ObjectMapperFactory;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.server.exceptions.BadRequestException;
import com.biit.utils.file.FileReader;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class BaseFormDroolsRulesManager {

    private static final String METADATA_FOLDER = "metadata";
    private static final String RULES_FOLDER = "rules";
    private static final String GLOBAL_VARIABLES_FOLDER = "global_variables";
    private static final String METADATA_STATIC_NAME = "_metadata_v";
    private static final String RULES_STATIC_NAME = "_v";
    private static final String GLOBAL_VARIABLES_STATIC_NAME = "_globalVariables_v";
    private static final String JSON_END_FILE = ".json";
    private static final String RULES_END_FILE = ".drl";

    private static final String SYSTEM_VARIABLE_CONFIG = "DROOLS_RULES_FOLDER";

    private final RulesRepository rulesRepository;
    private final GlobalVariablesRepository globalVariablesRepository;

    public BaseFormDroolsRulesManager(RulesRepository rulesRepository, GlobalVariablesRepository globalVariablesRepository) {
        this.rulesRepository = rulesRepository;
        this.globalVariablesRepository = globalVariablesRepository;
    }

    /**
     * Using the submitted base form information looks for the json metadata, the
     * drools rules and the drools global variables.<br>
     * <p>
     * If everything is correct launches the drools engine and executes the
     * rules.<br>
     * <p>
     * If there is some problem finding the files or with the drools engine, returns
     * null.
     *
     * @param submittedBaseForm
     * @return
     */
    public List<DroolsForm> executeDroolsEngine(BaseForm submittedBaseForm) {
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Loading drools information");
        final List<DroolsInformation> droolsInformation = getDroolsInformation(submittedBaseForm);
        if (droolsInformation == null || droolsInformation.isEmpty()) {
            throw new RulesNotFoundException(this.getClass(), "No rules found for '" + submittedBaseForm.getLabel() + "' with version '"
                    + submittedBaseForm.getVersion() + "' in organization '" + submittedBaseForm.getOrganization() + "'.");
        }
        final List<DroolsForm> results = new ArrayList<>();
        droolsInformation.forEach(information ->
                results.add(fixFormNames(executeDroolsEngine(submittedBaseForm, information), information)));
        return results;
    }

    private DroolsForm fixFormNames(DroolsForm droolsResult, DroolsInformation droolsInformation) {
        //As a webform can be linked to multiple ABCD forms, we set the ABCD form label on the Submitted Form
        //to distinguish them on the Infographic Engine.
        if (droolsResult != null) {
            final String oldName = droolsResult.getDroolsSubmittedForm().getName();
            ((DroolsSubmittedForm) droolsResult.getDroolsSubmittedForm()).setName(droolsInformation.getLinkedLabel());
            ((DroolsSubmittedForm) droolsResult.getDroolsSubmittedForm()).setVersion(droolsInformation.getLinkedVersion());
            //Correct Form Variables name
            final Map<String, Map<String, Object>> correctedVariables = new HashMap<>();
            if (((DroolsSubmittedForm) droolsResult.getDroolsSubmittedForm()).getFormVariables() != null) {
                for (Map.Entry<String, Map<String, Object>> variablesEntry : ((DroolsSubmittedForm) droolsResult.getDroolsSubmittedForm())
                        .getFormVariables().entrySet()) {
                    correctedVariables.put(variablesEntry.getKey().
                                    replace("@label='" + oldName + "'", "@label='" + droolsInformation.getLinkedLabel() + "'"),
                            variablesEntry.getValue());
                }
            }
            ((DroolsSubmittedForm) droolsResult.getDroolsSubmittedForm()).setFormVariables(correctedVariables);
        }
        return droolsResult;
    }


    private DroolsForm executeDroolsEngine(BaseForm submittedBaseForm, DroolsInformation droolsInformation) {
        final ISubmittedForm submittedForm = createDroolsSubmittedForm(submittedBaseForm);
        if ((droolsInformation != null && droolsInformation.getDroolsRules() != null) && (submittedForm != null)) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Drools information loaded");
            return executeDroolsEngine(submittedForm, droolsInformation);
        } else if (submittedForm != null) {
            return new DroolsForm(submittedForm);
        } else {
            BaseFormDroolsEngineLogger.warning(BaseFormDroolsRulesManager.class.getName(),
                    "Drools information and submitted form not found. Drools engine execution aborted.");
            throw new RulesNotFoundException(this.getClass(), "No rules found for '" + submittedBaseForm.getLabel() + "' with version '"
                    + submittedBaseForm.getVersion() + "' in organization '" + submittedBaseForm.getOrganization() + "'.");
        }
    }

    public List<ISubmittedForm> executeDroolsEngine(SubmittedForm sourceSubmittedForm) {
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Loading drools information");
        final List<DroolsInformation> droolsInformation = getDroolsInformation(sourceSubmittedForm);
        final ISubmittedForm submittedForm = createDroolsSubmittedForm(sourceSubmittedForm);

        if (droolsInformation != null && !droolsInformation.isEmpty()) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Drools information loaded for '{}'!", sourceSubmittedForm);
            final List<ISubmittedForm> results = new ArrayList<>();
            droolsInformation.forEach(information -> results.add(executeDroolsEngine(submittedForm, information)));
            return results;
        } else {
            BaseFormDroolsEngineLogger.warning(BaseFormDroolsRulesManager.class.getName(), "No rules loaded for '{}'!", sourceSubmittedForm);
            return Collections.singletonList(new DroolsForm(submittedForm));
        }
    }

    /**
     * Converts a base form in a submitted form
     *
     * @param submittedBaseForm
     * @return
     */
    private ISubmittedForm createDroolsSubmittedForm(BaseForm submittedBaseForm) {
        return DroolsFormProvider.createStructure(submittedBaseForm).getDroolsSubmittedForm();
    }

    private ISubmittedForm createDroolsSubmittedForm(SubmittedForm submittedForm) {
        return DroolsFormProvider.createStructure(submittedForm).getDroolsSubmittedForm();
    }


    private DroolsForm executeDroolsEngine(ISubmittedForm submittedForm, DroolsInformation droolsInformation) {
        try {
            final DroolsRulesEngine droolsEngine = new DroolsRulesEngine();
            final DroolsForm droolsForm = droolsEngine.applyDrools(submittedForm, droolsInformation.getDroolsRules(), droolsInformation.getGlobalVariables());
            droolsForm.setLinkedLabel(droolsInformation.getLinkedLabel());
            droolsForm.setLinkedVersion(droolsInformation.getLinkedVersion());
            droolsForm.setSubmittedBy(submittedForm.getSubmittedBy());
            droolsForm.setSubmittedAt(submittedForm.getSubmittedAt() != null ? submittedForm.getSubmittedAt() : LocalDateTime.now());
            return droolsForm;
        } catch (DroolsRuleExecutionException e) {
            BaseFormDroolsEngineLogger.errorMessage(BaseFormDroolsRulesManager.class.getName(), e);
        }
        return null;
    }

    /**
     * Retrieves the drools rules as a string and the drools global variables as a
     * list.<br>
     * If some of the files needed are not found, returns null.
     *
     * @param submittedBaseForm
     * @return
     */
    private List<DroolsInformation> getDroolsInformation(BaseForm submittedBaseForm) {
        return getDroolsInformation(submittedBaseForm.getLabel(), submittedBaseForm.getVersion(), submittedBaseForm.getOrganization(),
                readGlobalVariables(submittedBaseForm.getLabel(), submittedBaseForm.getVersion()));
    }

    /**
     * Retrieves the drools rules as a string and the drools global variables as a
     * list.<br>
     * If some of the files needed are not found, returns null.
     *
     * @param submittedForm
     * @return
     */
    private List<DroolsInformation> getDroolsInformation(SubmittedForm submittedForm) {
        return getDroolsInformation(submittedForm.getName(), submittedForm.getVersion(), submittedForm.getOrganization(),
                readGlobalVariables(submittedForm.getName(), submittedForm.getVersion()));
    }

    private Collection<DroolsGlobalVariable> readGlobalVariables(String linkedLabel, Integer version) {
        final Set<DroolsGlobalVariable> globalVariables = new HashSet<>();
        try {
            globalVariables.addAll(getDroolsGlobalVariablesFromResources(linkedLabel, version));
        } catch (Exception e) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                    "Global Variables not found on resources folder for form '{}' with version '{}'.", linkedLabel, version);
        }
        try {
            globalVariables.addAll(getDroolsGlobalVariablesFromEnvironmentalVariable(linkedLabel, version));
        } catch (Exception e) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                    "Global Variables not found on global variable folder for form '{}' with version '{}'.", linkedLabel, version);
        }
        try {
            globalVariables.addAll(getDroolsGlobalVariablesFromDatabase(linkedLabel, version));
        } catch (Exception e) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                    "Global Variables not found on database for form '{}' with version '{}'.", linkedLabel, version);
        }
        return globalVariables;
    }


    private List<DroolsInformation> getDroolsInformation(String submittedFormLabel, Integer submittedFormVersion, String organization,
                                                         Collection<DroolsGlobalVariable> globalVariables) {
        try {
            return getDroolsInformationFromDatabase(submittedFormLabel, submittedFormVersion, organization, globalVariables);
        } catch (RulesNotFoundException e) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                    "Rules not found on database for form '{}' with version '{}'.", submittedFormLabel, submittedFormVersion);
        }
        try {
            return getDroolsInformationFromEnvironmentVariable(submittedFormLabel, submittedFormVersion, globalVariables);
        } catch (RulesNotFoundException | MetadataNotFoundException | GlobalVariablesNotFoundException e) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                    "Rules not found on global variable folder set by environmental variable for form '{}' with version '{}'.",
                    submittedFormLabel, submittedFormVersion);
        }
        try {
            return getDroolsInformationFromResources(submittedFormLabel, submittedFormVersion, globalVariables);
        } catch (RulesNotFoundException e) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                    "Rules not found on resources folder for form '{}' with version '{}'.", submittedFormLabel, submittedFormVersion);
        }
        return new ArrayList<>();
    }

    private List<DroolsInformation> getDroolsInformationFromDatabase(String submittedFormLabel, final Integer submittedFormVersion, String organization,
                                                                     Collection<DroolsGlobalVariable> globalVariables) throws RulesNotFoundException {
        final int version = submittedFormVersion != null ? submittedFormVersion : 1;
        final Rules rules = rulesRepository.findByFormNameAndFormVersionAndOrganization(submittedFormLabel, version, organization).orElseThrow(() ->
                new RulesNotFoundException(this.getClass(),
                        "No rules exists for form '" + submittedFormLabel + "' with version '" + submittedFormVersion + "' on database."));

        final DroolsInformation droolsInformation = new DroolsInformation(rules.getDroolsRules(), globalVariables);
        droolsInformation.setLinkedLabel(rules.getFormLinkedName());
        droolsInformation.setLinkedVersion(getLastVersion(rules.getFormLinkedVersions()));
        return Collections.singletonList(droolsInformation);
    }

    private List<DroolsInformation> getDroolsInformationFromEnvironmentVariable(
            String submittedFormLabel, Integer submittedFormVersion,
            Collection<DroolsGlobalVariable> globalVariables) throws RulesNotFoundException {
        try {
            final List<BaseFormMetadata> baseFormMetadata = getMetadataFromEnvironmentalVariable(submittedFormLabel, submittedFormVersion);
            final List<DroolsInformation> droolsInformationList = new ArrayList<>();
            baseFormMetadata.forEach(metadata -> {
                try {
                    final Integer lastVersion = getLastVersion(metadata);
                    final String rules = getDroolsRulesFromEnvironmentalVariable(metadata.getLinkedLabel(), lastVersion);
                    final DroolsInformation droolsInformation = new DroolsInformation(rules, globalVariables);
                    droolsInformation.setLinkedLabel(metadata.getLinkedLabel());
                    droolsInformation.setLinkedVersion(lastVersion);
                    droolsInformationList.add(droolsInformation);
                } catch (IOException e) {
                    BaseFormDroolsEngineLogger.warning(BaseFormDroolsRulesManager.class.getName(), e.getMessage());
                }
            });
            if (droolsInformationList.isEmpty()) {
                throw new RulesNotFoundException(this.getClass(), "Cannot retrieve form rules from environmental variable.");
            }
            return droolsInformationList;
        } catch (IOException e) {
            BaseFormDroolsEngineLogger.warning(BaseFormDroolsRulesManager.class.getName(), e.getMessage());
            throw new RulesNotFoundException(this.getClass(), "Cannot retrieve form rules from environmental variable.");
        }
    }

    private List<DroolsInformation> getDroolsInformationFromResources(String submittedFormLabel, Integer submittedFormVersion,
                                                                      Collection<DroolsGlobalVariable> globalVariables) throws RulesNotFoundException {
        try {
            final List<BaseFormMetadata> baseFormMetadata = getMetadataFromResources(submittedFormLabel, submittedFormVersion);
            final List<DroolsInformation> droolsInformationList = new ArrayList<>();
            baseFormMetadata.forEach(metadata -> {
                try {
                    final Integer lastVersion = getLastVersion(metadata);
                    final String rules = getDroolsRulesFromResources(metadata.getLinkedLabel(), lastVersion);
                    final DroolsInformation droolsInformation = new DroolsInformation(rules, globalVariables);
                    droolsInformation.setLinkedLabel(metadata.getLinkedLabel());
                    droolsInformation.setLinkedVersion(lastVersion);
                    droolsInformationList.add(droolsInformation);
                } catch (IOException e) {
                    BaseFormDroolsEngineLogger.warning(BaseFormDroolsRulesManager.class.getName(), e.getMessage());
                }
            });
            if (droolsInformationList.isEmpty()) {
                throw new RulesNotFoundException(this.getClass(), "Cannot retrieve form rules from environmental variable.");
            }
            return droolsInformationList;
        } catch (FileNotFoundException e) {
            BaseFormDroolsEngineLogger.warning(BaseFormDroolsRulesManager.class.getName(), e.getMessage());
            throw new RulesNotFoundException(this.getClass(), "Cannot retrieve form rules from resources.");
        }
    }

    private Integer getLastVersion(BaseFormMetadata baseFormMetadata) {
        if (baseFormMetadata.getLinkedVersions().isEmpty()) {
            return 1;
        }
        return getLastVersion(baseFormMetadata.getLinkedVersions());
    }

    private Integer getLastVersion(Collection<Integer> version) {
        final List<Integer> sortedVersions = asSortedList(version);
        final Integer lastLinkedVersion = sortedVersions.get(sortedVersions.size() - 1);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                "Last linked version: " + lastLinkedVersion);
        return lastLinkedVersion;
    }

    private List<BaseFormMetadata> getMetadataFromEnvironmentalVariable(String submittedFormLabel, Integer submittedFormVersion) throws IOException {
        if (readEnvironmentVariable() == null) {
            BaseFormDroolsEngineLogger.info(BaseFormDroolsRulesManager.class.getName(),
                    "No env variable '{}' defined.", SYSTEM_VARIABLE_CONFIG);
            throw new MetadataNotFoundException(this.getClass(), "No env variable '" + SYSTEM_VARIABLE_CONFIG + "' defined.");
        }
        final String jsonFilePath = readEnvironmentVariable() + File.separator + METADATA_FOLDER + File.separator + submittedFormLabel + METADATA_STATIC_NAME
                + submittedFormVersion + JSON_END_FILE;
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                "Json file path: " + jsonFilePath);
        try {
            final String metadataJson = Files.readString(Paths.get(jsonFilePath), StandardCharsets.UTF_8);
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Loading form metadata");
            return readMetadata(metadataJson);
        } catch (NullPointerException | IOException e) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "No metadata found at '{}'.", jsonFilePath);
            throw e;
        }
    }


    private List<BaseFormMetadata> getMetadataFromResources(String submittedFormLabel, Integer submittedFormVersion) throws FileNotFoundException {
        final String jsonFilePath = METADATA_FOLDER + File.separator + submittedFormLabel + METADATA_STATIC_NAME
                + submittedFormVersion + JSON_END_FILE;
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                "Json file path: " + jsonFilePath);
        try {
            final String metadataJson = FileReader.getResource(jsonFilePath, StandardCharsets.UTF_8);
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Loading form metadata");
            return readMetadata(metadataJson);
        } catch (NullPointerException | IOException e) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "No metadata found at '{}'.", jsonFilePath);
            throw e;
        }
    }


    private String getDroolsRulesFromEnvironmentalVariable(String linkedLabel, Integer version) throws IOException {
        if (readEnvironmentVariable() == null) {
            BaseFormDroolsEngineLogger.info(BaseFormDroolsRulesManager.class.getName(),
                    "No env variable '{}' defined.", SYSTEM_VARIABLE_CONFIG);
            throw new RulesNotFoundException(this.getClass(), "No env variable '{}' defined.");
        }
        // Load drools rules
        final String droolsRulesFilePath = readEnvironmentVariable() + File.separator + RULES_FOLDER + File.separator
                + linkedLabel + RULES_STATIC_NAME + version + RULES_END_FILE;
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                "Drools rules file path: " + droolsRulesFilePath);
        return Files.readString(Paths.get(droolsRulesFilePath), StandardCharsets.UTF_8);
    }

    private String getDroolsRulesFromResources(String linkedLabel, Integer version) throws FileNotFoundException {
        // Load drools rules
        final String droolsRulesFilePath = RULES_FOLDER + File.separator + linkedLabel + RULES_STATIC_NAME
                + version + RULES_END_FILE;
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Drools rules file path: " + droolsRulesFilePath);
        return FileReader.getResource(droolsRulesFilePath, StandardCharsets.UTF_8);
    }

    private List<DroolsGlobalVariable> getDroolsGlobalVariablesFromDatabase(String linkedLabel, Integer linkedVersion) throws RulesNotFoundException {
        // Load global Variables.
        final int version = linkedVersion != null ? linkedVersion : 1;
        final GlobalVariables globalVariables = globalVariablesRepository.findByFormNameAndFormVersion(linkedLabel, version)
                .orElseThrow(() ->
                        new GlobalVariablesNotFoundException(this.getClass(),
                                "No global variables exists for form '" + linkedLabel + "' with version '" + linkedVersion + "'."));
        try {
            return DroolsGlobalVariablesFromJson.fromJson(globalVariables.getGlobalVariables());
        } catch (NullPointerException e) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "No global variables found on database.");
            throw new GlobalVariablesNotFoundException(this.getClass(),
                    "Error retrieving variables for form '" + linkedLabel + "' with version '" + linkedVersion + "'.");
        }
    }

    private List<DroolsGlobalVariable> getDroolsGlobalVariablesFromEnvironmentalVariable(String linkedLabel, Integer version) throws IOException {
        // Load global Variables.
        if (readEnvironmentVariable() == null) {
            BaseFormDroolsEngineLogger.info(BaseFormDroolsRulesManager.class.getName(),
                    "No env variable '{}' defined.", SYSTEM_VARIABLE_CONFIG);
            throw new GlobalVariablesNotFoundException(this.getClass(), "No env variable '{}' defined.");
        }
        final String globalVariablesFilePath = readEnvironmentVariable() + File.separator + GLOBAL_VARIABLES_FOLDER + File.separator
                + linkedLabel + GLOBAL_VARIABLES_STATIC_NAME + version + JSON_END_FILE;
        try {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                    "Global variables file path: " + globalVariablesFilePath);
            return readGlobalVariables(Files.readString(Paths.get(globalVariablesFilePath), StandardCharsets.UTF_8));
        } catch (NullPointerException | IOException e) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "No global variables found at '{}'.", globalVariablesFilePath);
            throw e;
        }
    }

    private List<DroolsGlobalVariable> getDroolsGlobalVariablesFromResources(String linkedLabel, Integer version) throws FileNotFoundException {
        final String globalVariablesFilePath = GLOBAL_VARIABLES_FOLDER + File.separator + linkedLabel + GLOBAL_VARIABLES_STATIC_NAME + version + JSON_END_FILE;
        try {
            // Load global Variables.
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                    "Global variables file path: " + globalVariablesFilePath);
            return readGlobalVariables(FileReader.getResource(globalVariablesFilePath, StandardCharsets.UTF_8));
        } catch (NullPointerException | FileNotFoundException e) {
            BaseFormDroolsEngineLogger.warning(BaseFormDroolsRulesManager.class.getName(), "No global variables found at '{}'.", globalVariablesFilePath);
            throw e;
        }
    }

    private List<BaseFormMetadata> readMetadata(String metadataJson) {
        try {
            final BaseFormMetadata submittedFormMetadata = BaseFormMetadataFromJson.fromJson(metadataJson);
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Form metadata loaded");
            return Collections.singletonList(submittedFormMetadata);
        } catch (JsonProcessingException | NullPointerException ex) {
            //Maybe is an array of metadata.
            BaseFormDroolsEngineLogger.debug(this.getClass(), "Metadata cannot be read. Maybe is an array of metadata.");
            try {
                return Arrays.asList(ObjectMapperFactory.getObjectMapper().readValue(metadataJson, BaseFormMetadata[].class));
            } catch (JsonProcessingException ex2) {
                BaseFormDroolsEngineLogger.debug(this.getClass(), "Metadata not valid:\n'{}'.", metadataJson);
                throw new BadRequestException(this.getClass(), "Input cannot be converted to form result");
            }
        }
    }

    private List<DroolsGlobalVariable> readGlobalVariables(String content) {
        final List<DroolsGlobalVariable> globalVariables = DroolsGlobalVariablesFromJson.fromJson(content);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Global variables: " + globalVariables);
        return globalVariables;
    }

    private static <T extends Comparable<? super T>> List<T> asSortedList(Collection<T> c) {
        final List<T> list = new ArrayList<>(c);
        Collections.sort(list);
        return list;
    }

    /**
     * Stores the drools rules and global variables information
     */
    private static class DroolsInformation {
        private String droolsRules;
        private List<IGlobalVariable> globalVariables;
        private String linkedLabel;
        private Integer linkedVersion;

        DroolsInformation() {

        }

        DroolsInformation(String droolsRules, Collection<DroolsGlobalVariable> globalVariables) {
            setDroolsRules(droolsRules);
            setGlobalVariables(globalVariables);
        }

        public String getLinkedLabel() {
            return linkedLabel;
        }

        public void setLinkedLabel(String linkedLabel) {
            this.linkedLabel = linkedLabel;
        }

        public Integer getLinkedVersion() {
            return linkedVersion;
        }

        public void setLinkedVersion(Integer linkedVersion) {
            this.linkedVersion = linkedVersion;
        }

        public String getDroolsRules() {
            return droolsRules;
        }

        public void setDroolsRules(String droolsRules) {
            this.droolsRules = droolsRules;
        }

        public List<IGlobalVariable> getGlobalVariables() {
            return globalVariables;
        }

        public void setGlobalVariables(Collection<DroolsGlobalVariable> globalVariables) {
            this.globalVariables = new ArrayList<>(globalVariables);
        }
    }

    public static String readEnvironmentVariable() {
        final Map<String, String> env = System.getenv();
        return env.get(SYSTEM_VARIABLE_CONFIG);
    }
}
