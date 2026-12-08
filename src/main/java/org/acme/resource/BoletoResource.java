package org.acme.resource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.dto.BoletoDTO;
import org.acme.mapper.BoletoMapper;
import org.acme.model.StatusPagamento;
import org.acme.service.BoletoService;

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

@Path("/boleto")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BoletoResource {

    @Inject
    BoletoService service;

    @GET
    public Response listar() {
        return Response.ok(
                service.findAll()
                        .stream()
                        .map(BoletoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(BoletoMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET
    @Path("/codigo")
    public Response buscarPorCodigo(@QueryParam("codigoPg") String codigoPg) {
        return Response.ok(
                service.findByCodigoPg(codigoPg)
                        .stream()
                        .map(BoletoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/codigoBarras")
    public Response buscarPorCodigoBarras(@QueryParam("codigoBarras") String codigoBarras) {
        return Response.ok(
                service.findByCodigoBarras(codigoBarras)
                        .stream()
                        .map(BoletoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/valor")
    public Response buscarPorValor(@QueryParam("valor") BigDecimal valor) {
        return Response.ok(
                service.findByValor(valor)
                        .stream()
                        .map(BoletoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/data")
    public Response buscarPorData(@QueryParam("data") LocalDateTime data) {
        return Response.ok(
                service.findByData(data)
                        .stream()
                        .map(BoletoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/status")
    public Response buscarPorStatusPagamento(@QueryParam("statusPg") StatusPagamento statusPg) {
        return Response.ok(
                service.findByStatusPg(statusPg)
                        .stream()
                        .map(BoletoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/pedido/{pedidoId}")
    public Response buscarPorPedido(@PathParam("pedidoId") Long pedidoId) {
        return Response.ok(
                service.findByPedido(pedidoId)
                        .stream()
                        .map(BoletoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid BoletoDTO dto) {
        service.update(id, BoletoMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }
}
