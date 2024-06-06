package com.biit.drools.baseform.core.models;

import com.biit.server.controllers.models.ElementDTO;

public class ProcessedFormDTO extends ElementDTO<Long> {

    private Long id;

    private String formName;

    private int formVersion;

    private Long organizationId;

    private String createdBy;

    private String form;

    public ProcessedFormDTO() {
        super();
    }

    public ProcessedFormDTO(String formName, int formVersion, Long organizationId, String createdBy, String form) {
        this.formName = formName;
        this.formVersion = formVersion;
        this.organizationId = organizationId;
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

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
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
