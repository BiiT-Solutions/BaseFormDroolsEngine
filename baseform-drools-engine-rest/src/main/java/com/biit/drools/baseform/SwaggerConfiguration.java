package com.biit.drools.baseform;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfiguration {
    private static final String SWAGGER_TITLE = "Baseform Drools";
    private static final String SWAGGER_DESCRIPTION = "Baseform Drools Swagger";

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("baseform-drools-public")
                .pathsToMatch("/**")
                .build();
    }

    @Bean
    public OpenAPI factManagerAPI() {
        return new OpenAPI()
                .info(new Info().title(SWAGGER_TITLE)
                        .description(SWAGGER_DESCRIPTION)
                        .version(SwaggerConfiguration.class.getPackage().getImplementationVersion() != null ?
                                SwaggerConfiguration.class.getPackage().getImplementationVersion() : "Dev"))
                .externalDocs(new ExternalDocumentation()
                        .description(SWAGGER_TITLE + " Readme")
                        .url("https://git.biit-solutions.com/BiiT/BaseFormDroolsEngine"));
    }

}
