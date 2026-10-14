package org.acme.dto;

import java.math.BigDecimal;

import org.acme.model.TravaSeguranca;

public record TravaSegurancaResponseDTO(
    String nome,
    Integer numeroPassos,
    Long cargaRuptura,
    Long prazoDeValidade,
    Double peso,
    BigDecimal preco

) {        
    public static TravaSegurancaResponseDTO valueOf(TravaSeguranca travaSeguranca) {
        return new TravaSegurancaResponseDTO(
            travaSeguranca.getNome(),
            travaSeguranca.getNumeroPassos(),
            travaSeguranca.getCargaRuptura(),
            travaSeguranca.getPrazoDeValidade(),
            travaSeguranca.getPeso(),
            travaSeguranca.getPreco()
        );
    }
}
