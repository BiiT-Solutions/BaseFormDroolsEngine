package com.biit.drools.baseform;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@SecurityScheme(name = "basicUserAndPassword", scheme = "basic", type = SecuritySchemeType.HTTP, in = SecuritySchemeIn.HEADER)
public class SwaggerConfiguration {
    private static final String SWAGGER_GROUP = "baseform-drools-public";
    private static final String SWAGGER_TITLE = "Baseform Drools";
    private static final String SWAGGER_DESCRIPTION = "Baseform Drools Swagger";
    private static final String SWAGGER_README = SWAGGER_TITLE + " Readme";
    private static final String SWAGGER_URL = "https://git.biit-solutions.com/BiiT/BaseFormDroolsEngine";
    private static final String SWAGGER_DEFAULT_VERSION = "Dev";
    private static final String[] PACKAGES_TO_SCAN = new String[]{"com.biit.form.entity", "com.biit.drools"};

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group(SWAGGER_GROUP)
                .packagesToScan(PACKAGES_TO_SCAN)
                .pathsToMatch("/**")
                .build();
    }

    @Bean
    public OpenAPI factManagerAPI() {
        return new OpenAPI()
                .info(new Info().title(SWAGGER_TITLE)
                        .description(SWAGGER_DESCRIPTION)
                        .version(SwaggerConfiguration.class.getPackage().getImplementationVersion() != null ?
                                SwaggerConfiguration.class.getPackage().getImplementationVersion() : SWAGGER_DEFAULT_VERSION))
                .externalDocs(new ExternalDocumentation()
                        .description(SWAGGER_README)
                        .url(SWAGGER_URL));
    }

}
