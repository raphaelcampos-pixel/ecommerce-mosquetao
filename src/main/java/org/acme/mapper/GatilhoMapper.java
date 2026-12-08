package org.acme.mapper;

import org.acme.dto.GatilhoDTO;
import org.acme.dto.GatilhoResponseDTO;
import org.acme.model.Gatilho;

public class GatilhoMapper {

    public static Gatilho toEntity(GatilhoDTO dto) {
        if (dto == null)
            return null;

        Gatilho gatilho = new Gatilho();
        gatilho.setNome(dto.nome());
        gatilho.setEspessuraGatilho(dto.espessuraGatilho());
        gatilho.setTipoAbertura(dto.tipoAbertura());
        gatilho.setCargaRuptura(dto.cargaDeRuptura());
        gatilho.setPrazoDeValidade(dto.prazoDeValidade());
        gatilho.setPeso(dto.peso());
        gatilho.setPreco(dto.preco());

        return gatilho;
    }

    public static GatilhoResponseDTO toResponseDTO(Gatilho gatilho) {
        if (gatilho == null)
            return null;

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
