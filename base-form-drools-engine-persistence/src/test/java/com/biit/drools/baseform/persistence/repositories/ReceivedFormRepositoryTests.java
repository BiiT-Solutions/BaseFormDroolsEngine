package com.biit.drools.baseform.persistence.repositories;

/*-
 * #%L
 * Base Form Drools Engine (Persistence)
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

import com.biit.drools.baseform.persistence.entities.ReceivedForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.LocalDateTime;

@SpringBootTest
@Test(groups = {"receivedFormRepository"})
//@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class ReceivedFormRepositoryTests extends AbstractTestNGSpringContextTests {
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
    private ReceivedFormRepository receivedFormRepository;

    private ReceivedForm createForm(String formName, int formVersion, String createdBy) {
        ReceivedForm receivedForm = new ReceivedForm();
        receivedForm.setOrganization(ORGANIZATION);
        receivedForm.setFormName(formName);
        receivedForm.setFormVersion(formVersion);
        receivedForm.setCreatedBy(createdBy);
        receivedForm.setForm("");
        return receivedForm;
    }

    @BeforeClass
    public void prepare() throws InterruptedException {
        receivedFormRepository.save(createForm(FORM_NAME_1, FORM_VERSION_1, FORM_CREATED_BY_1));
        Thread.sleep(1000);
        receivedFormRepository.save(createForm(FORM_NAME_2, FORM_VERSION_2, FORM_CREATED_BY_2));
        Thread.sleep(1000);
        receivedFormRepository.save(createForm(FORM_NAME_3, FORM_VERSION_3, FORM_CREATED_BY_3));
        Thread.sleep(1000);
        receivedFormRepository.save(createForm(FORM_NAME_4, FORM_VERSION_4, FORM_CREATED_BY_4));
    }

    @Test
    public void searchForm() {
        Assert.assertEquals(receivedFormRepository.findByHash(null, FORM_VERSION_1, ORGANIZATION, null, null, null).size(), 3);
        Assert.assertEquals(receivedFormRepository.findByHash(null, null, null, FORM_CREATED_BY_1, null, null).size(), 2);
        Assert.assertEquals(receivedFormRepository.findByHash(null, 2, null, null, null, null).size(), 1);
        Assert.assertEquals(receivedFormRepository.findByHash(null, 1, null, null, null, null).size(), 3);
        Assert.assertEquals(receivedFormRepository.findByHash(null, 1, null, FORM_CREATED_BY_3, null, null).size(), 1);
        Assert.assertEquals(receivedFormRepository.findByHash(null, null, ORGANIZATION, null, null, null).size(), 4);
    }

    //Sometimes fails in jenkins ¿?
    @Test(enabled = false)
    public void searchFormByTime() {
        Assert.assertEquals(receivedFormRepository.findByHash(null, null, null, null, LocalDateTime.now().minusSeconds(2), LocalDateTime.now()).size(), 2);
        Assert.assertEquals(receivedFormRepository.findByHash(null, null, null, null, LocalDateTime.now().minusHours(10), LocalDateTime.now()).size(), 4);
    }

    @Test
    public void searchLatest() {
        Assert.assertEquals(receivedFormRepository.findLatestByHash(null, null, null, ORGANIZATION).get(0).getFormName(), FORM_NAME_4);
        Assert.assertEquals(receivedFormRepository.findLatestByHash(null, null, FORM_CREATED_BY_1, null).get(0).getFormName(), FORM_NAME_2);
        Assert.assertEquals(receivedFormRepository.findLatestByHash(null, 1, null, null).get(0).getFormName(), FORM_NAME_3);
    }

    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        receivedFormRepository.deleteAll();
    }
}
