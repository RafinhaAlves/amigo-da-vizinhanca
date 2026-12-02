package com.amigodavizinhanca.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Amigo da Vizinhança API")
                        .version("v1.0.0")
                        .description("""
                            API REST para o sistema **Amigo da Vizinhança** -
                            Gerenciamento de ocorrências urbanas (iluminação, pavimentação, coleta de lixo).

                            ## Funcionalidades Principais
                            * **Moradores**: Cadastro, login e gestão de perfil
                            * **Categorias**: Classificação de ocorrências
                            * **Ocorrências**: CRUD completo, filtros, paginação, finalização
                            * **Equipes de Manutenção**: Gestão de equipes e atribuições
                            * **Atendimentos**: Histórico de atendimentos por ocorrência/equipe

                            ## Regras de Negócio
                            * Ao atribuir equipe a uma ocorrência PENDENTE, status muda para EM_ANDAMENTO
                            * Não é possível alterar status de ocorrências CONCLUIDO ou CANCELADO
                            * Finalização requer descrição da solução
                            * Equipes inativas não podem receber atribuições
                            """)
                        .contact(new Contact()
                                .name("Equipe Amigo da Vizinhança")
                                .email("suporte@amigodavizinhanca.com")
                                .url("https://github.com/amigodavizinhanca"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Servidor de Desenvolvimento Local"),
                        new Server()
                                .url("https://api.amigodavizinhanca.com")
                                .description("Servidor de Produção")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT obtido via /v1/moradores/login")))
                .tags(List.of(
                        new io.swagger.v3.oas.models.tags.Tag()
                                .name("Moradores")
                                .description("Gestão de moradores: cadastro, login, perfil"),
                        new io.swagger.v3.oas.models.tags.Tag()
                                .name("Categorias")
                                .description("Gestão de categorias de ocorrências"),
                        new io.swagger.v3.oas.models.tags.Tag()
                                .name("Ocorrências")
                                .description("Gestão de ocorrências urbanas"),
                        new io.swagger.v3.oas.models.tags.Tag()
                                .name("Equipes")
                                .description("Gestão de equipes de manutenção"),
                        new io.swagger.v3.oas.models.tags.Tag()
                                .name("Atendimentos")
                                .description("Histórico de atendimentos de manutenção")));
    }
}