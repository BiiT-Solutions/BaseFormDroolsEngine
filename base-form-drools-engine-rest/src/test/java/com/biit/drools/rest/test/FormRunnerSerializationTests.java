package com.biit.drools.rest.test;

import com.biit.form.result.FormResult;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;

@Test(groups = "formRunnerSerialization")
@SpringBootTest
public class FormRunnerSerializationTests extends AbstractTestNGSpringContextTests {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testDeserializationSerializationFormResult() throws IOException, URISyntaxException {
        final FormResult formResult = objectMapper.readValue(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader().getResource("FormResult.json").toURI()))), FormResult.class);
        Assert.assertEquals(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(formResult),
                new String(Files.readAllBytes(Paths.get(getClass().getClassLoader().getResource("FormResult.json").toURI()))));
    }

    @Test
    public void testDeserializationSerializationSubmittedForm() throws IOException, URISyntaxException {
        final SubmittedForm formResult = objectMapper.readValue(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader().getResource("SubmittedForm.json").toURI()))), SubmittedForm.class);
        Assert.assertEquals(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(formResult),
                new String(Files.readAllBytes(Paths.get(getClass().getClassLoader().getResource("SubmittedForm.json").toURI()))));
    }

}
