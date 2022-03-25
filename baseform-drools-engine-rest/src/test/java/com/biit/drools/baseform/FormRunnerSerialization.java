package com.biit.drools.baseform;

import com.biit.form.result.FormResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Test;

@JsonTest
public class FormRunnerSerialization extends AbstractTestNGSpringContextTests {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testSerialization() throws JsonProcessingException {
        FormResult formResult = new FormResult();
        Assert.assertEquals("{\"favoriteColor\":\"#f0f8ff\"}", objectMapper.writeValueAsString(formResult));
    }

}
