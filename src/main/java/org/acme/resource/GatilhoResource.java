package org.acme.resource;

import java.math.BigDecimal;

import org.acme.dto.GatilhoDTO;
import org.acme.mapper.GatilhoMapper;
import org.acme.model.Gatilho;
import org.acme.service.GatilhoService;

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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/gatilho")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GatilhoResource {

    @Inject
    GatilhoService service;

    @GET
    public Response listar() {
        return Response.ok(
            service.findAll()
            .stream()
            .map(GatilhoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(GatilhoMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET
    @Path("/gatilho/nome")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        return Response.ok(
            service.findByNome(nome)
            .stream()
            .map(GatilhoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET 
    @Path ("/gatilho/espessuraGatilho")
    public Response buscarPorEspessuraGatilho(@QueryParam("espessuraGatilho") Double espessuraGatilho) {
        return Response.ok(
            service.findByEspessuraGatilho(espessuraGatilho)
            .stream()
            .map(GatilhoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET 
    @Path ("/gatilho/tipoAbertura")
    public Response buscarPorTipoAbertura(@QueryParam("tipoAbertura") String tipoAbertura) {
        return Response.ok(
            service.findByTipoAbertura(tipoAbertura)
            .stream()
            .map(GatilhoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/gatilho/cargaDeRuptura")
    public Response buscarPorCargaDeRuptura(@PathParam("cargaDeRuptura") Long cargaDeRuptura) {
        return Response.ok(
            service.findByCargaDeRuptura(cargaDeRuptura)
            .stream()
            .map(GatilhoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/gatilho/prazoDeValidade")
    public Response buscarPorPrazoDeValidade(@PathParam("prazoDeValidade") Long prazoDeValidade) {
        return Response.ok(
            service.findByPrazoDeValidade(prazoDeValidade)
            .stream()
            .map(GatilhoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/gatilho/peso")
    public Response buscarPorPeso(@PathParam("peso") Double peso) {
        return Response.ok(
            service.findByPeso(peso)
            .stream()
            .map(GatilhoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/gatilho/preco")
    public Response buscarPorPreco(@PathParam("preco") BigDecimal preco) {
        return Response.ok(
            service.findByPreco(preco)
            .stream()
            .map(GatilhoMapper::toResponseDTO)
            .toList()).build();
    }

    @POST
    @Transactional
    public Response inserir(
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid GatilhoDTO dto) {
        Gatilho gatilho = GatilhoMapper.toEntity(dto);

        service.create(gatilho);

        return Response.created(URI.create("/gatilho/" + gatilho.getId()))
                .entity(GatilhoMapper.toResponseDTO(gatilho)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id,
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid GatilhoDTO dto) {
        service.update(id, GatilhoMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }
}
