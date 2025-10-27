package com.biit.drools.baseform.core.test;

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
        List<DroolsForm> submittedForms = baseFormDroolsRulesManager.executeDroolsEngine(baseForm);

        return ((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).generateXML();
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
