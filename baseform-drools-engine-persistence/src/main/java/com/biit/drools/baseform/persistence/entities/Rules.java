package com.biit.drools.baseform.persistence.entities;

import com.biit.server.persistence.entities.Element;
import jakarta.persistence.Cacheable;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Lob;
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
@Table(name = "rules")
public class Rules extends Element {

    @Column(name = "name")
    private String formName;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "rules_linked_versions")
    @Fetch(value = FetchMode.SUBSELECT)
    private Set<Integer> formVersions = null;

    @Column(name = "created_by")
    private String createdBy;

    @Lob
    @Column(name = "drools_rules", columnDefinition = "CLOB")
    private String droolsRules;

    public String getFormName() {
        return formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
    }

    public Integer getMaxVersion() {
        try {
            return Collections.max(getFormVersions());
        } catch (Exception e) {
            return null;
        }
    }

    public Set<Integer> getFormVersions() {
        return formVersions;
    }

    public void setFormVersions(Set<Integer> formVersions) {
        this.formVersions = formVersions;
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

    @Override
    public String toString() {
        return "Rules{"
                + "name='" + formName + '\''
                + ", version=" + formVersions
                + '}';
    }
}
