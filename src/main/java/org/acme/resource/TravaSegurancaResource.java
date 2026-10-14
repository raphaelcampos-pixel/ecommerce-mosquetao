package org.acme.resource;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;

import org.acme.dto.TravaSegurancaDTO;
import org.acme.dto.TravaSegurancaResponseDTO;
import org.acme.model.TravaSeguranca;
import org.acme.service.TravaSegurancaService;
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

@Path("/trava-seguranca")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TravaSegurancaResource {

    @Inject
    TravaSegurancaService service;

    @GET
    public Response listar() {
        return Response.ok(service
                .findAll()
                .stream()
                .map(TravaSegurancaResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(TravaSegurancaResponseDTO.valueOf(service.findById(id))).build();
    }

    @GET
    @Path("/search/nome")
    public Response buscarPorNome(@QueryParam("nomeTravaSeguranca") String nome) {
        return Response.ok(service
                .findByNome(nome)
                .stream()
                .map(TravaSegurancaResponseDTO::valueOf)
                .toList()).build();
    }

    @GET 
    @Path ("/search/numeroPassos")
    public Response buscarPorNumeroPassos(@QueryParam("numeroPassos") Integer numeroPassos) {
        return Response.ok(service
                .findByNumeroPassos(numeroPassos)
                .stream()
                .map(TravaSegurancaResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/cargaDeRuptura")
    public Response buscarPorCargaDeRuptura(@PathParam("cargaDeRuptura") Long cargaDeRuptura) {
        return Response.ok(service
                .findByCargaDeRuptura(cargaDeRuptura)
                .stream()
                .map(TravaSegurancaResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/prazoDeValidade")
    public Response buscarPorPrazoDeValidade(@PathParam("prazoDeValidade") Long prazoDeValidade) {
        return Response.ok(service
                .findByPrazoDeValidade(prazoDeValidade)
                .stream()
                .map(TravaSegurancaResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/peso")
    public Response buscarPorPeso(@PathParam("peso") Double peso) {
        return Response.ok(service
                .findByPeso(peso)
                .stream()
                .map(TravaSegurancaResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/preco")
    public Response buscarPorPreco(@PathParam("preco") BigDecimal preco) {
        return Response.ok(service
                .findByPreco(preco)
                .stream()
                .map(TravaSegurancaResponseDTO::valueOf)
                .toList()).build();
    }

    @POST
    @Transactional
    public Response inserir(@Valid TravaSegurancaDTO dto) {
        TravaSeguranca travaSeguranca = toEntity(dto);

        service.create(travaSeguranca);

        return Response.status(Response.Status.CREATED).entity(TravaSegurancaResponseDTO.valueOf(travaSeguranca))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid TravaSegurancaDTO dto) {
        service.update(id, toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }

    private TravaSeguranca toEntity(TravaSegurancaDTO dto) {
        TravaSeguranca travaSeguranca = new TravaSeguranca();
        travaSeguranca.setNome(dto.nome());
        travaSeguranca.setNumeroPassos(dto.numeroPassos());
        travaSeguranca.setCargaRuptura(dto.cargaDeRuptura());
        travaSeguranca.setPrazoDeValidade(dto.prazoDeValidade());
        travaSeguranca.setPeso(dto.peso());
        travaSeguranca.setPreco(dto.preco());
        return travaSeguranca;
    }
}
