package com.biit.drools.baseform.core.models;

import com.biit.server.controllers.models.ElementDTO;

public class ProcessedFormDTO extends ElementDTO<Long> {

    private Long id;

    private String formName;

    private int formVersion;

    private String organization;

    private String createdBy;

    private String form;

    public ProcessedFormDTO() {
        super();
    }

    public ProcessedFormDTO(String formName, int formVersion, String organization, String createdBy, String form) {
        this.formName = formName;
        this.formVersion = formVersion;
        this.organization = organization;
        this.createdBy = createdBy;
        this.form = form;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getFormName() {
        return formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
    }

    public int getFormVersion() {
        return formVersion;
    }

    public void setFormVersion(int formVersion) {
        this.formVersion = formVersion;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    @Override
    public String getCreatedBy() {
        return createdBy;
    }

    @Override
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getForm() {
        return form;
    }

    public void setForm(String form) {
        this.form = form;
    }
}
