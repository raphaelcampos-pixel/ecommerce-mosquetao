package org.acme.resource;

import org.acme.dto.MosquetaoDTO;
import org.acme.mapper.MosquetaoMapper;
import org.acme.model.Material;
import org.acme.model.Modalidade;
import org.acme.model.Mosquetao;
import org.acme.service.MosquetaoService;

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

@Path("/mosquetao")
@RolesAllowed("ADMIN")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MosquetaoResource {

    @Inject
    MosquetaoService service;

    @GET
    public Response listar() {
        return Response.ok(
            service.findAll()
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(MosquetaoMapper.toResponseDTO(service.findById(id))).build();
    }

    @GET
    @Path("/mosquetao/nome")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        return Response.ok(
            service.findByNome(nome)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }
    
    @GET
    @Path("/mosquetao/formato")
    public Response buscarPorFormato(@QueryParam("formato") String formato) {
        return Response.ok(
            service.findByFormato(formato)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/mosquetao/formato/{formatoId}")
    public Response buscarPorFormatoId(@PathParam("formatoId") Long formatoId) {
        return Response.ok(
            service.findByFormatoId(formatoId)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/mosquetao/travaSeguranca")
    public Response buscarPorTravaSeguranca(@QueryParam("travaSeguranca") String travaSeguranca) {
        return Response.ok(
            service.findByTravaSeguranca(travaSeguranca)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/mosquetao/travaSeguranca/{travaSegurancaId}")
    public Response buscarPorTravaSegurancaId(@PathParam("travaSegurancaId") Long travaSegurancaId) {
        return Response.ok(
            service.findByTravaSegurancaId(travaSegurancaId)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/mosquetao/gatilho")
    public Response buscarPorGatilho(@QueryParam("gatilho") String gatilho) {
        return Response.ok(
            service.findByGatilho(gatilho)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/mosquetao/gatilho/{gatilhoId}")
    public Response buscarPorGatilhoId(@PathParam("gatilhoId") Long gatilhoId) {
        return Response.ok(
            service.findByGatilhoId(gatilhoId)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/mosquetao/marca")
    public Response buscarPorMarca(@QueryParam("marca") String marca) {
        return Response.ok(
            service.findByMarca(marca)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/mosquetao/marca/{marcaId}")
    public Response buscarPorMarcaId(@PathParam("marcaId") Long marcaId) {
        return Response.ok(
            service.findByMarcaId(marcaId)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/mosquetao/norma")
    public Response buscarPorNorma(@QueryParam("norma") String norma) {
        return Response.ok(
            service.findByNorma(norma)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/mosquetao/norma/{normaId}")
    public Response buscarPorNormaId(@PathParam("normaId") Long normaId) {
        return Response.ok(
            service.findByNormaId(normaId)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/mosquetao/fornecedor")
    public Response buscarPorFornecedor(@QueryParam("fornecedor") String fornecedor) {
        return Response.ok(
            service.findByFornecedor(fornecedor)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET
    @Path("/mosquetao/fornecedor/{fornecedorId}")
    public Response buscarPorFornecedorId(@PathParam("fornecedorId") Long fornecedorId) {
        return Response.ok(
            service.findByFornecedorId(fornecedorId)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET 
    @Path("mosquetao/material")
    public Response buscarPorMaterial(@QueryParam("material") Material material){
        return Response.ok(
            service.findByMaterial(material)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @GET 
    @Path("mosquetao/modalidade")
    public Response buscarPorModalidade(@QueryParam("modalidade") Modalidade modalidade){
        return Response.ok(
            service.findByModalidade(modalidade)
            .stream()
            .map(MosquetaoMapper::toResponseDTO)
            .toList()).build();
    }

    @POST
    @Transactional
    public Response inserir(
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid MosquetaoDTO dto) {
        Mosquetao mosquetao = MosquetaoMapper.toEntity(dto);

        service.create(mosquetao);

        return Response.created(URI.create("/mosquetao/" + mosquetao.getId()))
                .entity(MosquetaoMapper.toResponseDTO(mosquetao)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id,
            @NotNull(message = "O corpo da requisicao deve ser informado.") @Valid MosquetaoDTO dto) {
        service.update(id, MosquetaoMapper.toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }
}
