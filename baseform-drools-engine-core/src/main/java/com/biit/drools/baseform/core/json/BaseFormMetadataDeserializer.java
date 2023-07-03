package com.biit.drools.baseform.core.json;

import com.biit.form.entity.BaseFormMetadata;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class BaseFormMetadataDeserializer implements JsonDeserializer<BaseFormMetadata> {

    @Override
    public BaseFormMetadata deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
            throws JsonParseException {

        final JsonObject jsonObject = json.getAsJsonObject();
        final BaseFormMetadata baseFormMetadata = new BaseFormMetadata();

        // Form information
        baseFormMetadata.setFormLabel(parseString("label", jsonObject, context));
        baseFormMetadata.setFormOrganizationId(parseLong("organizationId", jsonObject, context));
        baseFormMetadata.setFormVersion(parseInteger("version", jsonObject, context));

        // Abcd link information
        baseFormMetadata.setLinkedLabel(parseString("linkedLabel", jsonObject, context));
        baseFormMetadata.setLinkedOrganizationId(parseLong("linkedOrganizationId", jsonObject, context));
        final Type listType = new TypeToken<ArrayList<Integer>>() {
        }.getType();
        final JsonElement valuesJson = jsonObject.get("linkedVersions");
        if (valuesJson != null) {
            final List<Integer> values = context.deserialize(valuesJson, listType);
            baseFormMetadata.getLinkedVersions().addAll(values);
        }
        return baseFormMetadata;
    }

    public String parseString(String name, JsonObject jobject, JsonDeserializationContext context) {
        if (jobject.get(name) != null) {
            return (String) context.deserialize(jobject.get(name), String.class);
        }
        return null;
    }

    public Integer parseInteger(String name, JsonObject jobject, JsonDeserializationContext context) {
        if (jobject.get(name) != null) {
            return (Integer) context.deserialize(jobject.get(name), Integer.class);
        }
        return null;
    }

    public Long parseLong(String name, JsonObject jobject, JsonDeserializationContext context) {
        if (jobject.get(name) != null) {
            return (Long) context.deserialize(jobject.get(name), Long.class);
        }
        return null;
    }

}
