package com.biit.drools.baseform.core.controllers;

/*-
 * #%L
 * Base Form Drools Engine (Core)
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

import com.biit.drools.baseform.core.exceptions.RulesNotFoundException;
import com.biit.drools.baseform.core.json.BaseFormMetadataFromJson;
import com.biit.drools.global.variables.serialization.DroolsGlobalVariablesFromJson;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.persistence.entities.GlobalVariables;
import com.biit.drools.baseform.persistence.entities.Rules;
import com.biit.drools.baseform.persistence.repositories.GlobalVariablesRepository;
import com.biit.drools.baseform.persistence.repositories.RulesRepository;
import com.biit.drools.global.variables.DroolsGlobalVariable;
import com.biit.form.entity.BaseFormMetadata;
import jakarta.ws.rs.BadRequestException;
import org.springframework.stereotype.Controller;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Controller
public class RulesController {

    private final RulesRepository rulesRepository;
    private final GlobalVariablesRepository globalVariablesRepository;

    public RulesController(RulesRepository rulesRepository, GlobalVariablesRepository globalVariablesRepository) {
        this.rulesRepository = rulesRepository;
        this.globalVariablesRepository = globalVariablesRepository;
    }

    public Rules findByNameAndVersion(String name, int version, String organization) {
        return rulesRepository.findByFormNameAndFormVersionAndOrganization(name, version, organization).orElseThrow(() ->
                new RulesNotFoundException(this.getClass(), "Rules not found for form '" + name + "' with version '" + version + "'."));
    }

    public GlobalVariables findGlobalVariablesByNameAndVersion(String name, int version) {
        return globalVariablesRepository.findByFormNameAndFormVersion(name, version).orElseThrow(() ->
                new RulesNotFoundException(this.getClass(), "Global Variables not found for form '" + name + "' with version '" + version + "'."));
    }

    public GlobalVariables save(String formName, int version, List<DroolsGlobalVariable> receivedGlobalVariables, String createdBy) {
        final Optional<GlobalVariables> storedGlobalVariables = globalVariablesRepository
                .findByFormNameAndFormVersion(formName, version);
        final GlobalVariables globalVariables;
        if (storedGlobalVariables.isPresent()) {
            globalVariables = storedGlobalVariables.get();
            globalVariables.setUpdatedBy(createdBy);
            globalVariables.setGlobalVariables(DroolsGlobalVariablesFromJson.toJson(receivedGlobalVariables));
        } else {
            globalVariables = new GlobalVariables();
            globalVariables.setFormName(formName);
            globalVariables.setFormVersion(version);
            globalVariables.setCreatedBy(createdBy);
            globalVariables.setGlobalVariables(DroolsGlobalVariablesFromJson.toJson(receivedGlobalVariables));
        }
        final GlobalVariables savedGlobalVariables = globalVariablesRepository.save(globalVariables);
        BaseFormDroolsEngineLogger.debug(this.getClass(), "Global Variables for '{}' stored on database.", savedGlobalVariables);
        return savedGlobalVariables;
    }

    public Rules save(BaseFormMetadata metadata, String createdBy) {
        final Optional<Rules> existingRule = rulesRepository.findByFormNameAndFormVersionAndOrganization(
                metadata.getFormLabel(), metadata.getFormVersion(), metadata.getFormOrganization());
        final Rules rules;
        if (existingRule.isPresent()) {
            rules = existingRule.get();
            rules.setUpdatedBy(createdBy);
            rules.setFormLinkedVersions(metadata.getLinkedVersions());
            rules.setFormLinkedName(metadata.getLinkedLabel());
            rules.setLinkedOrganization(metadata.getLinkedOrganization());
        } else {
            rules = new Rules();
            rules.setFormName(metadata.getFormLabel());
            rules.setFormVersion(metadata.getFormVersion());
            rules.setFormLinkedVersions(metadata.getLinkedVersions());
            rules.setFormLinkedName(metadata.getLinkedLabel());
            rules.setCreatedBy(createdBy);
            rules.setOrganization(metadata.getFormOrganization());
            rules.setLinkedOrganization(metadata.getLinkedOrganization());
        }
        final Rules savedRules = rulesRepository.save(rules);
        BaseFormDroolsEngineLogger.debug(this.getClass(), "Metadata for '{}' stored on database.", savedRules);
        return savedRules;
    }

    public Rules save(String formName, int version, String organization, String droolsRules, String createdBy) {
        final Optional<Rules> existingRule = rulesRepository.findByFormNameAndFormVersionAndOrganization(formName, version, organization);
        final Rules rules;
        if (existingRule.isPresent()) {
            rules = existingRule.get();
            rules.setUpdatedBy(createdBy);
            rules.setDroolsRules(droolsRules);
        } else {
            rules = new Rules();
            rules.setFormName(formName);
            rules.setFormVersion(version);
            rules.setDroolsRules(droolsRules);
            rules.setCreatedBy(createdBy);
            rules.setOrganization(organization);
        }
        final Rules savedRules = rulesRepository.save(rules);
        BaseFormDroolsEngineLogger.debug(this.getClass(), "Metadata for '{}' stored on database.", savedRules);
        return savedRules;
    }

    public Rules save(MultipartFile zipContent, String createdBy) {
        final Rules savedRules = rulesRepository.save(extractRules(zipContent, createdBy));
        BaseFormDroolsEngineLogger.debug(this.getClass(), "Rules '{}' stored on database.", savedRules);
        return savedRules;
    }

    public Rules extractRules(MultipartFile zipContent, String createdBy) {
        try {
            BaseFormMetadata metadata = null;
            String droolsRules = null;

            final ZipInputStream zipInputStream = new ZipInputStream(zipContent.getInputStream());
            ZipEntry zipEntry;
            while ((zipEntry = zipInputStream.getNextEntry()) != null) {
                if (zipEntry.getName().contains("metadata")) {
                    BaseFormDroolsEngineLogger.debug(this.getClass(), "Found metadata file '{}'.", zipEntry.getName());
                    final String content = readContents(zipInputStream);
                    metadata = BaseFormMetadataFromJson.fromJson(content);
                    zipInputStream.closeEntry();
                    continue;
                }
                if (zipEntry.getName().endsWith("drl")) {
                    BaseFormDroolsEngineLogger.debug(this.getClass(), "Found rules file '{}'.", zipEntry.getName());
                    droolsRules = readContents(zipInputStream);
                    zipInputStream.closeEntry();
                    continue;
                }
                zipInputStream.closeEntry();
            }
            zipInputStream.close();

            //Check all data is available.
            if (metadata == null || droolsRules == null) {
                throw new BadRequestException("Invalid ZIP file! Must include a metadata file and a drools file.");
            }

            //Generate Rules.
            final Rules rules = new Rules();
            rules.setFormName(metadata.getFormLabel());
            rules.setFormVersion(metadata.getFormVersion());
            rules.setFormLinkedVersions(metadata.getLinkedVersions());
            rules.setFormLinkedName(metadata.getLinkedLabel());
            rules.setFormLinkedVersions(metadata.getLinkedVersions());
            rules.setOrganization(metadata.getFormOrganization());
            rules.setLinkedOrganization(metadata.getLinkedOrganization());
            rules.setCreatedBy(createdBy);
            rules.setDroolsRules(droolsRules);
            BaseFormDroolsEngineLogger.info(this.getClass(), "Rules '{}' extracted successfully!", rules);
            return rules;
        } catch (IOException e) {
            throw new BadRequestException(e);
        }
    }

    private String readContents(InputStream inputStream) {
        return new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)).lines().collect(Collectors.joining("\n"));
    }
}
