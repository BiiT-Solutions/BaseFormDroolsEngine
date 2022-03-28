package com.biit.drools.baseform;

import com.biit.form.result.FormResult;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;

@JsonTest
public class FormRunnerSerialization extends AbstractTestNGSpringContextTests {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testDeserializationSerializationFormResult() throws IOException, URISyntaxException {
        FormResult formResult = objectMapper.readValue(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader().getResource("FormResult.json").toURI()))), FormResult.class);
        Assert.assertEquals(objectMapper.writeValueAsString(formResult),
                new String(Files.readAllBytes(Paths.get(getClass().getClassLoader().getResource("FormResult.json").toURI()))));
    }

    @Test
    public void testDeserializationSerializationSubmittedForm() throws IOException, URISyntaxException {
        SubmittedForm formResult = objectMapper.readValue(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader().getResource("SubmittedForm.json").toURI()))), SubmittedForm.class);
        Assert.assertEquals(objectMapper.writeValueAsString(formResult),
                new String(Files.readAllBytes(Paths.get(getClass().getClassLoader().getResource("SubmittedForm.json").toURI()))));
    }

}
