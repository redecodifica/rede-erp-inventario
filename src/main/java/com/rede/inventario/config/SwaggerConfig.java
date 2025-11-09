package com.rede.inventario.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de Swagger/OpenAPI
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI inventarioOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("REDE ERP Cloud - Inventario Service API")
                        .version("1.0.0")
                        .description("""
                                API REST del Módulo de Inventario de nivel Enterprise
                                
                                **Características:**
                                - Multi-almacén con ubicaciones físicas
                                - Control de lotes y fechas de vencimiento
                                - Múltiples unidades de medida
                                - Listas de precios por cliente/canal
                                - Kardex con métodos de costeo (PEPS, Promedio)
                                - Stock mínimo/máximo con alertas
                                - Productos con variantes
                                - Códigos de barras múltiples
                                - Reservas de stock
                                """)
                        .contact(new Contact()
                                .name("GRUPO REDE IT & WEB SOLUTIONS E.I.R.L.")
                                .email("soporte@rede.pe")
                                .url("https://rede.pe"))
                        .license(new License()
                                .name("Propietario")
                                .url("https://rede.pe/licencia")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8081/api/inventario")
                                .description("Servidor de Desarrollo"),
                        new Server()
                                .url("https://api.rede.pe/inventario")
                                .description("Servidor de Producción")
                ))
                .addSecurityItem(new SecurityRequirement().addList("Bearer JWT"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("Bearer JWT", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT generado por CoreHub Service")));
    }
}
