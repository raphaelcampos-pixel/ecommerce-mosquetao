package org.acme.resource;

import java.net.URI;
import java.util.List;

import org.acme.dto.AlterarSenhaDTO;
import org.acme.dto.CadastroCompletoDTO;
import org.acme.dto.CadastroDTO;
import org.acme.dto.CredenciaisDTO;
import org.acme.dto.PerfilClienteDTO;
import org.acme.dto.RecuperarSenhaDTO;
import org.acme.dto.RedefinirSenhaDTO;
import org.acme.dto.UsuarioResponseDTO;
import org.acme.mapper.UsuarioMapper;
import org.acme.model.Usuario;
import org.acme.service.ContaService;
import org.acme.service.RecuperacaoSenhaService;
import org.acme.service.UsuarioService;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/conta")
@Tag(name = "Conta")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ContaResource {

    @Inject
    ContaService contas;

    @Inject
    UsuarioService usuarios;

    @Inject
    RecuperacaoSenhaService recuperacao;

    @Inject
    IdentidadeJwt identidade;

    @POST
    @Path("/cadastro/simples")
    public Response cadastroSimples(@NotNull @Valid CadastroDTO dto) {
        return contaCriada(contas.cadastrar(dto, List.of()));
    }

    @POST
    @Path("/cadastro/completo")
    public Response cadastroCompleto(@NotNull @Valid CadastroCompletoDTO dto) {
        return contaCriada(contas.cadastrar(dto.dadosDaConta(), dto.enderecos()));
    }

    @POST
    @Path("/login")
    public Response login(@NotNull @Valid CredenciaisDTO dto) {
        return Response.ok(contas.autenticar(dto)).header("Cache-Control", "no-store").build();
    }

    @GET
    @Path("/perfil")
    @Authenticated
    public UsuarioResponseDTO perfil() {
        return UsuarioMapper.toResponseDTO(usuarios.findById(identidade.usuarioId()));
    }

    @PUT
    @Path("/perfil")
    @Authenticated
    public UsuarioResponseDTO editarPerfil(@NotNull @Valid PerfilClienteDTO dto) {
        return UsuarioMapper.toResponseDTO(usuarios.editarPerfil(identidade.usuarioId(), dto));
    }

    @PUT
    @Path("/senha")
    @Authenticated
    public Response alterarSenha(@NotNull @Valid AlterarSenhaDTO dto) {
        contas.alterarSenha(identidade.usuarioId(), dto);
        return Response.noContent().build();
    }

    @POST
    @Path("/recuperar-senha")
    public Response recuperarSenha(@NotNull @Valid RecuperarSenhaDTO dto) {
        recuperacao.solicitar(dto);
        return Response.accepted().build();
    }

    @POST
    @Path("/redefinir-senha")
    public Response redefinirSenha(@NotNull @Valid RedefinirSenhaDTO dto) {
        recuperacao.redefinir(dto);
        return Response.noContent().build();
    }

    private static Response contaCriada(Usuario usuario) {
        return Response.created(URI.create("/conta/perfil"))
                .entity(UsuarioMapper.toResponseDTO(usuario)).build();
    }
}
