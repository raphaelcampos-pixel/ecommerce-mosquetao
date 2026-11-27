package org.acme.mapper;

import org.acme.dto.EnderecoDTO;
import org.acme.dto.EnderecoResponseDTO;
import org.acme.model.Endereco;
import org.acme.model.Usuario;

public class EnderecoMapper {

    public static Endereco toEntity(EnderecoDTO dto) {
        if (dto == null) {
            return null;
        }

        Endereco endereco = new Endereco();
        endereco.setCep(dto.cep());
        endereco.setLogradouro(dto.logradouro());
        endereco.setComplemento(dto.complemento());
        endereco.setUnidade(dto.unidade());
        endereco.setBairro(dto.bairro());

        if (dto.usuarioId() != null) {
            Usuario usuario = new Usuario();
            usuario.setId(dto.usuarioId());
            endereco.setUsuario(usuario);
        }

        return endereco;
    }

    public static EnderecoResponseDTO toResponseDTO(Endereco endereco) {
        if (endereco == null) {
            return null;
        }

        return new EnderecoResponseDTO(
                endereco.getId(),
                endereco.getCep(),
                endereco.getLogradouro(),
                endereco.getComplemento(),
                endereco.getUnidade(),
                endereco.getBairro(),
                endereco.getUsuario() != null ? endereco.getUsuario().getId() : null,
                endereco.getUsuario() != null ? endereco.getUsuario().getNome() : null);
    }
}
