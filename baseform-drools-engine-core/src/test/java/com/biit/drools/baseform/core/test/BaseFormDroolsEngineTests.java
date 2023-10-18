package com.biit.drools.baseform.core.test;

import com.biit.drools.baseform.core.engine.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.persistence.repositories.GlobalVariablesRepository;
import com.biit.drools.baseform.persistence.repositories.RulesRepository;
import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedCategory;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.ISubmittedFormElement;
import com.biit.utils.file.FileReader;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@SpringBootTest
@Test(groups = {"droolsResultGenerator"})
public class BaseFormDroolsEngineTests extends AbstractTestNGSpringContextTests {

    private final static String BASE_FORM_FILE_PATH = "forms/baseFormTest1.json";
    private final static String MULTI_ANSWER_FORM_FILE_PATH = "forms/multiAnswerFormTest.json";
    private final static Double DROOLS_ANSWER = 23.515579071134628;
    private final static Double MULTI_SELECT_ANSWER = 3.0;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private RulesRepository rulesRepository;

    @Autowired
    private GlobalVariablesRepository globalVariablesRepository;

    @Test
    public void checkDroolsResult() throws IOException {
        BaseForm baseForm = FormResult.fromJson(FileReader.getResource(BASE_FORM_FILE_PATH, StandardCharsets.UTF_8));
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        List<ISubmittedForm> submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                "Drools engine rules execution finished");

        Assert.assertNotNull(submittedForms);
        Assert.assertFalse(submittedForms.isEmpty());

        Assert.assertEquals(DROOLS_ANSWER, ((DroolsSubmittedForm) ((DroolsForm) submittedForms.get(0)).getDroolsSubmittedForm())
                .getVariableValue("FormBmi"));
    }

    @Test
    public void checkMultiSelectAnswer() throws IOException {
        BaseForm baseForm = FormResult
                .fromJson(FileReader.getResource(MULTI_ANSWER_FORM_FILE_PATH, StandardCharsets.UTF_8));
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        List<ISubmittedForm> submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(),
                "Drools engine rules execution finished");

        if (submittedForms != null && !submittedForms.isEmpty()) {
            Assert.assertEquals(
                    ((ISubmittedFormElement) ((DroolsForm) submittedForms.get(0))
                            .getDroolsSubmittedForm().getChild(ISubmittedCategory.class, "Category1"))
                            .getVariableValue("score"), MULTI_SELECT_ANSWER);

        } else {
            Assert.fail();
        }
    }

    @Test
    public void checkSerialization() throws JsonProcessingException, FileNotFoundException {
        BaseForm baseForm = FormResult
                .fromJson(FileReader.getResource(MULTI_ANSWER_FORM_FILE_PATH, StandardCharsets.UTF_8));
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Base form generated");
        BaseFormDroolsRulesManager baseFormDroolsRulesManager = new BaseFormDroolsRulesManager(rulesRepository, globalVariablesRepository);
        BaseFormDroolsEngineLogger.debug(BaseFormDroolsRulesManager.class.getName(), "Launching drools engine");
        List<ISubmittedForm> submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);

        final String jsonValue = objectMapper.writeValueAsString(submittedForms.get(0));
    }

}
