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

import com.biit.drools.baseform.core.providers.ProcessedFormProvider;
import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.drools.baseform.persistence.repositories.ProcessedFormRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.LocalDateTime;

@SpringBootTest
@Test(groups = {"processedForms"})
//@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class ProcessedFormProviderTests extends AbstractTestNGSpringContextTests {
    private static final String ORGANIZATION = "The Organization";

    private static final String FORM_NAME_1 = "Form1";
    private static final int FORM_VERSION_1 = 1;
    private static final String FORM_CREATED_BY_1 = "Platon";

    private static final String FORM_NAME_2 = "Form2";
    private static final int FORM_VERSION_2 = 1;
    private static final String FORM_CREATED_BY_2 = "Platon";

    private static final String FORM_NAME_3 = "Form3";
    private static final int FORM_VERSION_3 = 1;
    private static final String FORM_CREATED_BY_3 = "Socrates";

    private static final String FORM_NAME_4 = "Form4";
    private static final int FORM_VERSION_4 = 2;
    private static final String FORM_CREATED_BY_4 = "Socrates";

    @Autowired
    private ProcessedFormRepository processedFormRepository;

    @Autowired
    private ProcessedFormProvider processedFormProvider;

    private ProcessedForm createForm(String formName, int formVersion, String createdBy) {
        ProcessedForm processedForm = new ProcessedForm();
        processedForm.setOrganization(ORGANIZATION);
        processedForm.setFormName(formName);
        processedForm.setFormVersion(formVersion);
        processedForm.setCreatedBy(createdBy);
        processedForm.setForm("");
        return processedForm;
    }

    @BeforeClass
    public void prepare() throws InterruptedException {
        processedFormProvider.save(createForm(FORM_NAME_1, FORM_VERSION_1, FORM_CREATED_BY_1));
        Thread.sleep(1000);
        processedFormProvider.save(createForm(FORM_NAME_2, FORM_VERSION_2, FORM_CREATED_BY_2));
        Thread.sleep(1000);
        processedFormProvider.save(createForm(FORM_NAME_3, FORM_VERSION_3, FORM_CREATED_BY_3));
        Thread.sleep(1000);
        processedFormProvider.save(createForm(FORM_NAME_4, FORM_VERSION_4, FORM_CREATED_BY_4));
    }

    @Test
    public void searchForm() {
        Assert.assertEquals(processedFormProvider.findBy(null, FORM_VERSION_1, ORGANIZATION, null, null, null).size(), 3);
        Assert.assertEquals(processedFormProvider.findBy(null, null, null, FORM_CREATED_BY_1, null, null).size(), 2);
        Assert.assertEquals(processedFormProvider.findBy(null, 2, null, null, null, null).size(), 1);
        Assert.assertEquals(processedFormProvider.findBy(null, 1, null, null, null, null).size(), 3);
        Assert.assertEquals(processedFormProvider.findBy(null, 1, null, FORM_CREATED_BY_3, null, null).size(), 1);
        Assert.assertEquals(processedFormProvider.findBy(null, null, ORGANIZATION, null, null, null).size(), 4);
    }

    @Test
    public void searchFormByTime() {
        Assert.assertEquals(processedFormProvider.findBy(null, null, null, null, LocalDateTime.now().minusSeconds(2), LocalDateTime.now()).size(), 2);
        Assert.assertEquals(processedFormProvider.findBy(null, null, null, null, LocalDateTime.now().minusHours(10), LocalDateTime.now()).size(), 4);
    }

    @Test
    public void searchLatest() {
        Assert.assertEquals(processedFormProvider.findLatest(null, null, null, ORGANIZATION).get().getFormName(), FORM_NAME_4);
        Assert.assertEquals(processedFormProvider.findLatest(null, null, FORM_CREATED_BY_1, null).get().getFormName(), FORM_NAME_2);
        Assert.assertEquals(processedFormProvider.findLatest(null, 1, null, null).get().getFormName(), FORM_NAME_3);
    }

    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        processedFormProvider.deleteAll();
    }
}
