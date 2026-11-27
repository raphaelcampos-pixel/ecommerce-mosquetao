package org.acme.dto;

import java.util.List;
import java.util.Set;

import org.acme.model.Perfil;

public record UsuarioResponseDTO(
        Long id,
        String login,
        String nome,
        String cpf,
        String email,
        Set<Perfil> perfis,
        List<EnderecoResponseDTO> enderecos) {
}
