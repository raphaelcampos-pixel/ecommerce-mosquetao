package org.acme.dto;

import java.math.BigDecimal;

import org.acme.model.Material;
import org.acme.model.Modalidade;
import org.acme.model.Mosquetao;

public record MosquetaoResponseDTO(
        String nome,
        BigDecimal preco,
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
        String fornecedor,
        Material material,
        Modalidade modalidade) {

    public static MosquetaoResponseDTO valueOf(Mosquetao mosquetao) {
        return new MosquetaoResponseDTO(
                mosquetao.getNome(),
                mosquetao.getPreco(),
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
                mosquetao.getFornecedor().getNome(),
                mosquetao.getMaterial(),
                mosquetao.getModalidade());
    }
}
