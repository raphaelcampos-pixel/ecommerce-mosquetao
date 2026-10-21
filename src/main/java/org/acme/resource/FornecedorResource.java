package org.acme.resource;

import org.acme.dto.FornecedorDTO;
import org.acme.dto.FornecedorResponseDTO;
import org.acme.model.Fornecedor;
import org.acme.service.FornecedorService;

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

@Path("/fornecedor")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FornecedorResource {

    @Inject
    FornecedorService service;

    @GET
    public Response listar() {
        return Response.ok(service
                .findAll()
                .stream()
                .map(FornecedorResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(FornecedorResponseDTO.valueOf(service.findById(id))).build();
    }

    @GET
    @Path("/search/nome")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        return Response.ok(service
                .findByNome(nome)
                .stream()
                .map(FornecedorResponseDTO::valueOf)
                .toList()).build();
    }

    @GET 
    @Path ("/search/cnpj")
    public Response buscarPorCnpj(@QueryParam("cnpj") String cnpj) {
        return Response.ok(service
                .findByCnpj(cnpj)
                .stream()
                .map(FornecedorResponseDTO::valueOf)
                .toList()).build();
    }

    @GET 
    @Path ("/search/telefone")
    public Response buscarPorTelefone(@QueryParam("telefone") String telefone) {
        return Response.ok(service
                .findByTelefone(telefone)
                .stream()
                .map(FornecedorResponseDTO::valueOf)
                .toList()).build();
    }

    @POST
    @Transactional
    public Response inserir(@Valid FornecedorDTO dto) {
        Fornecedor fornecedor = toEntity(dto);

        service.create(fornecedor);

        return Response.status(Response.Status.CREATED).entity(FornecedorResponseDTO.valueOf(fornecedor)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid FornecedorDTO dto) {
        service.update(id, toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }

    private Fornecedor toEntity(FornecedorDTO dto) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(dto.nome());
        fornecedor.setCnpj(dto.cnpj());
        fornecedor.setTelefone(dto.telefone());
        return fornecedor;
    }
}
