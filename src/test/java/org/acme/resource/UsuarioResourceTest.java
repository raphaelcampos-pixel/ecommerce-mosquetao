package org.acme.resource;

import static org.acme.resource.ResourceTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.acme.dto.EnderecoDTO;
import org.acme.dto.UsuarioComPerfilDTO;
import org.acme.dto.UsuarioResponseDTO;
import org.acme.model.Perfil;
import org.acme.model.Usuario;
import org.acme.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.BadRequestException;

class UsuarioResourceTest {

    private final ServiceStub stub = new ServiceStub();
    private final UsuarioResource resource = new UsuarioResource();

    @BeforeEach
    void setUp() {
        resource.service = stub.as(UsuarioService.class);
    }

    @Test
    void shouldCreateUsuarioWithProfileFromPath() {
        stub.returns("create", usuario(Perfil.ADMIN));

        var response = resource.inserirComPerfil("ADMIN", dto(List.of()));

        assertEquals(201, response.getStatus());
        assertInstanceOf(UsuarioResponseDTO.class, response.getEntity());

        Usuario enviado = (Usuario) stub.argumentsFor("create")[0];
        assertEquals("joao", enviado.getLogin());
        assertEquals("senha123", enviado.getSenha());
        assertEquals(Set.of(Perfil.ADMIN), enviado.getPerfis());
    }

    @Test
    void shouldAcceptProfileByNameLabelOrId() {
        for (String valor : List.of("TECNICO", "Tecnico", "2")) {
            stub.returns("create", usuario(Perfil.TECNICO));

            var response = resource.inserirComPerfil(valor, dto(List.of()));

            assertEquals(201, response.getStatus());
            Usuario enviado = (Usuario) stub.argumentsFor("create")[0];
            assertEquals(Set.of(Perfil.TECNICO), enviado.getPerfis());
        }
    }

    @Test
    void shouldMapEnderecosFromDto() {
        stub.returns("create", usuario(Perfil.BASICO));
        EnderecoDTO endereco = new EnderecoDTO("77000000", "Rua A", null, null, "Centro", null);

        resource.inserirComPerfil("BASICO", dto(List.of(endereco)));

        Usuario enviado = (Usuario) stub.argumentsFor("create")[0];
        assertEquals(1, enviado.getEnderecos().size());
        assertEquals("77000000", enviado.getEnderecos().get(0).getCep());
    }

    @Test
    void shouldRejectUnknownProfile() {
        assertThrows(BadRequestException.class, () -> resource.inserirComPerfil("GERENTE", dto(List.of())));
        assertNull(stub.argumentsFor("create"));
    }

    @Test
    void shouldPropagateFailuresFromService() {
        var failure = new IllegalStateException("create failed");
        stub.fails("create", failure);

        assertServiceFailure(() -> resource.inserirComPerfil("BASICO", dto(List.of())), failure);
    }

    private static UsuarioComPerfilDTO dto(List<EnderecoDTO> enderecos) {
        return new UsuarioComPerfilDTO("joao", "senha123", "Joao", "12345678901", "joao@exemplo.com", enderecos);
    }

    private static Usuario usuario(Perfil perfil) {
        Usuario usuario = new Usuario();
        usuario.setId(7L);
        usuario.setLogin("joao");
        usuario.setNome("Joao");
        usuario.setCpf("12345678901");
        usuario.setEmail("joao@exemplo.com");
        usuario.setPerfis(new HashSet<>(Set.of(perfil)));
        return usuario;
    }
}
