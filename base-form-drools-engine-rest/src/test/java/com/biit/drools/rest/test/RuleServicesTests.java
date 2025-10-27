package com.biit.drools.rest.test;

/*-
 * #%L
 * Base Form Drools Engine (Rest)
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

import com.biit.drools.baseform.persistence.entities.GlobalVariables;
import com.biit.drools.global.variables.DroolsGlobalVariable;
import com.biit.drools.global.variables.serialization.DroolsGlobalVariablesFromJson;
import com.biit.drools.global.variables.type.DroolsGlobalVariableFormat;
import com.biit.form.entity.BaseFormMetadata;
import com.biit.form.exceptions.CharacterNotAllowedException;
import com.biit.form.exceptions.ElementIsReadOnly;
import com.biit.form.exceptions.NotValidChildException;
import com.biit.form.result.CategoryResult;
import com.biit.form.result.FormResult;
import com.biit.form.result.QuestionWithValueResult;
import com.biit.persistence.entity.exceptions.FieldTooLongException;
import com.biit.server.security.model.AuthRequest;
import com.biit.usermanager.client.providers.AuthenticatedUserProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.util.ResourceUtils;
import org.springframework.web.context.WebApplicationContext;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@Test(groups = "ruleServices")
@SpringBootTest
public class RuleServicesTests extends AbstractTestNGSpringContextTests {

    private final static String USER_NAME = "user";
    private final static String USER_PASSWORD = "password";

    private static final String FORM_GLOBAL_VARIABLES_PATH = "forms/Sum/Sum_globalVariables_v1.json";
    private static final String FORM_METADATA_PATH = "forms/Sum/Sum_metadata_v1.json";
    private static final String FORM_METADATA_RULES_PATH = "forms/Sum/Sum_v1.drl";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private AuthenticatedUserProvider authenticatedUserProvider;

    @Autowired
    private ObjectMapper objectMapper;

    private File zipFile;

    private MockMvc mockMvc;

    private String jwtToken;

    private <T> String toJson(T object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }

    private <T> T fromJson(String payload, Class<T> clazz) throws IOException {
        return objectMapper.readValue(payload, clazz);
    }


    private void addFile(ZipOutputStream zipOut, String resource) throws IOException {
        File fileToZip = ResourceUtils.getFile("classpath:" + resource);
        FileInputStream fis = new FileInputStream(fileToZip);
        ZipEntry zipEntry = new ZipEntry(fileToZip.getName());
        zipOut.putNextEntry(zipEntry);

        byte[] bytes = new byte[1024];
        int length;
        while ((length = fis.read(bytes)) >= 0) {
            zipOut.write(bytes, 0, length);
        }

        fis.close();
    }

    //1+3
    private FormResult createSumFormResult() throws NotValidChildException, ElementIsReadOnly, CharacterNotAllowedException, FieldTooLongException {
        FormResult formResult = new FormResult();
        formResult.setLabel("Sum");
        formResult.setVersion(1);
        formResult.setOrganization("The Organization");
        CategoryResult categoryResult = new CategoryResult();
        categoryResult.setName("sumatory");
        formResult.addChild(categoryResult);
        QuestionWithValueResult firstQuestion = new QuestionWithValueResult();
        firstQuestion.setName("first");
        firstQuestion.addQuestionValues("1");
        categoryResult.addChild(firstQuestion);
        QuestionWithValueResult secondQuestion = new QuestionWithValueResult();
        secondQuestion.setName("second");
        secondQuestion.addQuestionValues("3");
        categoryResult.addChild(secondQuestion);
        return formResult;
    }

    //2*3
    private FormResult createMultFormResult() throws NotValidChildException, ElementIsReadOnly, CharacterNotAllowedException, FieldTooLongException {
        FormResult formResult = new FormResult();
        formResult.setLabel("Mult");
        formResult.setVersion(1);
        formResult.setOrganization("The Organization");
        CategoryResult categoryResult = new CategoryResult();
        categoryResult.setName("multiplication");
        formResult.addChild(categoryResult);
        QuestionWithValueResult firstQuestion = new QuestionWithValueResult();
        firstQuestion.setName("first");
        firstQuestion.addQuestionValues("2");
        categoryResult.addChild(firstQuestion);
        QuestionWithValueResult secondQuestion = new QuestionWithValueResult();
        secondQuestion.setName("second");
        secondQuestion.addQuestionValues("3");
        categoryResult.addChild(secondQuestion);
        return formResult;
    }

    @BeforeClass
    public void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @BeforeClass(dependsOnMethods = "setUp")
    public void addUser() {
        //Create the admin user
        authenticatedUserProvider.createUser(USER_NAME, USER_NAME, USER_PASSWORD);
    }

    @BeforeClass
    public void createZip() throws IOException {
        zipFile = File.createTempFile("forms/Sum", ".zip", new File(System.getProperty("java.io.tmpdir")));
        zipFile.deleteOnExit();

        FileOutputStream fos = new FileOutputStream(zipFile);
        ZipOutputStream zipOut = new ZipOutputStream(fos);

        addFile(zipOut, FORM_GLOBAL_VARIABLES_PATH);
        addFile(zipOut, FORM_METADATA_PATH);
        addFile(zipOut, FORM_METADATA_RULES_PATH);

        zipOut.close();
        fos.close();
    }

    @BeforeClass(dependsOnMethods = "addUser")
    public void setAuthentication() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUsername(USER_NAME);
        request.setPassword(USER_PASSWORD);

        MvcResult createResult = this.mockMvc
                .perform(post("/auth/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.header().exists(HttpHeaders.AUTHORIZATION))
                .andReturn();

        jwtToken = createResult.getResponse().getHeader(HttpHeaders.AUTHORIZATION);
        Assert.assertNotNull(jwtToken);
    }

    @Test
    public void deployZip() throws Exception {
        Assert.assertNotNull(zipFile);
        try (FileInputStream fis = new FileInputStream(zipFile)) {
            MockMultipartFile multipartFile = new MockMultipartFile("zip", this.zipFile.getName(), MediaType.APPLICATION_OCTET_STREAM_VALUE,
                    fis.readAllBytes());

            mockMvc.perform(MockMvcRequestBuilders.multipart("/rules/forms/zip")
                            .file(multipartFile)
                            .accept(MediaType.APPLICATION_JSON)
                            .contentType(MediaType.MULTIPART_FORM_DATA)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                            .with(csrf()))
                    .andExpect(MockMvcResultMatchers.status().isCreated());
        }
    }

    @Test(dependsOnMethods = "deployZip")
    public void executeSummation() throws Exception {
        MvcResult createResult = this.mockMvc
                .perform(post("/drools/form/result")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(createSumFormResult()))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isAccepted())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        final List<String> results = Arrays.asList(objectMapper.readValue(response, String[].class));
        Assert.assertTrue(results.get(0).contains("<Total><![CDATA[4.0]]></Total>"));
    }

    @Test
    public void deployRulesAndMetadata() throws Exception {
        final String baseFormMetadataAsJson = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("forms/Mult/Mult_metadata_v1.json").toURI())));

        mockMvc.perform(post("/rules/forms/metadata")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(baseFormMetadataAsJson)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andReturn();

        final BaseFormMetadata baseFormMetadata = fromJson(baseFormMetadataAsJson, BaseFormMetadata.class);

        final String droolsRules = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("forms/Mult/Mult_v1.drl").toURI())));

        mockMvc.perform(post("/rules/forms/" + baseFormMetadata.getFormLabel()
                        + "/versions/" + baseFormMetadata.getFormVersion() + "/organizations/" + baseFormMetadata.getFormOrganization() + "/drools")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(droolsRules)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andReturn();

        final String globalVariables = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("forms/Mult/Mult_globalVariables_v1.json").toURI())));

        mockMvc.perform(post("/rules/forms/" + baseFormMetadata.getFormLabel()
                        + "/versions/" + baseFormMetadata.getFormVersion() + "/global-variables")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(globalVariables)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andReturn();
    }

    @Test(dependsOnMethods = "deployRulesAndMetadata")
    public void executeMultiplication() throws Exception {
        MvcResult createResult = this.mockMvc
                .perform(post("/drools/form/result")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(createMultFormResult()))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isAccepted())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        Assert.assertTrue(response.contains("<Total><![CDATA[6.0]]></Total>"));
    }

    @Test(dependsOnMethods = "deployRulesAndMetadata")
    public void getStoredGlobalVariables() throws Exception {
        final String baseFormMetadataAsJson = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("forms/Mult/Mult_metadata_v1.json").toURI())));
        final BaseFormMetadata baseFormMetadata = fromJson(baseFormMetadataAsJson, BaseFormMetadata.class);

        MvcResult createResult = this.mockMvc
                .perform(get("/rules/forms/" + baseFormMetadata.getFormLabel()
                        + "/versions/" + baseFormMetadata.getFormVersion() + "/global-variables")
                        .accept(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        final GlobalVariables globalVariables = objectMapper.readValue(response, GlobalVariables.class);
        final List<DroolsGlobalVariable> globalVariablesFromJson = DroolsGlobalVariablesFromJson.fromJson(globalVariables.getGlobalVariables());
        Assert.assertEquals(globalVariablesFromJson.size(), 4);
        Assert.assertEquals(globalVariablesFromJson.get(0).getName(), "IVA");
        Assert.assertEquals(globalVariablesFromJson.get(0).getDroolsVariableFormat(), DroolsGlobalVariableFormat.NUMBER);
        Assert.assertEquals(globalVariablesFromJson.get(0).getGenericVariableData().get(0).getValue(), 19.0);
        Assert.assertEquals(globalVariablesFromJson.get(0).getGenericVariableData().get(1).getValue(), 21.0);
        Assert.assertEquals(globalVariablesFromJson.get(1).getName(), "TestText");
        Assert.assertEquals(globalVariablesFromJson.get(1).getDroolsVariableFormat(), DroolsGlobalVariableFormat.TEXT);
        Assert.assertEquals(globalVariablesFromJson.get(1).getGenericVariableData().get(0).getValue(), "Hello");

        Assert.assertEquals(globalVariablesFromJson.get(3).getName(), "TestDate");
        Assert.assertEquals(globalVariablesFromJson.get(3).getDroolsVariableFormat(), DroolsGlobalVariableFormat.DATE);
    }
}
