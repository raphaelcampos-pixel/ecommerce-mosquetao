package org.acme.resource;

import org.acme.dto.MarcaDTO;
import org.acme.mapper.MarcaMapper;
import org.acme.model.Marca;
import org.acme.service.MarcaService;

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

@Path("/marca")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MarcaResource {
    
    @Inject
    MarcaService service;

    @GET
    public Response listar() {
        return Response.ok(
            service.findAll()
            .stream()
            .map(MarcaMapper::toResponseDTO)
            .toList()).build();
    }

    @GET 
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id){
        return Response.ok(MarcaMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET 
    @Path("/marca/nome")
    public Response buscarPorNome(@QueryParam("nome") String nome){
        return Response.ok(
            service.findByNome(nome)
            .stream()
            .map(MarcaMapper::toResponseDTO)
            .toList()).build();
    }

    @POST
    @Transactional 
    public Response inserir(@NotNull(message = "O corpo da requisicao deve ser informado.") @Valid MarcaDTO dto) {
        Marca marca = MarcaMapper.toEntity(dto);

        service.create(marca);

        return Response.created(URI.create("/marca/" + marca.getId()))
                .entity(MarcaMapper.toResponseDTO(marca)).build();
    }

    @PUT
    @Path("/{id}") 
    @Transactional 
    public Response atualizar(@PathParam("id") Long id,
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid MarcaDTO dto){
        service.update(id, MarcaMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE 
    @Path("/{id}")
    @Transactional 
    public void deletar(@PathParam("id") Long id){
        service.delete(id);
    }
}
