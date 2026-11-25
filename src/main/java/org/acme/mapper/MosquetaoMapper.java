package org.acme.mapper;

import org.acme.dto.MosquetaoDTO;
import org.acme.dto.MosquetaoResponseDTO;
import org.acme.model.Mosquetao;

public class MosquetaoMapper {

    public static Mosquetao toEntity(MosquetaoDTO dto) {
        if (dto == null)
            return null;

        Mosquetao mosquetao = new Mosquetao();
        mosquetao.setNome(dto.nome());
        mosquetao.setPreco(dto.preco());
        mosquetao.setFormato(FormatoMapper.toEntity(dto.formato()));
        mosquetao.setTravaSeguranca(TravaSegurancaMapper.toEntity(dto.travaSeguranca()));
        mosquetao.setGatilho(GatilhoMapper.toEntity(dto.gatilho()));
        mosquetao.setMarca(MarcaMapper.toEntity(dto.marca()));
        mosquetao.setNorma(NormaMapper.toEntity(dto.norma()));
        mosquetao.setFornecedor(FornecedorMapper.toEntity(dto.fornecedor()));
        mosquetao.setMaterial(dto.material());
        mosquetao.setModalidade(dto.modalidade());

        return mosquetao;
    }

    public static MosquetaoResponseDTO toResponseDTO(Mosquetao mosquetao) {
        if (mosquetao == null)
            return null;

        return new MosquetaoResponseDTO(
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
                mosquetao.getModalidade()
        );
    }
}
