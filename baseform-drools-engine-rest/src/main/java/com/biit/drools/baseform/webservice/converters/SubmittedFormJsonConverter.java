package com.biit.drools.baseform.webservice.converters;

import com.biit.form.result.FormResult;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.boot.jackson.JsonComponent;

import java.io.IOException;

@JsonComponent
public class SubmittedFormJsonConverter {

    public static class SubmittedFormJsonSerializer extends JsonSerializer<SubmittedForm> {

        @Override
        public void serialize(SubmittedForm submittedForm, JsonGenerator jsonGenerator,
                              SerializerProvider serializerProvider) throws IOException {
            jsonGenerator.writeRawValue(submittedForm.toJson());
        }
    }

    public static class SubmittedFormJsonDeserializer extends JsonDeserializer<SubmittedForm> {

        @Override
        public SubmittedForm deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
            return SubmittedForm.getFromJson(jsonParser.readValueAsTree().toString());
        }
    }
}
