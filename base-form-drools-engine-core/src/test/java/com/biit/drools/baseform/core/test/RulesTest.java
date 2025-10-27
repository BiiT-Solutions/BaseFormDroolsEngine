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

import com.biit.drools.baseform.core.controllers.RulesController;
import com.biit.drools.baseform.persistence.entities.Rules;
import com.biit.utils.file.FileReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.util.ResourceUtils;
import org.springframework.web.multipart.MultipartFile;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@SpringBootTest
@Test(groups = {"rulesTest"})
public class RulesTest extends AbstractTestNGSpringContextTests {

    private static final String FORM_GLOBAL_VARIABLES_PATH = "sum/Sum_globalVariables_v1.json";
    private static final String FORM_METADATA_PATH = "sum/Sum_metadata_v1.json";
    private static final String FORM_METADATA_RULES_PATH = "sum/Sum_v1.drl";

    @Autowired
    private RulesController rulesController;

    private File zipFile;

    private void addFile(ZipOutputStream zipOut, String resource) throws IOException {
        File fileToZip = ResourceUtils.getFile("classpath:" + resource);
        FileInputStream fis = new FileInputStream(fileToZip);
        ZipEntry zipEntry = new ZipEntry(fileToZip.getName());
        zipOut.putNextEntry(zipEntry);

        byte[] bytes = new byte[1024];
        int length;
        while ((length = fis.read(bytes)) >= 0) {
            zipOut.write(bytes, 0, length);
        }

        fis.close();
    }

    @BeforeClass
    public void createZip() throws IOException {
        zipFile = File.createTempFile("sum", ".zip", new File(System.getProperty("java.io.tmpdir")));
        zipFile.deleteOnExit();

        FileOutputStream fos = new FileOutputStream(zipFile);
        ZipOutputStream zipOut = new ZipOutputStream(fos);

        addFile(zipOut, FORM_GLOBAL_VARIABLES_PATH);
        addFile(zipOut, FORM_METADATA_PATH);
        addFile(zipOut, FORM_METADATA_RULES_PATH);

        zipOut.close();
        fos.close();
    }

    @Test
    public void installZipRules() throws IOException {
        try (InputStream targetStream = new FileInputStream(zipFile)) {
            MultipartFile result = new MockMultipartFile("sum.zip", targetStream);
            Rules rules = rulesController.extractRules(result, null);
            Assert.assertEquals(rules.getFormName(), "Sum");
            Assert.assertEquals(rules.getFormLinkedVersions().size(), 1);
            Assert.assertTrue(rules.getFormLinkedVersions().contains(1));
            Assert.assertEquals(rules.getDroolsRules().trim(), FileReader.getResource(FORM_METADATA_RULES_PATH, StandardCharsets.UTF_8).trim());
        }
    }
}
