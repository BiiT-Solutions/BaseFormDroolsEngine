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

import com.biit.server.security.model.AuthRequest;
import com.biit.usermanager.client.providers.AuthenticatedUserProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ExtendWith(MockitoExtension.class)
@Test(groups = "baseFormRest")
public class BaseFormRestTests extends AbstractTestNGSpringContextTests {
    private final static String USER_NAME = "user";
    private final static String USER_PASSWORD = "password";

    private final static String JWT_SALT = "4567";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthenticatedUserProvider authenticatedUserProvider;

    @Autowired
    private AuthenticationManager authenticationManager;

    private MockMvc mockMvc;

    private String jwtToken;

    private <T> String toJson(T object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }

    private <T> T fromJson(String payload, Class<T> clazz) throws IOException {
        return objectMapper.readValue(payload, clazz);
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

    @Test
    public void checkAuthentication() {
        //Check the admin user
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(USER_NAME, JWT_SALT + USER_PASSWORD));
    }

    @Test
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
    public void checkPublicRestService() throws Exception {
        //Info services are opened in rest-server library
        mockMvc.perform(get("/info/health-check")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test(dependsOnMethods = "setAuthentication")
    public void sendBaseFormWithCredentialsOldEndpoint() throws Exception {
        final String baseFormAsJson = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("FormResult.json").toURI())));
        mockMvc.perform(post("/rest/droolsEngineService/all")
                        .header(HttpHeaders.AUTHORIZATION,
                                "Bearer " + jwtToken)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(baseFormAsJson).with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(content().string(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                        .getResource("FormResultAnswer.txt").toURI())))))
                .andReturn();
    }

    @Test(dependsOnMethods = "setAuthentication")
    public void sendBaseFormPlainWithCredentials() throws Exception {
        final String baseFormAsJson = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("FormResult.json").toURI())));
        mockMvc.perform(post("/drools/form/result/plain")
                        .header(HttpHeaders.AUTHORIZATION,
                                "Bearer " + jwtToken)
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(baseFormAsJson)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(content().string(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                        .getResource("FormResultAnswer.txt").toURI()))).trim()))
                .andReturn();
    }

    @Test(dependsOnMethods = "setAuthentication")
    public void sendBaseFormWithCredentials() throws Exception {
        final String baseFormAsJson = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("FormResult.json").toURI())));
        mockMvc.perform(post("/drools/form/result")
                        .header(HttpHeaders.AUTHORIZATION,
                                "Bearer " + jwtToken)
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(baseFormAsJson)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isAccepted())
                .andExpect(content().string(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                        .getResource("FormResultAnswer.txt").toURI())))))
                .andReturn();
    }

    @Test(dependsOnMethods = "setAuthentication")
    public void sendSubmittedFormWithCredentials() throws Exception {
        final String submittedForm = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("SubmittedForm.json").toURI())));
        mockMvc.perform(post("/drools/form/submitted")
                        .header(HttpHeaders.AUTHORIZATION,
                                "Bearer " + jwtToken)
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submittedForm)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(content().string(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                        .getResource("SubmittedFormAnswer.txt").toURI())))))
                .andReturn();
    }

    @Test
    public void sendBaseFormWithoutCredentials() throws Exception {
        final String baseFormAsJson = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("FormResult.json").toURI())));
        mockMvc.perform(post("/drools/form/result")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(baseFormAsJson))
                .andExpect(status().isUnauthorized());
    }


}
