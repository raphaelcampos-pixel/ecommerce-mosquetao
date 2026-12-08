package org.acme.dto;

import java.math.BigDecimal;

import org.acme.model.Material;
import org.acme.model.Modalidade;

public record MosquetaoVitrineDTO(
        Long id, String nome, BigDecimal preco, String marca, String norma,
        String formato, String travaSeguranca, String gatilho, Material material, Modalidade modalidade) {
}
