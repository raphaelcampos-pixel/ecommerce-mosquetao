package org.acme.dto;

public record LoginResponseDTO(String token, String tipo, long expiresIn) {
}
