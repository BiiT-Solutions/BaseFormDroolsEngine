package com.biit.baseform.drools.configuration;

import com.biit.baseform.drools.logger.BaseFormDroolsEngineLogger;
import com.biit.utils.configuration.ConfigurationReader;
import com.biit.utils.configuration.PropertiesSourceFile;
import com.biit.utils.configuration.SystemVariablePropertiesSourceFile;
import com.biit.utils.configuration.exception.PropertyNotFoundException;

public class BaseFormDroolsEngineConfigurationReader extends ConfigurationReader {

	private static final String CONFIG_FILE = "settings.conf";
	private static final String SYSTEM_VARIABLE_CONFIG = "FORMRUNNER_DROOLSENGINE_CONFIG";

	// Tags
	private static final String ID_EXAMINATION_FORM_ID = "examination.form.id";
	private static final String ID_BIRT_APPOINTMENT_URL = "birt.url";
	private static final String TEXT_VALIDATOR_REGEX = "regex.text";
	private static final String PHONE_VALIDATOR_REGEX = "regex.phone";
	private static final String EMAIL_VALIDATOR_REGEX = "regex.email";
	private static final String POSTALCODE_VALIDATOR_REGEX = "regex.postalCode";
	private static final String NUMBER_VALIDATOR_REGEX = "regex.number";
	private static final String DATE_VALIDATOR_REGEX = "regex.date";

	// Default
	private static final String DEFAULT_EXAMINATION_FORM_ID = null;

	private static BaseFormDroolsEngineConfigurationReader instance;

	private BaseFormDroolsEngineConfigurationReader() {
		super();

		addProperty(ID_EXAMINATION_FORM_ID, DEFAULT_EXAMINATION_FORM_ID);
		addProperty(ID_BIRT_APPOINTMENT_URL, "");
		addProperty(TEXT_VALIDATOR_REGEX, "");
		addProperty(PHONE_VALIDATOR_REGEX, "");
		addProperty(EMAIL_VALIDATOR_REGEX, "");
		addProperty(POSTALCODE_VALIDATOR_REGEX, "");
		addProperty(NUMBER_VALIDATOR_REGEX, "");
		addProperty(DATE_VALIDATOR_REGEX, "");

		addPropertiesSource(new PropertiesSourceFile(CONFIG_FILE));
		addPropertiesSource(new SystemVariablePropertiesSourceFile(SYSTEM_VARIABLE_CONFIG, CONFIG_FILE));

		readConfigurations();
	}

	public static ConfigurationReader getInstance() {
		if (instance == null) {
			synchronized (ConfigurationReader.class) {
				if (instance == null) {
					instance = new BaseFormDroolsEngineConfigurationReader();
				}
			}
		}
		return instance;
	}

	private String getPropertyLogException(String propertyId) {
		try {
			return getProperty(propertyId);
		} catch (PropertyNotFoundException e) {
			BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), e);
			return null;
		}
	}

	public Long getExaminationForm() {
		try {
			return Long.parseLong(getPropertyLogException(ID_EXAMINATION_FORM_ID));
		} catch (NumberFormatException e) {
			return null;
		}
	}

	public String getBirtUrl() {
		return getPropertyLogException(ID_BIRT_APPOINTMENT_URL);
	}

	public String getTextValidatorRegex() {
		return getPropertyLogException(TEXT_VALIDATOR_REGEX);
	}

	public String getPhoneValidatorRegex() {
		return getPropertyLogException(PHONE_VALIDATOR_REGEX);
	}

	public String getEmailValidatorRegex() {
		return getPropertyLogException(EMAIL_VALIDATOR_REGEX);
	}

	public String getPostalCodeValidatorRegex() {
		return getPropertyLogException(POSTALCODE_VALIDATOR_REGEX);
	}

	public String getNumberValidatorRegex() {
		return getPropertyLogException(NUMBER_VALIDATOR_REGEX);
	}

	public String getDateValidatorRegex() {
		return getPropertyLogException(DATE_VALIDATOR_REGEX);
	}
}
