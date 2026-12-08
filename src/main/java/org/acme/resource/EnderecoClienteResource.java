package org.acme.resource;

import java.net.URI;
import java.util.List;

import org.acme.dto.EnderecoDTO;
import org.acme.dto.EnderecoResponseDTO;
import org.acme.mapper.EnderecoMapper;
import org.acme.model.Usuario;
import org.acme.service.EnderecoService;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/conta/enderecos")
@RolesAllowed({ "BASICO", "TECNICO", "ADMIN" })
@AuditarCrud
@Tag(name = "Endereços do cliente")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class EnderecoClienteResource {

    @Inject
    IdentidadeJwt identidade;

    @Inject
    EnderecoService enderecos;

    @GET
    public List<EnderecoResponseDTO> listar() {
        return enderecos.findByUsuarioId(identidade.usuarioId()).stream()
                .map(EnderecoMapper::toResponseDTO).toList();
    }

    @GET
    @Path("/{id}")
    public EnderecoResponseDTO consultar(@PathParam("id") @Positive Long id) {
        var endereco = enderecos.findById(id);
        if (!identidade.usuarioId().equals(endereco.getUsuario().getId())) {
            throw new NotFoundException("Endereco nao encontrado.");
        }
        return EnderecoMapper.toResponseDTO(endereco);
    }

    @POST
    public Response cadastrar(@NotNull @Valid EnderecoDTO dto) {
        var endereco = EnderecoMapper.toEntity(dto);
        Usuario usuario = new Usuario();
        usuario.setId(identidade.usuarioId());
        endereco.setUsuario(usuario);
        var criado = enderecos.create(endereco);
        return Response.created(URI.create("/conta/enderecos/" + criado.getId()))
                .entity(EnderecoMapper.toResponseDTO(criado)).build();
    }
}
