package org.acme.resource;

import org.acme.dto.MosquetaoDTO;
import org.acme.dto.MosquetaoResponseDTO;
import org.acme.model.Mosquetao;
import org.acme.service.FormatoService;
import org.acme.service.FornecedorService;
import org.acme.service.GatilhoService;
import org.acme.service.MarcaService;
import org.acme.service.MosquetaoService;
import org.acme.service.NormaService;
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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/mosquetao")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MosquetaoResource {

    @Inject
    MosquetaoService service;

    @Inject
    FormatoService formatoService;

    @Inject
    TravaSegurancaService travaSegurancaService;

    @Inject
    GatilhoService gatilhoService;

    @Inject
    MarcaService marcaService;

    @Inject
    NormaService normaService;

    @Inject
    FornecedorService fornecedorService;

    @GET
    public Response listar() {
        return Response.ok(service
                .findAll()
                .stream()
                .map(MosquetaoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(MosquetaoResponseDTO.valueOf(service.findById(id))).build();
    }

    @GET
    @Path("/search/nome")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        return Response.ok(service
                .findByNome(nome)
                .stream()
                .map(MosquetaoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/formato")
    public Response buscarPorFormato(@QueryParam("formato") Integer formatoId) {
        return Response.ok(service
                .findByFormato(formatoId)
                .stream()
                .map(MosquetaoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/travaDeSeguranca")
    public Response buscarPorTravaDeSeguranca(@QueryParam("travaDeSeguranca") Integer travaSegurancaId) {
        return Response.ok(service
                .findByTravaDeSeguranca(travaSegurancaId)
                .stream()
                .map(MosquetaoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/gatilho")
    public Response buscarPorGatilho(@QueryParam("gatilho") Integer gatilhoId) {
        return Response.ok(service
                .findByGatilho(gatilhoId)
                .stream()
                .map(MosquetaoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/marca")
    public Response buscarPorMarca(@QueryParam("marca") Integer marcaId) {
        return Response.ok(service
                .findByMarca(marcaId)
                .stream()
                .map(MosquetaoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/norma")
    public Response buscarPorNorma(@QueryParam("norma") Integer normaId) {
        return Response.ok(service
                .findByNorma(normaId)
                .stream()
                .map(MosquetaoResponseDTO::valueOf)
                .toList()).build();
    }

    @GET
    @Path("/search/fornecedor")
    public Response buscarPorFornecedor(@QueryParam("fornecedor") Integer fornecedorId) {
        return Response.ok(service
                .findByFornecedor(fornecedorId)
                .stream()
                .map(MosquetaoResponseDTO::valueOf)
                .toList()).build();
    }

    @POST
    @Transactional
    public Response inserir(@Valid MosquetaoDTO dto) {
        Mosquetao mosquetao = toEntity(dto);

        service.create(mosquetao);

        return Response.status(Response.Status.CREATED)
                .entity(MosquetaoResponseDTO.valueOf(mosquetao))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid MosquetaoDTO dto) {
        service.update(id, toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletar(@PathParam("id") Long id) {
        service.delete(id);
    }

    private Mosquetao toEntity(MosquetaoDTO dto) {
        Mosquetao mosquetao = new Mosquetao();
        mosquetao.setNome(dto.nome());
        mosquetao.setFormato(formatoService.findById(dto.formatoId()));
        mosquetao.setTravaSeguranca(travaSegurancaService.findById(dto.travaSegurancaId()));
        mosquetao.setGatilho(gatilhoService.findById(dto.gatilhoId()));
        mosquetao.setMarca(marcaService.findById(dto.marcaId()));
        mosquetao.setNorma(normaService.findById(dto.normaId()));
        mosquetao.setFornecedor(fornecedorService.findById(dto.fornecedorId()));
        mosquetao.setModalidade(dto.modalidade());
        mosquetao.setMaterial(dto.material());
        return mosquetao;
    }
}
