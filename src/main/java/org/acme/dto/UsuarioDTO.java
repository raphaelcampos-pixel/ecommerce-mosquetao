package org.acme.dto;

import java.util.List;
import java.util.Set;

import org.acme.model.Perfil;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioDTO(
        @NotBlank(message = "O login deve ser informado.")
        @Size(max = 20, message = "O campo 'login' deve ter no maximo 20 caracteres.")
        String login,

        @NotBlank(message = "A senha deve ser informada.")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
        String senha,

        @NotBlank(message = "O nome deve ser informado.")
        @Size(max = 50, message = "O campo 'nome' deve ter no maximo 50 caracteres.")
        String nome,

        @NotBlank(message = "O cpf deve ser informado.")
        @Size(min = 11, max = 11, message = "O campo 'cpf' deve ter exatamente 11 caracteres.")
        String cpf,

        @NotBlank(message = "O email deve ser informado.")
        @Email(message = "O email informado e invalido.")
        String email,

        @NotEmpty(message = "Informe ao menos um perfil.")
        Set<Perfil> perfis,

        List<@NotNull @Valid EnderecoDTO> enderecos) {
}
