package org.acme.resource;

import java.util.List;

import org.acme.dto.MosquetaoVitrineDTO;
import org.acme.service.ListaDesejosService;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/conta/lista-desejos")
@RolesAllowed({ "BASICO", "TECNICO", "ADMIN" })
@AuditarCrud
@Tag(name = "Lista de desejos")
@Produces(MediaType.APPLICATION_JSON)
public class ListaDesejosResource {

    @Inject
    IdentidadeJwt identidade;

    @Inject
    ListaDesejosService lista;

    @GET
    public List<MosquetaoVitrineDTO> listar() {
        return lista.listar(identidade.usuarioId());
    }

    @PUT
    @Path("/{id}")
    public Response adicionar(@PathParam("id") @Positive Long id) {
        lista.adicionar(identidade.usuarioId(), id);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response remover(@PathParam("id") @Positive Long id) {
        lista.remover(identidade.usuarioId(), id);
        return Response.noContent().build();
    }
}
