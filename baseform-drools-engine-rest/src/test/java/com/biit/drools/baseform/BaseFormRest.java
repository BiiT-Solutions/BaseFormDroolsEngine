package com.biit.drools.baseform;

import com.biit.drools.baseform.webservice.BaseFormDroolsEngineRestAuthenticationFilter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.util.Base64Utils;
import org.springframework.web.context.WebApplicationContext;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ExtendWith(MockitoExtension.class)
@Test(groups = "baseFormRest")
public class BaseFormRest extends AbstractTestNGSpringContextTests {
    private final static String HTTP_USER = "webservices@biit-solutions.com";
    private final static String HTTP_PASSWORD = "asd123";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BaseFormDroolsEngineRestAuthenticationFilter springSecurityFilterChain;

    private MockMvc mockMvc;

    @BeforeClass
    public void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
              //  .addFilters(springSecurityFilterChain)
                .build();
    }

    private <T> String toJson(T object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }

    private <T> T fromJson(String payload, Class<T> clazz) throws IOException {
        return objectMapper.readValue(payload, clazz);
    }

    @Test
    public void checkPublicRestService() throws Exception {
        //Info services are opened in rest-server library
        mockMvc.perform(get("/health-check")
                .header(HttpHeaders.AUTHORIZATION,
                        "Basic " + Base64Utils.encodeToString((HTTP_USER + ":" + HTTP_PASSWORD).getBytes())))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    public void sendBaseFormWithCredentialsOldEndpoint() throws Exception {
        final String baseFormAsJson = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("FormResult.json").toURI())));
        mockMvc.perform(post("/rest/droolsEngineService")
                .header(HttpHeaders.AUTHORIZATION,
                        "Basic " + Base64Utils.encodeToString((HTTP_USER + ":" + HTTP_PASSWORD).getBytes()))
                .contentType(MediaType.TEXT_PLAIN)
                .content(baseFormAsJson))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(content().string(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                        .getResource("FormResultAnswer.xml").toURI())))))
                .andReturn();
    }

    @Test
    public void sendBaseFormPlainWithCredentials() throws Exception {
        final String baseFormAsJson = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("FormResult.json").toURI())));
        mockMvc.perform(post("/api/v2/drools/form/result/plain")
                .header(HttpHeaders.AUTHORIZATION,
                        "Basic " + Base64Utils.encodeToString((HTTP_USER + ":" + HTTP_PASSWORD).getBytes()))
                .contentType(MediaType.TEXT_PLAIN)
                .content(baseFormAsJson))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(content().string(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                        .getResource("FormResultAnswer.xml").toURI())))))
                .andReturn();
    }

    @Test
    public void sendBaseFormWithCredentials() throws Exception {
        final String baseFormAsJson = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("FormResult.json").toURI())));
        mockMvc.perform(post("/api/v2/drools/form/result")
                .header(HttpHeaders.AUTHORIZATION,
                        "Basic " + Base64Utils.encodeToString((HTTP_USER + ":" + HTTP_PASSWORD).getBytes()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(baseFormAsJson))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(content().string(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                        .getResource("FormResultAnswer.xml").toURI())))))
                .andReturn();
    }

    @Test
    public void sendSubmittedFormWithCredentials() throws Exception {
        final String submittedForm = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("SubmittedForm.json").toURI())));
        mockMvc.perform(post("/api/v2/drools/form/submitted")
                .header(HttpHeaders.AUTHORIZATION,
                        "Basic " + Base64Utils.encodeToString((HTTP_USER + ":" + HTTP_PASSWORD).getBytes()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(submittedForm))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(content().string(new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                        .getResource("SubmittedFormAnswer.xml").toURI())))))
                .andReturn();
    }

    @Test
    public void sendBaseFormWithoutCredentials() throws Exception {
        final String baseFormAsJson = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader()
                .getResource("FormResult.json").toURI())));
        mockMvc.perform(post("/api/v2/drools/form/result")
                .contentType(MediaType.APPLICATION_JSON)
                .content(baseFormAsJson))
                .andExpect(status().isUnauthorized());
    }


}
