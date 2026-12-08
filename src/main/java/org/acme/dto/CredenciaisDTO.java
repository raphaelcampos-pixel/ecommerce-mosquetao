package org.acme.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CredenciaisDTO(
        @NotBlank @Size(max = 20) String login,
        @NotBlank @Size(max = 72) String senha) {
}
