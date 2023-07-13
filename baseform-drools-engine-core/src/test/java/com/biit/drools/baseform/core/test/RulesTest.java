package com.biit.drools.baseform.core.test;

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

    private static final String FORM_GLOBAL_VARIABLES_PATH = "Sum/Sum_globalVariables_v1.json";
    private static final String FORM_METADATA_PATH = "Sum/Sum_metadata_v1.json";
    private static final String FORM_METADATA_RULES_PATH = "Sum/Sum_v1.drl";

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
        zipFile = File.createTempFile("Sum", ".zip", new File(System.getProperty("java.io.tmpdir")));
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
            MultipartFile result = new MockMultipartFile("Sum.zip", targetStream);
            Rules rules = rulesController.extractRules(result, null);
            Assert.assertEquals(rules.getFormName(), "Sum");
            Assert.assertEquals(rules.getFormLinkedVersions().size(), 1);
            Assert.assertTrue(rules.getFormLinkedVersions().contains(1));
            Assert.assertEquals(rules.getDroolsRules().trim(), FileReader.getResource(FORM_METADATA_RULES_PATH, StandardCharsets.UTF_8).trim());
        }
    }
}
