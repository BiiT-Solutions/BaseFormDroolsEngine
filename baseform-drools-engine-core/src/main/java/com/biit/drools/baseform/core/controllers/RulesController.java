package com.biit.drools.baseform.core.controllers;

import com.biit.drools.baseform.core.exceptions.RulesNotFoundException;
import com.biit.drools.baseform.core.json.BaseFormMetadataFromJson;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.persistence.entities.Rules;
import com.biit.drools.baseform.persistence.repositories.RulesRepository;
import com.biit.form.entity.BaseFormMetadata;
import jakarta.ws.rs.BadRequestException;
import org.springframework.stereotype.Controller;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Controller
public class RulesController {

    private final RulesRepository rulesRepository;

    public RulesController(RulesRepository rulesRepository) {
        this.rulesRepository = rulesRepository;
    }

    public Rules findByNameAndVersion(String name, int version) {
        return rulesRepository.findByNameAndVersionIn(name, version).orElseThrow(() ->
                new RulesNotFoundException(this.getClass(), "Rules not found for form '" + name + "' with version '" + version + "'."));
    }

    public void save(MultipartFile zipContent, String createdBy) {
        final Rules rules = extractRules(zipContent, createdBy);
        rulesRepository.save(rules);
        BaseFormDroolsEngineLogger.debug(this.getClass(), "Rules '{}' stored on database.", rules);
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
            rules.setFormVersions(metadata.getLinkedVersions());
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
