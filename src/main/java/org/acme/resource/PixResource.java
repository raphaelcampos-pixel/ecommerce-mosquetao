package org.acme.resource;

import org.acme.dto.PixDTO;
import org.acme.mapper.PixMapper;
import org.acme.model.StatusPagamento;
import org.acme.service.PixService;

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

@Path("/pix")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PixResource {

    @Inject
    PixService service;

    @GET
    public Response listar() {
        return Response.ok(
                service.findAll()
                        .stream()
                        .map(PixMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(PixMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET
    @Path("/chave")
    public Response buscarPorChave(@QueryParam("chave") String chave) {
        return Response.ok(
                service.findByChave(chave)
                        .stream()
                        .map(PixMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/status")
    public Response buscarPorStatusPagamento(@QueryParam("statusPg") StatusPagamento statusPg) {
        return Response.ok(
                service.findByStatusPg(statusPg)
                        .stream()
                        .map(PixMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/pedido/{pedidoId}")
    public Response buscarPorPedido(@PathParam("pedidoId") Long pedidoId) {
        return Response.ok(
                service.findByPedido(pedidoId)
                        .stream()
                        .map(PixMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid PixDTO dto) {
        service.update(id, PixMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }
}
