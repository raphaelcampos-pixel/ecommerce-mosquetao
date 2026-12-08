package org.acme.resource;

import org.acme.dto.CartaoDTO;
import org.acme.mapper.CartaoMapper;
import org.acme.model.StatusPagamento;
import org.acme.service.CartaoService;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/cartao")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CartaoResource {

    @Inject
    CartaoService service;

    @GET
    public Response listar() {
        return Response.ok(
                service.findAll()
                        .stream()
                        .map(CartaoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(CartaoMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET
    @Path("/marca")
    public Response buscarPorMarca(@QueryParam("marca") String marca) {
        return Response.ok(
                service.findByMarca(marca)
                        .stream()
                        .map(CartaoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/parcelas")
    public Response buscarPorQtdParcelas(@QueryParam("qtdParcelas") Integer qtdParcelas) {
        return Response.ok(
                service.findByQtdParcelas(qtdParcelas)
                        .stream()
                        .map(CartaoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/status")
    public Response buscarPorStatusPagamento(@QueryParam("statusPg") StatusPagamento statusPg) {
        return Response.ok(
                service.findByStatusPg(statusPg)
                        .stream()
                        .map(CartaoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/pedido/{pedidoId}")
    public Response buscarPorPedido(@PathParam("pedidoId") Long pedidoId) {
        return Response.ok(
                service.findByPedido(pedidoId)
                        .stream()
                        .map(CartaoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid CartaoDTO dto) {
        service.update(id, CartaoMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }
}
