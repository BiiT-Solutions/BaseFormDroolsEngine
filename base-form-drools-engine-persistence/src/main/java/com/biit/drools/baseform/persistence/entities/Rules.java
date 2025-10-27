package com.biit.drools.baseform.persistence.entities;

/*-
 * #%L
 * Base Form Drools Engine (Persistence)
 * %%
 * Copyright (C) 2022 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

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
                @Index(name = "ind_organization", columnList = "organization"),
                @Index(name = "ind_linked_name", columnList = "form_linked_name"),
                @Index(name = "ind_linked_organization", columnList = "linked_organization"),
        })
public class Rules extends Element<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "form_name")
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

    @Column(name = "organization")
    private String organization;

    @Column(name = "linked_organization")
    private String linkedOrganization;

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

    @Override
    public String getCreatedBy() {
        return createdBy;
    }

    @Override
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public String getUpdatedBy() {
        return updatedBy;
    }

    @Override
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getFormLinkedName() {
        return formLinkedName;
    }

    public void setFormLinkedName(String formLinkedName) {
        this.formLinkedName = formLinkedName;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getLinkedOrganization() {
        return linkedOrganization;
    }

    public void setLinkedOrganization(String linkedOrganization) {
        this.linkedOrganization = linkedOrganization;
    }

    @Override
    public String toString() {
        return "Rules{"
                + "name='" + formName + '\''
                + ", version=" + formLinkedVersions
                + '}';
    }
}
