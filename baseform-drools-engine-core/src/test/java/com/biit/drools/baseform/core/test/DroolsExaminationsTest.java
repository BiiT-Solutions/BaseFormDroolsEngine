package com.biit.drools.baseform.core.test;


import com.biit.drools.baseform.core.engine.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.persistence.repositories.GlobalVariablesRepository;
import com.biit.drools.baseform.persistence.repositories.RulesRepository;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.utils.file.FileReader;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@SpringBootTest
@Test(groups = {"examinationsTests"})
public class DroolsExaminationsTest extends AbstractTestNGSpringContextTests {
    private final static String FMS_SUBMITTED_FORM = "FMS_Submitted.json";
    private final static String FMS_INCOMPLETE_SUBMITTED_FORM = "FMS_incompleted_submitted.json";
    private final static String ENERGY_BALANCE = "Energy_Balance.json";

    @Autowired
    private RulesRepository rulesRepository;

    @Autowired
    private GlobalVariablesRepository globalVariablesRepository;

    public String executeDroolsEngine(String baseFormJson) throws JsonProcessingException {
        BaseForm baseForm = FormResult.fromJson(baseFormJson);

        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        List<ISubmittedForm> submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);

        return ((DroolsSubmittedForm) ((DroolsForm) submittedForms.get(0)).getDroolsSubmittedForm()).generateXML();
    }

    @Test
    public void fmsHasCorrectiveExercisesTest() throws FileNotFoundException, JsonProcessingException {
        final String baseFormJson = FileReader.getResource(FMS_SUBMITTED_FORM, StandardCharsets.UTF_8);
        // Execution of the rules
        Assert.assertTrue(executeDroolsEngine(baseFormJson).contains("<Exercises>"));
    }

    @Test
    public void fmsIncompleteHasNotCorrectiveExercisesTest() throws FileNotFoundException, JsonProcessingException {
        String baseFormJson = FileReader.getResource(FMS_INCOMPLETE_SUBMITTED_FORM, StandardCharsets.UTF_8);
        // Execution of the rules
        Assert.assertFalse(executeDroolsEngine(baseFormJson).contains("<Exercises>"));
    }

    @Test(enabled = false)
    public void energyBalanceHasGeneralText() throws FileNotFoundException, JsonProcessingException {
        String baseFormJson = FileReader.getResource(ENERGY_BALANCE, StandardCharsets.UTF_8);
        // Execution of the rules
        Assert.assertTrue(executeDroolsEngine(baseFormJson).contains("<GeneralText>"));
    }

}
