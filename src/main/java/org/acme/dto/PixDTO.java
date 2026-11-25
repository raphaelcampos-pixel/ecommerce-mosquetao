package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.model.StatusPagamento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PixDTO(
    @NotBlank (message = "A chave deve ser informada.")
    @Size (max = 30, message = "O campo 'chave' deve ter no maximo 30 caracteres")
    String chave,

    @NotBlank (message = "O qrCode deve ser informado.")
    String qrCode,

    @NotNull (message = "O codigo deve ser informado.")
    @Size (max = 20, message = "O campo 'codigo' deve ter no maximo 20 caracteres.")
    String codigoPg,

    @NotNull (message = "O valor deve ser informado.")
    BigDecimal valor,

    @NotNull (message = "A dataPg deve ser informada.")
    @Size (max = 8, message = "O campo 'dataPg' deve ter no maximo 8 caracteres.")
    LocalDateTime data,

    @NotNull (message = "O statusPg deve ser informado.")
    StatusPagamento statusPg
) {
    
}
