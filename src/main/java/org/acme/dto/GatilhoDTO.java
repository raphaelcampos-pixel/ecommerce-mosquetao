package org.acme.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GatilhoDTO(
    @NotBlank(message = "O nome deve ser informado.")
    @Size(max = 20, message = "O campo 'nome' deve ter no maximo 20 caracteres.")
    String nome,
    
    @NotBlank (message = "A espessuraGatilho deve ser informada.")
    @Size(max = 4, message = "O campo 'espessuraGatilho' deve ter no maximo 4 caracteres.")
    Double espessuraGatilho,

    @NotBlank(message = "O tipoAbertura deve ser informado.")
    @Size(max = 20, message = "O campo 'tipoAbertura' deve ter no maximo 20 caracteres.")
    String tipoAbertura,

    @NotBlank(message = "A cargaDeRuptura deve ser informada.") 
    @Size(max = 5, message = "O campo 'cargaDeRuptura' deve ter no maximo 5 caracteres.") 
    Long cargaDeRuptura,

    @NotBlank(message = "O prazoDeValidade deve ser informado.") 
    @Size(max = 8, message = "O campo 'prazoDeValidade' deve ter no maximo 8 caracteres.")
    Long prazoDeValidade,

    @NotBlank(message = "O peso deve ser informado.") 
    @Size(max = 4, message = "O campo 'peso' deve ter no maximo 4 caracteres.")
    Double peso,

    @NotBlank(message = "O preco deve ser informado.") 
    @Size(max = 5, message = "O campo 'preco' deve ter no maximo 5 caracteres.")
    BigDecimal preco

) {
    
}
