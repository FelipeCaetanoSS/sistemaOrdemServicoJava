package com.os.infrastructure.web.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI sistemaOrdemServicoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Ordem de Servico API")
                        .description("API REST para gerenciamento de ordens de servico de manutencao de equipamentos.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Sistema Ordem de Servico"))
                        .license(new License()
                                .name("Uso academico")));
    }
}
