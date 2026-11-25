package org.acme.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioDTO(
    @NotBlank (message = "O login deve ser informado.")
    @Size (max = 20, message = "O campo 'login' deve ter no maximo 20 caracteres.")
    String login,

    @NotBlank (message = "A senha deve ser informada.")
    @Size (max = 10, message = "O campo 'senha' deve ter no maximo 10 caracteres.")
    String senha,

    @NotBlank (message = "O nome deve ser informado.")
    @Size (max = 20, message = "O campo 'nome' deve ter no maximo 20 caracteres.")
    String nome,

    @NotBlank (message = "O cpf deve ser informado.")
    @Size (min = 11, max = 11, message = "O campo 'cpf' e fixo em 11 caracteres.")
    String cpf,

    @NotBlank (message = "O email deve ser informado.")
    @Size (min = 12, message = "o campo 'email' deve ter no minimo 12 caracteres.")
    String email
) {
    
}
