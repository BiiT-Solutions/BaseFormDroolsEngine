package com.biit.drools.baseform.persistence.entities;

import com.biit.server.persistence.entities.Element;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Table(name = "received_forms")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public class ReceivedForm extends Element {

    @Column(name = "name")
    private String name;

    @Column(name = "version")
    private int version;

    @Column(name = "organization")
    private long organizationId;

    @Column(name = "created_by")
    private String createdBy;

    @Lob
    @Column(name = "form", columnDefinition = "CLOB")
    private String form;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(long organizationId) {
        this.organizationId = organizationId;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getForm() {
        return form;
    }

    public void setForm(String form) {
        this.form = form;
    }

    @Override
    public String toString() {
        return "ReceivedForm{"
                + "formName='" + name + '\''
                + ", formVersion=" + version
                + '}';
    }
}
