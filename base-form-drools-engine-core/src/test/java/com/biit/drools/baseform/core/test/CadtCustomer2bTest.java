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
public class CadtCustomer2bTest extends AbstractTestNGSpringContextTests {
    //It is a standard CADT json, but with the label forcing to use only CADT Customer 2 rules.
    private final static String CADT_CUSTOMER_2_SUBMITTED_FORM = "forms/CADT_Customer_2b.json";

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
        final String baseFormJson = FileReader.getResource(CADT_CUSTOMER_2_SUBMITTED_FORM, StandardCharsets.UTF_8);
        // Execution of the rules
        final List<DroolsForm> submittedForms = executeDroolsEngine(baseFormJson);
        Assert.assertEquals(submittedForms.size(), 1);

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("FourthDiscardedCard"), "INNOVATOR");

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("FirstGroupSecondDiscardedTitle"), "INNOVATOR");

        Assert.assertTrue(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("FirstGroupSecondDiscardedArchetypeText").toString().startsWith("Likely wit and originality"));

        Assert.assertTrue(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("FirstGroupSecondDiscardedConsiderations").toString().startsWith("While you have not chosen any of the competencies"));

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("EighthDiscardedCard"), "BANKER");

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("SecondGroupSecondDiscardedTitle"), "BANKER");

        Assert.assertTrue(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("SecondGroupSecondDiscardedArchetypeText").toString().startsWith("By nature you are a banker focused on material"));

        Assert.assertTrue(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("SecondGroupSecondDiscardedConsiderations").toString().startsWith("Choosing business-minded competencies means that"));

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("SecondDiscardedTitle"), "Remain free in bondage");

        Assert.assertTrue(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("SecondGroupFirstDiscardedConsiderations").toString().startsWith("Choosing client-oriented competence means"));
    }

}
