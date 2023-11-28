package com.biit.drools.baseform.core.test;

import com.biit.drools.baseform.core.controllers.kafka.EventController;
import com.biit.drools.baseform.core.providers.ReceivedFormProvider;
import com.biit.drools.baseform.persistence.entities.ReceivedForm;
import com.biit.form.result.FormResult;
import com.biit.kafka.config.ObjectMapperFactory;
import com.biit.kafka.events.Event;
import com.biit.utils.file.FileReader;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Optional;

@SpringBootTest
@Test(groups = "eventController")
public class EventControllerTests extends AbstractTestNGSpringContextTests {
    private static String EVENT_CREATOR = "Thor";
    private static String EVENT_GROUP = "Marvel";
    private final static String CADT_SUBMITTED_FORM = "forms/CADT.json";

    @Autowired
    private EventController eventController;

    @Autowired
    private ReceivedFormProvider receivedFormProvider;

    private String readEventPayload(String resourceFile) {
        try {
            return new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                    .getResource("forms" + File.separator + resourceFile).toURI()))).trim();
        } catch (IOException | URISyntaxException e) {
            Assert.fail();
        }
        return null;
    }

    @Test
    public void checkEventParsing() throws JsonProcessingException, FileNotFoundException {
        Event event = new Event();
        event.setPayload(FormResult.fromJson(FileReader.getResource(CADT_SUBMITTED_FORM, StandardCharsets.UTF_8)));
        event.setCreatedBy(EVENT_CREATOR);


        eventController.eventHandler(event, EVENT_GROUP, "", 0, "", System.currentTimeMillis());
        Optional<ReceivedForm> receivedFormOptional = receivedFormProvider.findLatest(null, null, EVENT_CREATOR, null);
        Assert.assertTrue(receivedFormOptional.isPresent());
        final FormResult formResult = ObjectMapperFactory.getObjectMapper().readValue(
                receivedFormOptional.get().getForm(), FormResult.class);
        Assert.assertEquals(formResult.getLabel(), "CADT");
        Assert.assertEquals(formResult.getChildren().size(), 2);
    }
}
