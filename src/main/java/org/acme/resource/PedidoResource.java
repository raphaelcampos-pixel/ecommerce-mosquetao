package org.acme.resource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.dto.PedidoDTO;
import org.acme.mapper.PedidoMapper;
import org.acme.model.Pedido;
import org.acme.model.StatusPagamento;
import org.acme.service.PedidoService;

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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pedido")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PedidoResource {

    @Inject 
    PedidoService service;

    // @GET 
    // public Response listar(){
    //     return Response.ok(
    //         service.findAll()
    //         .stream()
    //         .map(PedidoMapper::toResponseDTO)
    //         .toList()).build();
    // }

    // @GET 
    // @Path("/{id}")
    // public Response buscarPorId(@PathParam("id") Long id){
    //     return Response.ok(PedidoResponseDTO.valueOf(service.findById(id))).build();
    // }

    // @GET 
    // @Path("/pedido/codigoPed")
    // public Response buscarPorCodigoPed(@QueryParam("codigoPed") String codigoPed){
    //     return Response.ok(
    //         service.findByCodigoPed(codigoPed)
    //         .stream()
    //         .map(PedidoMapper::toResponseDTO)
    //         .toList()).build();
    // }

    // @GET
    // @Path("/pedido/qtdTotal")
    // public Response buscarPorQtdTotal(@QueryParam("qtdTotal") Integer qtdTotal){
    //     return Response.ok(
    //         service.findByQtdTotal(qtdTotal)
    //         .stream()
    //         .map(PedidoMapper::toResponseDTO)
    //         .toList()).build();
    // }

    // @GET 
    // @Path("/pedido/precoTotal")
    // public Response buscarPorPrecoTotal(@QueryParam("precoTotal") BigDecimal precoTotal){
    //     return Response.ok(
    //         service.findByPrecoTotal(precoTotal)
    //         .stream()
    //         .map(PedidoMapper::toResponseDTO)
    //         .toList()).build();
    // }

    // @GET 
    // @Path("/pedido/frete")
    // public Response buscarPorFrete(@QueryParam("frete") Double frete){
    //     return Response.ok(
    //         service.findByFrete(frete)
    //         .stream()
    //         .map(PedidoMapper::toResponseDTO)
    //         .toList()).build();
    // }

    // @GET 
    // @Path("/pedido/porcentagemFrete")
    // public Response buscarPorPorcentagemFrete(@QueryParam("porcentagemFrete") Integer porcentagemFrete){
    //     return Response.ok(
    //         service.findByPorcentagemFrete(porcentagemFrete)
    //         .stream()
    //         .map(PedidoMapper::toResponseDTO)
    //         .toList()).build();
    // }

    // @GET 
    // @Path("/pedido/codigoPg")
    // public Response buscarPorCodigoPg(@QueryParam("codigoPg") String codigoPg){
    //     return Response.ok(
    //         service.findByCodigoPg(codigoPg)
    //         .stream()
    //         .map(PedidoMapper::toResponseDTO)
    //         .toList()).build();
    // }

    // @GET 
    // @Path("/pedido/valor")
    // public Response buscarPorValor(@QueryParam("valor") BigDecimal valor){
    //     return Response.ok(
    //         service.findByValor(valor)
    //         .stream()
    //         .map(PedidoMapper::toResponseDTO)
    //         .toList()).build();
    // }

    // @GET 
    // @Path("/pedido/data")
    // public Response buscarPorValor(@QueryParam("data") LocalDateTime data){
    //     return Response.ok(
    //         service.findByData(data)
    //         .stream()
    //         .map(PedidoMapper::toResponseDTO)
    //         .toList()).build();
    // }

    // @GET 
    // @Path("/pedido/statusPg")
    // public Response buscarPorStatusPagamento(@QueryParam("statusPg") StatusPagamento statusPg){
    //     return Response.ok(
    //         service.findByStatusPg(statusPg)
    //         .stream()
    //         .map(PedidoMapper::toResponseDTO)
    //         .toList()).build();
    // }
    
    // @POST
    // @Transactional 
    // public Response inserir(@Valid PedidoDTO dto){
    //     Pedido pedido = toEntity(dto);

    //     service.create(pedido);

    //     return Response.status(Response.Status.CREATED).entity(PedidoResponseDTO.valueOf(pedido)).build();
    // }

    @PUT
    @Path("/{id}")
    @Transactional 
    public Response atualizar(@PathParam("id") Long id, @Valid PedidoDTO dto){
        service.update(id, PedidoMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE 
    @Path("/{id}")
    @Transactional 
    public void deletar(@PathParam("id") Long id){
        service.delete(id);
    }
}
