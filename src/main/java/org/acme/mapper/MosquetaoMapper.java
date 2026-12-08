package org.acme.mapper;

import org.acme.dto.MosquetaoDTO;
import org.acme.dto.MosquetaoResponseDTO;
import org.acme.dto.MosquetaoVitrineDTO;
import org.acme.model.Formato;
import org.acme.model.Fornecedor;
import org.acme.model.Gatilho;
import org.acme.model.Marca;
import org.acme.model.Mosquetao;
import org.acme.model.Norma;
import org.acme.model.TravaSeguranca;

public class MosquetaoMapper {

    public static MosquetaoVitrineDTO toVitrineDTO(Mosquetao produto) {
        return new MosquetaoVitrineDTO(produto.getId(), produto.getNome(), produto.getPreco(),
                produto.getMarca() == null ? null : produto.getMarca().getNome(),
                produto.getNorma() == null ? null : produto.getNorma().getCodigo(),
                produto.getFormato() == null ? null : produto.getFormato().getNome(),
                produto.getTravaSeguranca() == null ? null : produto.getTravaSeguranca().getNome(),
                produto.getGatilho() == null ? null : produto.getGatilho().getNome(),
                produto.getMaterial(), produto.getModalidade());
    }

    public static Mosquetao toEntity(MosquetaoDTO dto) {
        if (dto == null)
            return null;

        Mosquetao mosquetao = new Mosquetao();
        mosquetao.setNome(dto.nome());
        mosquetao.setPreco(dto.preco());
        mosquetao.setFormato(dto.formatoId() != null
                ? formatoComId(dto.formatoId())
                : FormatoMapper.toEntity(dto.formato()));
        mosquetao.setTravaSeguranca(dto.travaSegurancaId() != null
                ? travaSegurancaComId(dto.travaSegurancaId())
                : TravaSegurancaMapper.toEntity(dto.travaSeguranca()));
        mosquetao.setGatilho(dto.gatilhoId() != null
                ? gatilhoComId(dto.gatilhoId())
                : GatilhoMapper.toEntity(dto.gatilho()));
        mosquetao.setMarca(dto.marcaId() != null
                ? marcaComId(dto.marcaId())
                : MarcaMapper.toEntity(dto.marca()));
        mosquetao.setNorma(dto.normaId() != null
                ? normaComId(dto.normaId())
                : NormaMapper.toEntity(dto.norma()));
        mosquetao.setFornecedor(dto.fornecedorId() != null
                ? fornecedorComId(dto.fornecedorId())
                : FornecedorMapper.toEntity(dto.fornecedor()));
        mosquetao.setMaterial(dto.material());
        mosquetao.setModalidade(dto.modalidade());

        return mosquetao;
    }

    public static MosquetaoResponseDTO toResponseDTO(Mosquetao mosquetao) {
        if (mosquetao == null)
            return null;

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
                mosquetao.getModalidade()
        );
    }

    private static Formato formatoComId(Long id) {
        Formato formato = new Formato();
        formato.setId(id);
        return formato;
    }

    private static TravaSeguranca travaSegurancaComId(Long id) {
        TravaSeguranca travaSeguranca = new TravaSeguranca();
        travaSeguranca.setId(id);
        return travaSeguranca;
    }

    private static Gatilho gatilhoComId(Long id) {
        Gatilho gatilho = new Gatilho();
        gatilho.setId(id);
        return gatilho;
    }

    private static Marca marcaComId(Long id) {
        Marca marca = new Marca();
        marca.setId(id);
        return marca;
    }

    private static Norma normaComId(Long id) {
        Norma norma = new Norma();
        norma.setId(id);
        return norma;
    }

    private static Fornecedor fornecedorComId(Long id) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(id);
        return fornecedor;
    }
}
