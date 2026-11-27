package org.acme.mapper;

import java.util.HashSet;

import org.acme.dto.EnderecoDTO;
import org.acme.dto.UsuarioDTO;
import org.acme.dto.UsuarioResponseDTO;
import org.acme.model.Usuario;

public class UsuarioMapper {

    public static Usuario toEntity(UsuarioDTO dto) {
        if (dto == null) {
            return null;
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(dto.login());
        usuario.setSenha(dto.senha());
        usuario.setNome(dto.nome());
        usuario.setCpf(dto.cpf());
        usuario.setEmail(dto.email());

        if (dto.perfis() != null) {
            usuario.setPerfis(new HashSet<>(dto.perfis()));
        }

        if (dto.enderecos() != null) {
            for (EnderecoDTO enderecoDTO : dto.enderecos()) {
                usuario.adicionarEndereco(EnderecoMapper.toEntity(enderecoDTO));
            }
        }

        return usuario;
    }

    public static UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        if (usuario == null) {
            return null;
        }

        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getNome(),
                usuario.getCpf(),
                usuario.getEmail(),
                new HashSet<>(usuario.getPerfis()),
                usuario.getEnderecos().stream().map(EnderecoMapper::toResponseDTO).toList());
    }
}
