package org.acme.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilClienteDTO(
        @NotBlank @Size(max = 20) String login,
        @NotBlank @Size(max = 50) String nome,
        @NotBlank @Email @Size(max = 254) String email) {
}
