package com.gastromatch.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/**
 * Documentação da API no Swagger (springdoc). Só fica ligada no profile dev:
 * http://localhost:8080/swagger-ui.html
 *
 * As rotas que exigem login têm o cadeado "bearerAuth": clique em "Authorize" e cole o
 * accessToken devolvido por POST /auth/login (sem a palavra "Bearer").
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "GastroMatch API",
        version = "v1",
        description = "Receitas, chefs, nutricionistas e restaurantes. Erros seguem { status, mensagem, erros }."))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "accessToken de POST /auth/login (vale 15 minutos)")
public class OpenApiConfig {
}
