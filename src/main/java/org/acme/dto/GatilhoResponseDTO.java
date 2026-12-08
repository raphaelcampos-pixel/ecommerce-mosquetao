package org.acme.dto;

import java.math.BigDecimal;

import org.acme.model.Gatilho;

public record GatilhoResponseDTO(
        Long id,
        String nome,
        Double espessuraGatilho,
        String tipoAbertura,
        Long cargaRuptura,
        Long prazoDeValidade,
        Double peso,
        BigDecimal preco
) {
    public static GatilhoResponseDTO valueOf(Gatilho gatilho) {
        if (gatilho == null) {
            return null;
        }
        return new GatilhoResponseDTO(
            gatilho.getId(),
            gatilho.getNome(),
            gatilho.getEspessuraGatilho(),
            gatilho.getTipoAbertura(),
            gatilho.getCargaRuptura(),
            gatilho.getPrazoDeValidade(),
            gatilho.getPeso(),
            gatilho.getPreco()
        );
    }
}
