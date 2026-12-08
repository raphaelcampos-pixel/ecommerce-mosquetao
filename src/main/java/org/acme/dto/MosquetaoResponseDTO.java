package org.acme.dto;

import java.math.BigDecimal;

import org.acme.model.Material;
import org.acme.model.Modalidade;
import org.acme.model.Mosquetao;

public record MosquetaoResponseDTO(
        Long id,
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
        if (mosquetao == null) {
            return null;
        }
        return new MosquetaoResponseDTO(
                mosquetao.getId(),
                mosquetao.getNome(),
                mosquetao.getPreco(),
                mosquetao.getFormato() != null ? mosquetao.getFormato().getId() : null,
                mosquetao.getFormato() != null ? mosquetao.getFormato().getNome() : null,
                mosquetao.getTravaSeguranca() != null ? mosquetao.getTravaSeguranca().getId() : null,
                mosquetao.getTravaSeguranca() != null ? mosquetao.getTravaSeguranca().getNome() : null,
                mosquetao.getGatilho() != null ? mosquetao.getGatilho().getId() : null,
                mosquetao.getGatilho() != null ? mosquetao.getGatilho().getNome() : null,
                mosquetao.getMarca() != null ? mosquetao.getMarca().getId() : null,
                mosquetao.getMarca() != null ? mosquetao.getMarca().getNome() : null,
                mosquetao.getNorma() != null ? mosquetao.getNorma().getId() : null,
                mosquetao.getNorma() != null ? mosquetao.getNorma().getCodigo() : null,
                mosquetao.getFornecedor() != null ? mosquetao.getFornecedor().getId() : null,
                mosquetao.getFornecedor() != null ? mosquetao.getFornecedor().getNome() : null,
                mosquetao.getMaterial(),
                mosquetao.getModalidade());
    }
}
