package org.acme.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

class EnumsJsonTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void shouldReadEnumFromObjectNameLabelAndId() throws Exception {
        assertEquals(Material.ACO, mapper.readValue("{\"id\":2,\"label\":\"Aco\"}", Material.class));
        assertEquals(Material.ACO, mapper.readValue("\"ACO\"", Material.class));
        assertEquals(Material.ACO, mapper.readValue("\"Aco\"", Material.class));
        assertEquals(Material.ACO, mapper.readValue("2", Material.class));

        assertEquals(Modalidade.RAPEL, mapper.readValue("{\"id\":3}", Modalidade.class));
        assertEquals(Modalidade.RAPEL, mapper.readValue("\"Rapel\"", Modalidade.class));

        assertEquals(Perfil.ADMIN, mapper.readValue("{\"id\":3,\"label\":\"Administrador\"}", Perfil.class));
        assertEquals(Perfil.ADMIN, mapper.readValue("\"ADMIN\"", Perfil.class));

        assertEquals(StatusPagamento.PENDENTE,
                mapper.readValue("{\"id\":3,\"label\":\"Pendente\"}", StatusPagamento.class));
        assertEquals(StatusPagamento.PENDENTE, mapper.readValue("\"Pendente\"", StatusPagamento.class));
    }
}
