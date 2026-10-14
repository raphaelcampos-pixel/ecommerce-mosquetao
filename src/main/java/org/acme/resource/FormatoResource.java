package org.acme.resource;

import java.math.BigDecimal;

import org.acme.dto.FormatoDTO;
import org.acme.dto.FormatoResponseDTO;
import org.acme.model.Formato;
import org.acme.service.FormatoService;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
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

@Path("/formato")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FormatoResource {

    @Inject
    FormatoService service;

    @GET
    public Response listar() {
        return Response.ok(service
                .findAll()
                .stream()
                .map(FormatoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(FormatoResponseDTO.valueOf(service.findById(id))).build();
    }

    @GET
    @Path("/search/nome")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        return Response.ok(service
                .findByNome(nome)
                .stream()
                .map(FormatoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET 
    @Path ("/search/geometria")
    public Response buscarPorGeometria(@QueryParam("geometria") String geometria) {
        return Response.ok(service
                .findByGeometria(geometria)
                .stream()
                .map(FormatoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/cargaDeRuptura")
    public Response buscarPorCargaDeRuptura(@PathParam("cargaDeRuptura") Long cargaDeRuptura) {
        return Response.ok(service
                .findByCargaDeRuptura(cargaDeRuptura)
                .stream()
                .map(FormatoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/prazoDeValidade")
    public Response buscarPorPrazoDeValidade(@PathParam("prazoDeValidade") Long prazoDeValidade) {
        return Response.ok(service
                .findByPrazoDeValidade(prazoDeValidade)
                .stream()
                .map(FormatoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/peso")
    public Response buscarPorPeso(@PathParam("peso") Double peso) {
        return Response.ok(service
                .findByPeso(peso)
                .stream()
                .map(FormatoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/preco")
    public Response buscarPorPreco(@PathParam("preco") BigDecimal preco) {
        return Response.ok(service
                .findByPreco(preco)
                .stream()
                .map(FormatoResponseDTO::valueOf)
                .toList()).build();
    }

    @POST
    @Transactional
    public Response inserir(@Valid FormatoDTO dto) {
        Formato formato = toEntity(dto);

        service.create(formato);

        return Response.status(Response.Status.CREATED).entity(FormatoResponseDTO.valueOf(formato)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid FormatoDTO dto) {
        service.update(id, toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }

    private Formato toEntity(FormatoDTO dto) {
        Formato formato = new Formato();
        formato.setNome(dto.nome());
        formato.setGeometria(dto.geometria());
        formato.setCargaRuptura(dto.cargaDeRuptura());
        formato.setPrazoDeValidade(dto.prazoDeValidade());
        formato.setPeso(dto.peso());
        formato.setPreco(dto.preco());
        return formato;
    }
}
