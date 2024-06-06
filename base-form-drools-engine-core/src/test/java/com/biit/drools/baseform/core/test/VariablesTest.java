package com.biit.drools.baseform.core.test;


import com.biit.drools.baseform.core.engine.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.persistence.repositories.GlobalVariablesRepository;
import com.biit.drools.baseform.persistence.repositories.RulesRepository;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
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
@Test(groups = {"variablesTest"})
public class VariablesTest extends AbstractTestNGSpringContextTests {
    private final static String SUBMITTED_FORM = "forms/VariablesTest.json";
    private final static String BETWEEN_SUBMITTED_FORM = "forms/BetweenTest.json";
    private final static String EXPRESSIONS_SUBMITTED_FORM = "forms/ExpressionsTest.json";

    private static final String DEFAULT_VAR3_VALUE = "12345";

    @Autowired
    private RulesRepository rulesRepository;

    @Autowired
    private GlobalVariablesRepository globalVariablesRepository;

    public List<DroolsForm> executeDroolsEngine(String baseFormJson) throws JsonProcessingException {
        BaseForm baseForm = FormResult.fromJson(baseFormJson);

        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        return baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
    }

    @Test
    public void formTest() throws FileNotFoundException, JsonProcessingException {
        final String baseFormJson = FileReader.getResource(SUBMITTED_FORM, StandardCharsets.UTF_8);
        // Execution of the rules
        final List<DroolsForm> submittedForms = executeDroolsEngine(baseFormJson);
        //Order comes from metadata.
        final String textXml = ((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).generateXML();
        Assert.assertFalse(textXml.contains(DEFAULT_VAR3_VALUE));
        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next().get("Var1"), '1');
        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next().get("Var2"), 2.0);
        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next().get("Var3"), 3.0);
    }

    @Test
    public void betweenTest() throws FileNotFoundException, JsonProcessingException {
        final String baseFormJson = FileReader.getResource(BETWEEN_SUBMITTED_FORM, StandardCharsets.UTF_8);
        // Execution of the rules
        final List<DroolsForm> submittedForms = executeDroolsEngine(baseFormJson);
        //Order comes from metadata.
        final String textXml = ((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).generateXML();
        Assert.assertFalse(textXml.contains(DEFAULT_VAR3_VALUE));
        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next().get("stringCustomVariable"), "This is a string");
    }

    @Test
    public void expressionsTest() throws FileNotFoundException, JsonProcessingException {
        final String baseFormJson = FileReader.getResource(EXPRESSIONS_SUBMITTED_FORM, StandardCharsets.UTF_8);
        // Execution of the rules
        final List<DroolsForm> submittedForms = executeDroolsEngine(baseFormJson);
        //Order comes from metadata.
        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().get("/DroolsSubmittedForm[@label='ExpressionsTest']/children/DroolsSubmittedCategory[@name='Category1']").get("categoryText"), "This is a string");
        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().get("/DroolsSubmittedForm[@label='ExpressionsTest']").get("formText"), "This is a string");
    }

}
