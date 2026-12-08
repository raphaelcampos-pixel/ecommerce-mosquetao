package org.acme.mapper;

import org.acme.dto.TravaSegurancaDTO;
import org.acme.dto.TravaSegurancaResponseDTO;
import org.acme.model.TravaSeguranca;

public class TravaSegurancaMapper {

    public static TravaSeguranca toEntity(TravaSegurancaDTO dto) {
        if (dto == null)
            return null;

        TravaSeguranca travaSeguranca = new TravaSeguranca();
        travaSeguranca.setNome(dto.nome());
        travaSeguranca.setNumeroPassos(dto.numeroPassos());
        travaSeguranca.setCargaRuptura(dto.cargaDeRuptura());
        travaSeguranca.setPrazoDeValidade(dto.prazoDeValidade());
        travaSeguranca.setPeso(dto.peso());
        travaSeguranca.setPreco(dto.preco());

        return travaSeguranca;
    }

    public static TravaSegurancaResponseDTO toResponseDTO(TravaSeguranca travaSeguranca) {
        if (travaSeguranca == null)
            return null;

        return new TravaSegurancaResponseDTO(
                travaSeguranca.getId(),
                travaSeguranca.getNome(),
                travaSeguranca.getNumeroPassos(),
                travaSeguranca.getCargaRuptura(),
                travaSeguranca.getPrazoDeValidade(),
                travaSeguranca.getPeso(),
                travaSeguranca.getPreco()
        );
    }
}
