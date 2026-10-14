package org.acme.dto;

import org.acme.model.Mosquetao;

public record MosquetaoResponseDTO(
        String nome,
        Long formatoId,
        String formato,
        Long travaSegurancaId,
        String travaSeguranca,
        Long gatilhoId,
        String gatilho,
        Long marcaId,
        String marca,
        Long normaId,
        String norma,
        Long fornecedorId,
        String fornecedor) {

    public static MosquetaoResponseDTO valueOf(Mosquetao mosquetao) {
        return new MosquetaoResponseDTO(
                mosquetao.getNome(),
                mosquetao.getFormato().getId(),
                mosquetao.getFormato().getNome(),
                mosquetao.getTravaSeguranca().getId(),
                mosquetao.getTravaSeguranca().getNome(),
                mosquetao.getGatilho().getId(),
                mosquetao.getGatilho().getNome(),
                mosquetao.getMarca().getId(),
                mosquetao.getMarca().getNome(),
                mosquetao.getNorma().getId(),
                mosquetao.getNorma().getCodigo(),
                mosquetao.getFornecedor().getId(),
                mosquetao.getFornecedor().getNome());
    }
}
