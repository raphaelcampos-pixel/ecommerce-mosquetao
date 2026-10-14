package org.acme.resource;

import java.math.BigDecimal;

import org.acme.dto.GatilhoDTO;
import org.acme.dto.GatilhoResponseDTO;
import org.acme.model.Gatilho;
import org.acme.service.GatilhoService;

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

@Path("/gatilho")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GatilhoResource {

    @Inject
    GatilhoService service;

    @GET
    public Response listar() {
        return Response.ok(service
                .findAll()
                .stream()
                .map(GatilhoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(GatilhoResponseDTO.valueOf(service.findById(id))).build();
    }

    @GET
    @Path("/search/nome")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        return Response.ok(service
                .findByNome(nome)
                .stream()
                .map(GatilhoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET 
    @Path ("/search/espessuraGatilho")
    public Response buscarPorEspessuraGatilho(@QueryParam("espessuraGatilho") Double espessuraGatilho) {
        return Response.ok(service
                .findByEspessuraGatilho(espessuraGatilho)
                .stream()
                .map(GatilhoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET 
    @Path ("/search/tipoAbertura")
    public Response buscarPorTipoAbertura(@QueryParam("tipoAbertura") String tipoAbertura) {
        return Response.ok(service
                .findByTipoAbertura(tipoAbertura)
                .stream()
                .map(GatilhoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/cargaDeRuptura")
    public Response buscarPorCargaDeRuptura(@PathParam("cargaDeRuptura") Long cargaDeRuptura) {
        return Response.ok(service
                .findByCargaDeRuptura(cargaDeRuptura)
                .stream()
                .map(GatilhoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/prazoDeValidade")
    public Response buscarPorPrazoDeValidade(@PathParam("prazoDeValidade") Long prazoDeValidade) {
        return Response.ok(service
                .findByPrazoDeValidade(prazoDeValidade)
                .stream()
                .map(GatilhoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/peso")
    public Response buscarPorPeso(@PathParam("peso") Double peso) {
        return Response.ok(service
                .findByPeso(peso)
                .stream()
                .map(GatilhoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/preco")
    public Response buscarPorPreco(@PathParam("preco") BigDecimal preco) {
        return Response.ok(service
                .findByPreco(preco)
                .stream()
                .map(GatilhoResponseDTO::valueOf)
                .toList()).build();
    }

    @POST
    @Transactional
    public Response inserir(@Valid GatilhoDTO dto) {
        Gatilho gatilho = toEntity(dto);

        service.create(gatilho);

        return Response.status(Response.Status.CREATED).entity(GatilhoResponseDTO.valueOf(gatilho)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid GatilhoDTO dto) {
        service.update(id, toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }

    private Gatilho toEntity(GatilhoDTO dto) {
        Gatilho gatilho = new Gatilho();
        gatilho.setNome(dto.nome());
        gatilho.setEspessuraGatilho(dto.espessuraGatilho());
        gatilho.setTipoAbertura(dto.tipoAbertura());
        gatilho.setCargaRuptura(dto.cargaDeRuptura());
        gatilho.setPrazoDeValidade(dto.prazoDeValidade());
        gatilho.setPeso(dto.peso());
        gatilho.setPreco(dto.preco());
        return gatilho;

    }
}
