package com.biit.baseform.drools.core.json;

import com.biit.form.entity.BaseFormMetadata;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

/**
 * This class takes a java class and transforms it to a json string<br>
 * Used to convert the global variables array to a json string and store it
 */
public class BaseFormMetadataFromJson {

	public static BaseFormMetadata fromJson(String jsonString) throws JsonSyntaxException {
		GsonBuilder gsonBuilder = new GsonBuilder();
		gsonBuilder.registerTypeAdapter(BaseFormMetadata.class, new BaseFormMetadataDeserializer());
		Gson gson = gsonBuilder.create();
		return gson.fromJson(jsonString, BaseFormMetadata.class);
	}
}
