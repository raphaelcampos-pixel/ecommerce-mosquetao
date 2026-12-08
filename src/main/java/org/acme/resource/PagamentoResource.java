package org.acme.resource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.dto.BoletoDTO;
import org.acme.dto.CartaoDTO;
import org.acme.dto.PixDTO;
import org.acme.mapper.BoletoMapper;
import org.acme.mapper.CartaoMapper;
import org.acme.mapper.PagamentoMapper;
import org.acme.mapper.PixMapper;
import org.acme.model.Boleto;
import org.acme.model.Cartao;
import org.acme.model.Pix;
import org.acme.model.StatusPagamento;
import org.acme.service.PagamentoService;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pagamento")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PagamentoResource {

    @Inject
    PagamentoService service;

    @GET
    public Response listar() {
        return Response.ok(
                service.findAll()
                        .stream()
                        .map(PagamentoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(PagamentoMapper.toResponseDTO(service.buscarPorId(id))).build();
    }

    @GET
    @Path("/pedido/{pedidoId}")
    public Response buscarPorPedido(@PathParam("pedidoId") Long pedidoId) {
        return Response.ok(
                service.listarPorPedido(pedidoId)
                        .stream()
                        .map(PagamentoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/status")
    public Response buscarPorStatus(@QueryParam("statusPg") StatusPagamento statusPg) {
        return Response.ok(
                service.findByStatus(statusPg)
                        .stream()
                        .map(PagamentoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/codigo")
    public Response buscarPorCodigo(@QueryParam("codigoPg") String codigoPg) {
        return Response.ok(
                service.findByCodigoPg(codigoPg)
                        .stream()
                        .map(PagamentoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/valor")
    public Response buscarPorValor(@QueryParam("valor") BigDecimal valor) {
        return Response.ok(
                service.findByValor(valor)
                        .stream()
                        .map(PagamentoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/data")
    public Response buscarPorData(@QueryParam("data") LocalDateTime data) {
        return Response.ok(
                service.findByData(data)
                        .stream()
                        .map(PagamentoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @POST
    @Path("/pedido/{pedidoId}/boleto")
    @Transactional
    public Response registrarBoleto(@PathParam("pedidoId") Long pedidoId, @Valid BoletoDTO dto) {
        Boleto boleto = BoletoMapper.toEntity(dto);
        Boleto criado = service.registrarTentativa(pedidoId, boleto);
        return Response.status(Response.Status.CREATED)
                .entity(BoletoMapper.toResponseDTO(criado))
                .build();
    }

    @POST
    @Path("/pedido/{pedidoId}/pix")
    @Transactional
    public Response registrarPix(@PathParam("pedidoId") Long pedidoId, @Valid PixDTO dto) {
        Pix pix = PixMapper.toEntity(dto);
        Pix criado = service.registrarTentativa(pedidoId, pix);
        return Response.status(Response.Status.CREATED)
                .entity(PixMapper.toResponseDTO(criado))
                .build();
    }

    @POST
    @Path("/pedido/{pedidoId}/cartao")
    @Transactional
    public Response registrarCartao(@PathParam("pedidoId") Long pedidoId, @Valid CartaoDTO dto) {
        Cartao cartao = CartaoMapper.toEntity(dto);
        Cartao criado = service.registrarTentativa(pedidoId, cartao);
        return Response.status(Response.Status.CREATED)
                .entity(CartaoMapper.toResponseDTO(criado))
                .build();
    }

    @PATCH
    @Path("/{id}/status")
    @Transactional
    public Response atualizarStatus(@PathParam("id") Long id, @QueryParam("statusPg") StatusPagamento statusPg) {
        return Response.ok(PagamentoMapper.toResponseDTO(service.atualizarStatus(id, statusPg))).build();
    }
}
