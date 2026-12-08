package org.acme.resource;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;

import org.acme.dto.TravaSegurancaDTO;
import org.acme.mapper.TravaSegurancaMapper;
import org.acme.model.TravaSeguranca;
import org.acme.service.TravaSegurancaService;

import java.net.URI;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;

@Path("/trava-seguranca")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TravaSegurancaResource {

    @Inject
    TravaSegurancaService service;

    @GET
    public Response listar() {
        return Response.ok(
            service.findAll()
            .stream()
            .map(TravaSegurancaMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(TravaSegurancaMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET
    @Path("/trava-seguranca/nome")
    public Response buscarPorNome(@QueryParam("nomeTravaSeguranca") String nome) {
        return Response.ok(
            service.findByNome(nome)
            .stream()
            .map(TravaSegurancaMapper::toResponseDTO)
            .toList()).build();
    }

    @GET 
    @Path ("/trava-seguranca/numeroPassos")
    public Response buscarPorNumeroPassos(@QueryParam("numeroPassos") Integer numeroPassos) {
        return Response.ok(
            service.findByNumeroPassos(numeroPassos)
            .stream()
            .map(TravaSegurancaMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/trava-seguranca/cargaDeRuptura")
    public Response buscarPorCargaDeRuptura(@PathParam("cargaDeRuptura") Long cargaDeRuptura) {
        return Response.ok(
            service.findByCargaDeRuptura(cargaDeRuptura)
            .stream()
            .map(TravaSegurancaMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/trava-seguranca/prazoDeValidade")
    public Response buscarPorPrazoDeValidade(@PathParam("prazoDeValidade") Long prazoDeValidade) {
        return Response.ok(
            service.findByPrazoDeValidade(prazoDeValidade)
            .stream()
            .map(TravaSegurancaMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/trava-seguranca/peso")
    public Response buscarPorPeso(@PathParam("peso") Double peso) {
        return Response.ok(
            service.findByPeso(peso)
            .stream()
            .map(TravaSegurancaMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/trava-seguranca/preco")
    public Response buscarPorPreco(@PathParam("preco") BigDecimal preco) {
        return Response.ok(
            service.findByPreco(preco)
            .stream()
            .map(TravaSegurancaMapper::toResponseDTO)
            .toList()).build();
    }

    @POST
    @Transactional
    public Response inserir(
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid TravaSegurancaDTO dto) {
        TravaSeguranca travaSeguranca = TravaSegurancaMapper.toEntity(dto);

        service.create(travaSeguranca);

        return Response.created(URI.create("/trava-seguranca/" + travaSeguranca.getId()))
                .entity(TravaSegurancaMapper.toResponseDTO(travaSeguranca)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id,
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid TravaSegurancaDTO dto) {
        service.update(id, TravaSegurancaMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }
}
