package org.acme.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroCompletoDTO(
        @NotBlank @Size(max = 20) String login,
        @NotBlank @Size(min = 8, max = 72) String senha,
        @NotBlank @Size(max = 50) String nome,
        @NotBlank @Pattern(regexp = "[0-9]{11}") String cpf,
        @NotBlank @Email @Size(max = 254) String email,
        @NotEmpty List<@NotNull @Valid EnderecoDTO> enderecos) {

    public CadastroDTO dadosDaConta() {
        return new CadastroDTO(login, senha, nome, cpf, email);
    }
}
