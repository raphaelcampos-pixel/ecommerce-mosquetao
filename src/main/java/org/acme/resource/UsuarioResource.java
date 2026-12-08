package org.acme.resource;

import org.acme.dto.UsuarioComPerfilDTO;
import org.acme.dto.UsuarioDTO;
import org.acme.mapper.UsuarioMapper;
import org.acme.model.Perfil;
import org.acme.model.Usuario;
import org.acme.service.UsuarioService;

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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/usuario")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @Inject
    UsuarioService service;

    @GET
    public Response listar() {
        return Response.ok(
                service.findAll()
                        .stream()
                        .map(UsuarioMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(UsuarioMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET
    @Path("/login")
    public Response buscarPorLogin(@QueryParam("login") String login) {
        return Response.ok(
                service.findByLogin(login)
                        .stream()
                        .map(UsuarioMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/nome")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        return Response.ok(
                service.findByNome(nome)
                        .stream()
                        .map(UsuarioMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/cpf")
    public Response buscarPorCpf(@QueryParam("cpf") String cpf) {
        return Response.ok(
                service.findByCpf(cpf)
                        .stream()
                        .map(UsuarioMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/email")
    public Response buscarPorEmail(@QueryParam("email") String email) {
        return Response.ok(
                service.findByEmail(email)
                        .stream()
                        .map(UsuarioMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @GET
    @Path("/perfil")
    public Response buscarPorPerfil(@QueryParam("perfil") Perfil perfil) {
        return Response.ok(
                service.findByPerfil(perfil)
                        .stream()
                        .map(UsuarioMapper::toResponseDTO)
                        .toList())
                .build();
    }

    @POST
    @Transactional
    public Response inserir(@Valid UsuarioDTO dto) {
        Usuario usuario = UsuarioMapper.toEntity(dto);
        Usuario criado = service.create(usuario);

        return Response.status(Response.Status.CREATED)
                .entity(UsuarioMapper.toResponseDTO(criado))
                .build();
    }

    @POST
    @Path("/perfil/{perfil}")
    @Transactional
    public Response inserirComPerfil(@PathParam("perfil") String perfil, @Valid UsuarioComPerfilDTO dto) {
        Perfil perfilSelecionado = Perfil.fromPath(perfil);
        Usuario criado = service.create(UsuarioMapper.toEntity(dto, perfilSelecionado));

        return Response.status(Response.Status.CREATED)
                .entity(UsuarioMapper.toResponseDTO(criado))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid UsuarioDTO dto) {
        service.update(id, UsuarioMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }
}
