package org.acme.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroDTO(
        @NotBlank @Size(max = 20) String login,
        @NotBlank @Size(min = 8, max = 72) String senha,
        @NotBlank @Size(max = 50) String nome,
        @NotBlank @Pattern(regexp = "[0-9]{11}") String cpf,
        @NotBlank @Email @Size(max = 254) String email) {
}
