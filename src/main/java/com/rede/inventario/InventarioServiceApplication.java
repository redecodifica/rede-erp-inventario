package com.rede.inventario;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * REDE ERP Cloud - Inventario Service
 * 
 * Microservicio de Gestión de Inventario de nivel Enterprise
 * Compatible con CoreHub, Ventas y Facturación SUNAT
 * 
 * @author GRUPO REDE IT & WEB SOLUTIONS E.I.R.L.
 * @version 1.0.0 - Noviembre 2025
 */
@SpringBootApplication
@EnableFeignClients
@EnableJpaAuditing
public class InventarioServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventarioServiceApplication.class, args);
        System.out.println("\n╔════════════════════════════════════════════════════════╗");
        System.out.println("║   🏢 REDE ERP Cloud - Inventario Service INICIADO    ║");
        System.out.println("║   📦 Multi-almacén | Lotes | Control de Stock         ║");
        System.out.println("║   🌐 Servidor: http://localhost:8081/api/inventario  ║");
        System.out.println("║   📚 Swagger UI: http://localhost:8081/swagger-ui.html║");
        System.out.println("╚════════════════════════════════════════════════════════╝\n");
    }
}
