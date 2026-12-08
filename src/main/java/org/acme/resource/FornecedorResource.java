package org.acme.resource;

import org.acme.dto.FornecedorDTO;
import org.acme.mapper.FornecedorMapper;
import org.acme.model.Fornecedor;
import org.acme.service.FornecedorService;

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

@Path("/fornecedor")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FornecedorResource {

    @Inject
    FornecedorService service;

    @GET
    public Response listar() {
        return Response.ok(
            service.findAll()
            .stream()
            .map(FornecedorMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(FornecedorMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET
    @Path("/fornecedor/nome")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        return Response.ok(
            service.findByNome(nome)
            .stream()
            .map(FornecedorMapper::toResponseDTO)
            .toList()).build();
    }

    @GET 
    @Path ("/fornecedor/cnpj")
    public Response buscarPorCnpj(@QueryParam("cnpj") String cnpj) {
        return Response.ok(
            service.findByCnpj(cnpj)
            .stream()
            .map(FornecedorMapper::toResponseDTO)
            .toList()).build();
    }

    @GET 
    @Path ("/fornecedor/telefone")
    public Response buscarPorTelefone(@QueryParam("telefone") String telefone) {
        return Response.ok(
            service.findByTelefone(telefone)
            .stream()
            .map(FornecedorMapper::toResponseDTO)
            .toList()).build();
    }

    @POST
    @Transactional
    public Response inserir(
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid FornecedorDTO dto) {
        Fornecedor fornecedor = FornecedorMapper.toEntity(dto);

        service.create(fornecedor);

        return Response.created(URI.create("/fornecedor/" + fornecedor.getId()))
                .entity(FornecedorMapper.toResponseDTO(fornecedor)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id,
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid FornecedorDTO dto) {
        service.update(id, FornecedorMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }
}
