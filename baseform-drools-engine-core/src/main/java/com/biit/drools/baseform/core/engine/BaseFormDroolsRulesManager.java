package com.biit.drools.baseform.core.engine;

import com.biit.drools.baseform.core.json.BaseFormMetadataFromJson;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.engine.DroolsRulesEngine;
import com.biit.drools.engine.exceptions.DroolsRuleExecutionException;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.global.variables.DroolsGlobalVariable;
import com.biit.drools.global.variables.interfaces.IGlobalVariable;
import com.biit.drools.global.variables.json.DroolsGlobalVariablesFromJson;
import com.biit.form.entity.BaseForm;
import com.biit.form.entity.BaseFormMetadata;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.utils.file.FileReader;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Component
public class BaseFormDroolsRulesManager {

    private static final String METADATA_FOLDER = "metadata";
    private static final String RULES_FOLDER = "rules";
    private static final String METADATA_STATIC_NAME = "_metadata_v";
    private static final String RULES_STATIC_NAME = "_v";
    private static final String GLOBAL_VARIABLES_STATIC_NAME = "_globalVariables_v";
    private static final String JSON_END_FILE = ".json";
    private static final String RULES_END_FILE = ".drl";
    private static final Charset UTF8_CHARSET = StandardCharsets.UTF_8;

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
    public ISubmittedForm executeDroolsEngine(BaseForm submittedBaseForm) {
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Loading drools information");
        final DroolsInformation droolsInformation = getDroolsInformation(submittedBaseForm);
        if (droolsInformation == null) {
            return null;
        }
        return executeDroolsEngine(submittedBaseForm, droolsInformation.getDroolsRules(),
                droolsInformation.getGlobalVariables());
    }

    /**
     * @param submittedBaseForm
     * @param droolsRules
     * @param globalVariables
     * @return
     */
    public ISubmittedForm executeDroolsEngine(BaseForm submittedBaseForm, String droolsRules, List<IGlobalVariable> globalVariables) {
        final ISubmittedForm submittedForm = createDroolsSubmittedForm(submittedBaseForm);
        if ((droolsRules != null) && (submittedForm != null)) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Drools information loaded");
            return executeDroolsEngine(submittedForm, droolsRules, globalVariables);
        } else if (submittedForm != null) {
            return new DroolsForm(submittedForm);
        } else {
            BaseFormDroolsEngineLogger.warning(BaseFormDroolsRulesManager.class.getName(),
                    "Drools information and submitted form not found. Drools engine execution aborted.");
            return null;
        }
    }

    public ISubmittedForm executeDroolsEngine(SubmittedForm sourceSubmittedForm) {
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Loading drools information");
        final DroolsInformation droolsInformation = getDroolsInformation(sourceSubmittedForm);
        final ISubmittedForm submittedForm = createDroolsSubmittedForm(sourceSubmittedForm);

        if (droolsInformation != null) {
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Drools information loaded");
            return executeDroolsEngine(submittedForm, droolsInformation.getDroolsRules(),
                    droolsInformation.getGlobalVariables());
        } else {
            return new DroolsForm(submittedForm);
        }
    }

    /**
     * Converts a base form in a submitted form
     *
     * @param submittedBaseForm
     * @return
     */
    private ISubmittedForm createDroolsSubmittedForm(BaseForm submittedBaseForm) {
        final DroolsSubmittedFormCreatorFromBaseForm formSubmittedCreator = new DroolsSubmittedFormCreatorFromBaseForm(submittedBaseForm);
        return formSubmittedCreator.getSubmittedForm();
    }

    private ISubmittedForm createDroolsSubmittedForm(SubmittedForm submittedForm) {
        final DroolsSubmittedFormCreatorFromSubmittedForm formSubmittedCreator = new DroolsSubmittedFormCreatorFromSubmittedForm(submittedForm);
        return formSubmittedCreator.getSubmittedForm();
    }

    /**
     * @param submittedForm
     * @param droolsRulesFile
     * @param globalVariables
     */
    private ISubmittedForm executeDroolsEngine(ISubmittedForm submittedForm, String droolsRulesFile,
                                               List<IGlobalVariable> globalVariables) {
        try {
            final DroolsRulesEngine droolsEngine = new DroolsRulesEngine();
            return droolsEngine.applyDrools(submittedForm, droolsRulesFile, globalVariables);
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
    private DroolsInformation getDroolsInformation(BaseForm submittedBaseForm) {
        return getDroolsInformation(submittedBaseForm.getLabel(), submittedBaseForm.getVersion());
    }

    /**
     * Retrieves the drools rules as a string and the drools global variables as a
     * list.<br>
     * If some of the files needed are not found, returns null.
     *
     * @param submittedBaseForm
     * @return
     */
    private DroolsInformation getDroolsInformation(SubmittedForm submittedBaseForm) {
        return getDroolsInformation(submittedBaseForm.getName(), submittedBaseForm.getVersion());
    }

    private DroolsInformation getDroolsInformation(String submittedFormLabel, Integer submittedFormVersion) {
        final DroolsInformation droolsInformation = new DroolsInformation();

        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                "Submitted form label: " + submittedFormLabel);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                "Submitted form version: " + submittedFormVersion);

        // Look for the correct json metadata file
        try {
            final String jsonFilePath = METADATA_FOLDER + File.separator + submittedFormLabel + METADATA_STATIC_NAME
                    + submittedFormVersion + JSON_END_FILE;
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                    "Json file path: " + jsonFilePath);
            final String metadataJson = FileReader.getResource(jsonFilePath, UTF8_CHARSET);
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Loading form metadata");

            final BaseFormMetadata submittedFormMetadata = BaseFormMetadataFromJson.fromJson(metadataJson);
            BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Form metadata loaded");

            // Parse the metadata to get the drools file information
            final String linkedLabel = submittedFormMetadata.getLinkedLabel();
            // If there is no linked label, the drools rules can not be loaded
            // We don't continue
            if (linkedLabel != null) {
                BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                        "Linked form label: " + linkedLabel);

                final List<Integer> sortedVersions = asSortedList(submittedFormMetadata.getLinkedVersions());
                final Integer lastLinkedVersion = sortedVersions.get(sortedVersions.size() - 1);
                BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                        "Last linked version: " + lastLinkedVersion);

                // Load drools rules
                final String droolsRulesFilePath = RULES_FOLDER + File.separator + linkedLabel + RULES_STATIC_NAME
                        + lastLinkedVersion + RULES_END_FILE;
                BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                        "Drools rules file path: " + droolsRulesFilePath);
                droolsInformation.setDroolsRules(FileReader.getResource(droolsRulesFilePath, StandardCharsets.UTF_8));

                try {
                    // Load global Variables.
                    final String globalVariablesFilePath = RULES_FOLDER + File.separator + linkedLabel
                            + GLOBAL_VARIABLES_STATIC_NAME + lastLinkedVersion + JSON_END_FILE;
                    BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                            "Global variables file path: " + globalVariablesFilePath);
                    final String globalVariablesFile = FileReader.getResource(globalVariablesFilePath,
                            StandardCharsets.UTF_8);
                    droolsInformation
                            .setGlobalVariables(DroolsGlobalVariablesFromJson.fromJson(globalVariablesFile));
                    BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                            "Global variables: " + droolsInformation.getGlobalVariables());
                } catch (NullPointerException | FileNotFoundException e) {
                    BaseFormDroolsEngineLogger.warning(BaseFormDroolsRulesManager.class.getName(), e.getMessage());
                    droolsInformation.setGlobalVariables(new ArrayList<>());
                }
            } else {
                BaseFormDroolsEngineLogger.warning(BaseFormDroolsRulesManager.class.getName(),
                        "No linked form defined for '"
                                + submittedFormMetadata.getFormLabel() + "'!");
                return null;
            }
        } catch (FileNotFoundException e) {
            BaseFormDroolsEngineLogger.warning(BaseFormDroolsRulesManager.class.getName(), e.getMessage());
            return null;
        }

        return droolsInformation;
    }

    private static <T extends Comparable<? super T>> List<T> asSortedList(Collection<T> c) {
        final List<T> list = new ArrayList<>(c);
        Collections.sort(list);
        return list;
    }

    /**
     * Stores the drools rules and global variables information
     */
    private class DroolsInformation {
        private String droolsRules;
        private List<IGlobalVariable> globalVariables;

        public String getDroolsRules() {
            return droolsRules;
        }

        public void setDroolsRules(String droolsRules) {
            this.droolsRules = droolsRules;
        }

        public List<IGlobalVariable> getGlobalVariables() {
            return globalVariables;
        }

        public void setGlobalVariables(List<DroolsGlobalVariable> globalVariables) {
            this.globalVariables = new ArrayList<>(globalVariables);
        }
    }
}
