package org.acme.dto;

import java.math.BigDecimal;
import org.acme.model.Gatilho;

public record GatilhoResponseDTO(
        String nome,
        Double espessuraGatilho,
        String tipoAbertura,
        Long cargaRuptura,
        Long prazoDeValidade,
        Double peso,
        BigDecimal preco
) {
    public static GatilhoResponseDTO valueOf(Gatilho gatilho) {
        return new GatilhoResponseDTO(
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
