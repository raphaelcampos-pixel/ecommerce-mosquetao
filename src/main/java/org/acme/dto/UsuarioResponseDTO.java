package org.acme.dto;

import org.acme.model.Usuario;

public record UsuarioResponseDTO(
    String login,
    String senha,
    String nome, 
    String cpf,
    String email
) {
    public static UsuarioResponseDTO valueOf(Usuario usuario){
        return new UsuarioResponseDTO(
            usuario.getLogin(),
            usuario.getSenha(),
            usuario.getNome(),
            usuario.getCpf(),
            usuario.getEmail()
        );
    }
}
