package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.model.StatusPagamento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BoletoDTO(
    @NotNull (message = "O codigo deve ser informado.")
    @Size (max = 20, message = "O campo 'codigo' deve ter no maximo 20 caracteres.")
    String codigo,

    @NotBlank (message = "O codigoBarras deve ser informado.")
    @Size (max = 20, message = "O campo 'codigoBarras' deve ter no maximo 20 caracteres.")
    String codigoBarras,

    @NotNull (message = "O valor deve ser informado.")
    BigDecimal valor,

    @NotNull (message = "A dataPg deve ser informada.")
    @Size (max = 8, message = "O campo 'dataPg' deve ter no maximo 8 caracteres.")
    LocalDateTime data,

    @NotNull (message = "O statusPg deve ser informado.")
    StatusPagamento statusPg
) {
    
}
