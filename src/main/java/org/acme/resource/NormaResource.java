package org.acme.resource;

import org.acme.dto.NormaDTO;
import org.acme.mapper.NormaMapper;
import org.acme.model.Norma;
import org.acme.service.NormaService;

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

@Path("/norma")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NormaResource {

    @Inject
    NormaService service;

    @GET
    public Response listar() {
        return Response.ok(
            service.findAll()
            .stream()
            .map(NormaMapper::toResponseDTO)
            .toList()).build();
    }

    @GET 
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id){
        return Response.ok(NormaMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET 
    @Path("/norma/codigo")
    public Response buscarPorCodigo(@QueryParam("codigo") String codigo){
        return Response.ok(
            service.findByCodigo(codigo)
            .stream()
            .map(NormaMapper::toResponseDTO)
            .toList()).build();
    }

    @POST
    @Transactional 
    public Response inserir(@NotNull(message = "O corpo da requisicao deve ser informado.") @Valid NormaDTO dto){
        Norma norma = NormaMapper.toEntity(dto);

        service.create(norma);

        return Response.created(URI.create("/norma/" + norma.getId()))
                .entity(NormaMapper.toResponseDTO(norma)).build();
    } 

    @PUT 
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id,
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid NormaDTO dto){
        service.update(id, NormaMapper.toEntity(dto));
        return Response.noContent().build();
    } 

    @DELETE 
    @Path("/{id}")
    @Transactional 
    public void deletar(@PathParam("id") Long id){
        service.delete(id);
    }
}
