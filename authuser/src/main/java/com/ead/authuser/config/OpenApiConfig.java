package com.ead.authuser.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI authuserOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Authuser API")
                        .description("Endpoints de gerenciamento de usuários, autenticação e associação a cursos")
                        .version("v1")
                        .contact(new Contact().name("EAD").email("support@example.com"))
                        .license(new License().name("Apache 2.0").url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .externalDocs(new ExternalDocumentation()
                        .description("Documentação do projeto")
                        .url("https://localhost:8761"));
    }
}
