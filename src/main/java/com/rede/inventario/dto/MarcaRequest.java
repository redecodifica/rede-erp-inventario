package com.rede.inventario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO: Marca (Request)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarcaRequest {

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 20, message = "El código no puede tener más de 20 caracteres")
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede tener más de 100 caracteres")
    private String nombre;

    private String descripcion;

    @Size(max = 3, message = "El código de país debe tener 3 caracteres (ISO 3166-1)")
    private String paisOrigen; // ISO 3166-1 alpha-3 (PER, USA, CHN)

    private Boolean activo;
}
