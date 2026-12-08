package org.acme.resource;

import org.acme.dto.EnderecoDTO;
import org.acme.mapper.EnderecoMapper;
import org.acme.model.Endereco;
import org.acme.service.EnderecoService;

import jakarta.annotation.security.RolesAllowed;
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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/endereco")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EnderecoResource {

    @Inject
    EnderecoService service;

    @GET
    public Response listar() {
        return Response.ok(
                service.findAll()
                        .stream()
                        .map(EnderecoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(EnderecoMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET
    @Path("/usuario/{usuarioId}")
    public Response buscarPorUsuario(@PathParam("usuarioId") Long usuarioId) {
        return Response.ok(
                service.findByUsuarioId(usuarioId)
                        .stream()
                        .map(EnderecoMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @POST
    @Transactional
    public Response inserir(@Valid EnderecoDTO dto) {
        Endereco endereco = EnderecoMapper.toEntity(dto);
        Endereco criado = service.create(endereco);
        return Response.status(Response.Status.CREATED)
                .entity(EnderecoMapper.toResponseDTO(criado))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid EnderecoDTO dto) {
        service.update(id, EnderecoMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }
}
