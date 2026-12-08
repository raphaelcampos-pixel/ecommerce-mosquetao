package org.acme.resource;

import java.net.URI;
import java.util.List;

import org.acme.dto.CompraDTO;
import org.acme.dto.PedidoResponseDTO;
import org.acme.dto.TentativaPagamentoDTO;
import org.acme.mapper.PagamentoMapper;
import org.acme.mapper.PedidoMapper;
import org.acme.service.ComprasClienteService;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/conta/pedidos")
@RolesAllowed({ "BASICO", "TECNICO", "ADMIN" })
@AuditarCrud
@Tag(name = "Compras")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PedidoClienteResource {

    @Inject
    IdentidadeJwt identidade;

    @Inject
    ComprasClienteService compras;

    @POST
    public Response comprar(@NotNull @Valid CompraDTO dto) {
        var pedido = compras.comprar(identidade.usuarioId(), dto);
        return Response.created(URI.create("/conta/pedidos/" + pedido.getId()))
                .entity(PedidoMapper.toResponseDTO(pedido)).build();
    }

    @GET
    public List<PedidoResponseDTO> historico() {
        return compras.historico(identidade.usuarioId()).stream().map(PedidoMapper::toResponseDTO).toList();
    }

    @GET
    @Path("/{id}")
    public PedidoResponseDTO consultar(@PathParam("id") @Positive Long id) {
        return PedidoMapper.toResponseDTO(compras.consultar(identidade.usuarioId(), id));
    }

    @POST
    @Path("/{id}/pagamento")
    public Response registrarTentativa(
            @PathParam("id") @Positive Long id, @NotNull @Valid TentativaPagamentoDTO dto) {
        var pagamento = compras.registrarTentativa(identidade.usuarioId(), id, dto);
        return Response.status(Response.Status.CREATED).entity(PagamentoMapper.toResponseDTO(pagamento)).build();
    }
}
