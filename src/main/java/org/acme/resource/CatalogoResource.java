package org.acme.resource;

import java.util.List;

import org.acme.dto.MosquetaoVitrineDTO;
import org.acme.mapper.MosquetaoMapper;
import org.acme.service.MosquetaoService;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import jakarta.inject.Inject;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/catalogo/mosquetoes")
@Tag(name = "Catálogo")
@Produces(MediaType.APPLICATION_JSON)
public class CatalogoResource {

    @Inject
    MosquetaoService mosquetoes;

    @GET
    public List<MosquetaoVitrineDTO> buscar(@QueryParam("nome") String nome) {
        var resultados = nome == null || nome.isBlank() ? mosquetoes.findAll() : mosquetoes.findByNome(nome.strip());
        return resultados.stream().map(MosquetaoMapper::toVitrineDTO).toList();
    }

    @GET
    @Path("/{id}")
    public MosquetaoVitrineDTO consultar(@PathParam("id") @Positive Long id) {
        return MosquetaoMapper.toVitrineDTO(mosquetoes.findById(id));
    }
}
