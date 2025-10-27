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
public class CadtTest extends AbstractTestNGSpringContextTests {
    private final static String CADT_SUBMITTED_FORM = "forms/CADT.json";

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
        Assert.assertEquals(submittedForms.size(), 2);

        //Order comes from metadata.
        final String textXml = ((DroolsSubmittedForm) (submittedForms.get(0)).getDroolsSubmittedForm()).generateXML();
        //Assert.assertTrue(textXml.contains("<AdaptabilityCell3>"));
        //UniversalCell1 -> Focused on caring for others. Is quick to sense when something is wrong with others and solve it asap. Is patient and helpful, a real co-suffer who can deny himself, forget and sacrifice.
        Assert.assertTrue(textXml.contains("Focused on caring"));
        //UniversalCell2 -> Listens without judging. Helpful, empathetic happy to offer solutions. May become abstracted in others problem.
        Assert.assertTrue(textXml.contains("Listens without judging."));

        final String scoreXml = ((DroolsSubmittedForm) submittedForms.get(1).getDroolsSubmittedForm()).generateXML();
        Assert.assertTrue(scoreXml.contains("<ReceptiveScore>"));
    }

}
