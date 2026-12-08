package org.acme.resource;

import java.math.BigDecimal;

import org.acme.dto.FormatoDTO;
import org.acme.mapper.FormatoMapper;
import org.acme.model.Formato;
import org.acme.service.FormatoService;

import java.net.URI;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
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

@Path("/formato")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FormatoResource {

    @Inject
    FormatoService service;

    @GET
    public Response listar() {
        return Response.ok(
            service.findAll()
            .stream()
            .map(FormatoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(FormatoMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET
    @Path("/formato/nome")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        return Response.ok(
            service.findByNome(nome)
            .stream()
            .map(FormatoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET 
    @Path ("/formato/geometria")
    public Response buscarPorGeometria(@QueryParam("geometria") String geometria) {
        return Response.ok(
            service.findByGeometria(geometria)
            .stream()
            .map(FormatoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/formato/cargaDeRuptura")
    public Response buscarPorCargaDeRuptura(@PathParam("cargaDeRuptura") Long cargaDeRuptura) {
        return Response.ok(
            service.findByCargaDeRuptura(cargaDeRuptura)
            .stream()
            .map(FormatoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/formato/prazoDeValidade")
    public Response buscarPorPrazoDeValidade(@PathParam("prazoDeValidade") Long prazoDeValidade) {
        return Response.ok(
            service.findByPrazoDeValidade(prazoDeValidade)
            .stream()
            .map(FormatoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/formato/peso")
    public Response buscarPorPeso(@PathParam("peso") Double peso) {
        return Response.ok(
            service.findByPeso(peso)
            .stream()
            .map(FormatoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/formato/preco")
    public Response buscarPorPreco(@PathParam("preco") BigDecimal preco) {
        return Response.ok(
            service.findByPreco(preco)
            .stream()
            .map(FormatoMapper::toResponseDTO)
            .toList()).build();
    }

    @POST
    @Transactional
    public Response inserir(
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid FormatoDTO dto) {
        Formato formato = FormatoMapper.toEntity(dto);

        service.create(formato);

        return Response.created(URI.create("/formato/" + formato.getId()))
                .entity(FormatoMapper.toResponseDTO(formato)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id,
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid FormatoDTO dto) {
        service.update(id, FormatoMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }
}
