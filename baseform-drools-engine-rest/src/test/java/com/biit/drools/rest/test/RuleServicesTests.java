package com.biit.drools.rest.test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.util.ResourceUtils;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@SpringBootTest
public class RuleServicesTests extends AbstractTestNGSpringContextTests {

    private static final String FORM_GLOBAL_VARIABLES_PATH = "Sum/Sum_globalVariables_v1.json";
    private static final String FORM_METADATA_PATH = "Sum/Sum_metadata_v1.json";
    private static final String FORM_METADATA_RULES_PATH = "Sum/Sum_v1.drl";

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

}
