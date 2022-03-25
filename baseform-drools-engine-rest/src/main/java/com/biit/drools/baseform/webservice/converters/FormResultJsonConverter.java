package com.biit.drools.baseform.webservice.converters;

import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.boot.jackson.JsonComponent;

import java.io.IOException;

@JsonComponent
public class FormResultJsonConverter {

    public static class FormResultJsonSerializer extends JsonSerializer<FormResult> {

        @Override
        public void serialize(FormResult formResult, JsonGenerator jsonGenerator,
                              SerializerProvider serializerProvider) throws IOException {

            jsonGenerator.writeStartObject();
            jsonGenerator.writeRawValue(formResult.toJson());
            jsonGenerator.writeEndObject();
        }
    }

    public static class FormResultJsonDeserializer extends JsonDeserializer<FormResult> {

        @Override
        public FormResult deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
            return FormResult.fromJson(jsonParser.readValueAsTree().toString());
        }
    }
}
