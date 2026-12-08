package org.acme.resource;

import org.acme.dto.ItemPedidoDTO;
import org.acme.mapper.ItemPedidoMapper;
import org.acme.model.ItemPedido;
import org.acme.service.ItemPedidoService;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/itempedido")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ItemPedidoResource {

    @Inject
    ItemPedidoService service;

    @GET
    public Response listar() {
        return Response.ok(
                service.findAll()
                        .stream()
                        .map(ItemPedidoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(ItemPedidoMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET
    @Path("/pedido/{pedidoId}")
    public Response buscarPorPedido(@PathParam("pedidoId") Long pedidoId) {
        return Response.ok(
                service.findByPedido(pedidoId)
                        .stream()
                        .map(ItemPedidoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @POST
    @Transactional
    public Response inserir(@Valid ItemPedidoDTO dto) {
        ItemPedido item = ItemPedidoMapper.toEntity(dto);
        ItemPedido criado = service.create(item);
        return Response.status(Response.Status.CREATED)
                .entity(ItemPedidoMapper.toResponseDTO(criado))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid ItemPedidoDTO dto) {
        service.update(id, ItemPedidoMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }
}
