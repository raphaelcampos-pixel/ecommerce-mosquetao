package org.acme.dto;

import java.math.BigDecimal;

import org.acme.model.Formato;

public record FormatoResponseDTO(
    Long id,
    String nome,
    String geometria,
    Long cargaRuptura,
    Long prazoDeValidade,
    Double peso,
    BigDecimal preco

) {
    public static FormatoResponseDTO valueOf(Formato formato) {
        if (formato == null) {
            return null;
        }
        return new FormatoResponseDTO(
            formato.getId(),
            formato.getNome(),
            formato.getGeometria(),
            formato.getCargaRuptura(),
            formato.getPrazoDeValidade(),
            formato.getPeso(),
            formato.getPreco()
        );
    }
}
