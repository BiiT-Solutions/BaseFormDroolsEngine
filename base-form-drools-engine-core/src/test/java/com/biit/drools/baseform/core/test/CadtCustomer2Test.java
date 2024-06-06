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
public class CadtCustomer2Test extends AbstractTestNGSpringContextTests {
    //It is a standard CADT json, but with the label forcing to use only CADT Customer 2 rules.
    private final static String CADT_CUSTOMER_2_SUBMITTED_FORM = "forms/CADT_Customer_2.json";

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
                .get("FourthDiscardedCard"), "VISIONARY");

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("FirstGroupSecondDiscardedTitle"), "VISIONARY");

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("FirstGroupSecondDiscardedArchetypeText"), "VISIONARY");

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("FirstGroupSecondDiscardedConsiderations"), "00");

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("EighthDiscardedCard"), "SALESMAN");

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("SecondGroupSecondDiscardedTitle"), "SALESMAN");

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("SecondGroupSecondDiscardedArchetypeText"), "SALESMAN");

        Assert.assertEquals(((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).getFormVariables().values().iterator().next()
                .get("SecondGroupSecondDiscardedConsiderations"), "00");
    }

}
