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

import com.biit.drools.baseform.core.controllers.kafka.EventController;
import com.biit.drools.baseform.core.providers.ReceivedFormProvider;
import com.biit.drools.baseform.persistence.entities.ReceivedForm;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.form.result.FormResult;
import com.biit.kafka.config.ObjectMapperFactory;
import com.biit.kafka.events.Event;
import com.biit.utils.file.FileReader;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@SpringBootTest
@Test(groups = "eventController")
public class EventControllerTests extends AbstractTestNGSpringContextTests {
    private static String EVENT_CREATOR = "Groot";
    private static String EVENT_GROUP = "Marvel";
    private final static String CADT_SUBMITTED_FORM = "forms/CADT.json";

    @Autowired
    private EventController eventController;

    @Autowired
    private ReceivedFormProvider receivedFormProvider;

    @AfterClass
    public void checkContent() throws FileNotFoundException, JsonProcessingException {
        Assert.assertNotNull(ObjectMapperFactory.getObjectMapper().readValue(
                FileReader.getResource(CADT_SUBMITTED_FORM, StandardCharsets.UTF_8), FormResult.class));
    }

    @Test
    public void checkEventParsing() throws JsonProcessingException, FileNotFoundException {
        Event event = new Event();
        event.setEntity(ObjectMapperFactory.getObjectMapper().readValue(
                FileReader.getResource(CADT_SUBMITTED_FORM, StandardCharsets.UTF_8), FormResult.class));
//        event.setPayload(ObjectMapperFactory.getObjectMapper().writeValueAsString(FileReader.getResource(CADT_SUBMITTED_FORM, StandardCharsets.UTF_8)));
//        event.setPayload(FileReader.getResource(CADT_SUBMITTED_FORM, StandardCharsets.UTF_8));
        event.setCreatedBy(EVENT_CREATOR);

        //Assert.assertEquals(event.getPayload(), FileReader.getResource(CADT_SUBMITTED_FORM, StandardCharsets.UTF_8));
        eventController.eventHandler(event, EVENT_GROUP, "", 0, "", System.currentTimeMillis());
        Optional<ReceivedForm> receivedFormOptional = receivedFormProvider.findLatest("form", null, EVENT_CREATOR, null);
        Assert.assertTrue(receivedFormOptional.isPresent());
        //Assert.assertEquals(receivedFormOptional.get().getForm(), FileReader.getResource(CADT_SUBMITTED_FORM, StandardCharsets.UTF_8));
        final FormResult formResult = ObjectMapperFactory.getObjectMapper().readValue(
                receivedFormOptional.get().getForm(), FormResult.class);
        Assert.assertEquals(formResult.getLabel(), "CADT");
        Assert.assertEquals(formResult.getChildren().size(), 2);
    }
}
