package com.biit.baseform.drools.security;

/**
 * This roles must be inserted in Liferay.
 */
public enum BaseFormDroolsEngineRoles {

	/* empty role */
	NULL(""),

	WEB_SERVICE_USER("base-form-drools_web-service-user");

	private String stringTag;

	BaseFormDroolsEngineRoles(String stringTag) {
		this.stringTag = stringTag;
	}

	public String getStringTag() {
		return stringTag;
	}

	public static BaseFormDroolsEngineRoles parseTag(String stringTag) {
		for (BaseFormDroolsEngineRoles role : values()) {
			if (stringTag.toLowerCase().equals(role.getStringTag())) {
				return role;
			}
		}
		return NULL;
	}
}
