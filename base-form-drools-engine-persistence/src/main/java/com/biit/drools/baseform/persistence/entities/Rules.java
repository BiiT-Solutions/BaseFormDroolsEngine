package com.biit.drools.baseform.persistence.entities;

import com.biit.database.encryption.StringCryptoConverter;
import com.biit.server.persistence.entities.Element;
import jakarta.persistence.Cacheable;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.Collections;
import java.util.Set;

@Entity
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Table(name = "form_rules",
        indexes = {
                @Index(name = "ind_name", columnList = "form_name"),
                @Index(name = "ind_version", columnList = "form_version"),
                @Index(name = "ind_organization", columnList = "organization_id"),
                @Index(name = "ind_linked_name", columnList = "form_linked_name"),
                @Index(name = "ind_linked_organization", columnList = "linked_organization_id"),
        })
public class Rules extends Element<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "form_name")
    @Convert(converter = StringCryptoConverter.class)
    private String formName;

    @Column(name = "form_version")
    private Integer formVersion;

    @Column(name = "form_linked_name")
    private String formLinkedName;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "rules_linked_versions")
    @Fetch(value = FetchMode.SUBSELECT)
    private Set<Integer> formLinkedVersions = null;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "drools_rules", columnDefinition = "TEXT")
    @Convert(converter = StringCryptoConverter.class)
    private String droolsRules;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "linked_organization_id")
    private Long linkedOrganizationId;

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

    public Integer getFormVersion() {
        return formVersion;
    }

    public void setFormVersion(Integer formVersion) {
        this.formVersion = formVersion;
    }

    public Integer getMaxVersion() {
        try {
            return Collections.max(getFormLinkedVersions());
        } catch (Exception e) {
            return null;
        }
    }

    public Set<Integer> getFormLinkedVersions() {
        return formLinkedVersions;
    }

    public void setFormLinkedVersions(Set<Integer> formLinkedVersions) {
        this.formLinkedVersions = formLinkedVersions;
    }

    public String getDroolsRules() {
        return droolsRules;
    }

    public void setDroolsRules(String droolsRules) {
        this.droolsRules = droolsRules;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getFormLinkedName() {
        return formLinkedName;
    }

    public void setFormLinkedName(String formLinkedName) {
        this.formLinkedName = formLinkedName;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public Long getLinkedOrganizationId() {
        return linkedOrganizationId;
    }

    public void setLinkedOrganizationId(Long linkedOrganizationId) {
        this.linkedOrganizationId = linkedOrganizationId;
    }

    @Override
    public String toString() {
        return "Rules{"
                + "name='" + formName + '\''
                + ", version=" + formLinkedVersions
                + '}';
    }
}
