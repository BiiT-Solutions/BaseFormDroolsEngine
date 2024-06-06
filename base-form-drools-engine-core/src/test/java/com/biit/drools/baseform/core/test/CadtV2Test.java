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
@Test(groups = {"examinationsTests"})
public class CadtV2Test extends AbstractTestNGSpringContextTests {
    private final static String CADT_SUBMITTED_FORM = "forms/CADT_v2.json";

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
    public void cadtTest() throws FileNotFoundException, JsonProcessingException {
        final String baseFormJson = FileReader.getResource(CADT_SUBMITTED_FORM, StandardCharsets.UTF_8);
        // Execution of the rules
        final List<DroolsForm> submittedForms = executeDroolsEngine(baseFormJson);
        //Template Rules and Scores
        Assert.assertEquals(submittedForms.size(), 1);

        //Does not select strategist and scientist
        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next().get("FirstGroupDiscardedCard"), "strategist");
        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next().get("SecondGroupDiscardedCard"), "scientist");
        Assert.assertTrue(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next().get("UnselectedPreferencePositiveText").toString().contains("Strong analytical"));
        Assert.assertTrue(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next().get("UnselectedPreferenceNegativeText").toString().contains("Workaholic"));
    }

}
