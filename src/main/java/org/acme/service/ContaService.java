package org.acme.service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.acme.dto.AlterarSenhaDTO;
import org.acme.dto.CadastroDTO;
import org.acme.dto.CredenciaisDTO;
import org.acme.dto.EnderecoDTO;
import org.acme.dto.LoginResponseDTO;
import org.acme.mapper.EnderecoMapper;
import org.acme.model.Perfil;
import org.acme.model.Usuario;
import org.acme.repository.UsuarioRepository;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import io.quarkus.runtime.StartupEvent;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Validator;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotAuthorizedException;

@ApplicationScoped
public class ContaService {

    private static final Logger LOG = Logger.getLogger(ContaService.class);

    @Inject
    UsuarioService usuarios;

    @Inject
    UsuarioRepository repository;

    @Inject
    Validator validator;

    @ConfigProperty(name = "smallrye.jwt.new-token.lifespan")
    long duracaoToken;

    @ConfigProperty(name = "montanhismo.admin.email")
    Optional<String> adminEmail;

    @ConfigProperty(name = "montanhismo.admin.senha")
    Optional<String> adminSenha;

    @ConfigProperty(name = "montanhismo.admin.cpf")
    Optional<String> adminCpf;

    @Transactional
    public Usuario cadastrar(CadastroDTO dto, List<EnderecoDTO> enderecos) {
        UsuarioServiceImpl.exigirLoginCliente(UsuarioServiceImpl.normalizarLogin(dto.login()));
        return criar(dto, Set.of(Perfil.BASICO), enderecos);
    }

    @Transactional
    public LoginResponseDTO autenticar(CredenciaisDTO dto) {
        Usuario usuario = repository.findByLoginExato(UsuarioServiceImpl.normalizarLogin(dto.login()))
                .orElse(null);
        String armazenada = usuario == null ? Senhas.HASH_DE_VERIFICACAO : usuario.getSenha();
        if (!Senhas.confere(dto.senha(), armazenada) || usuario == null) {
            LOG.warn("Falha na autenticação de usuário.");
            throw new NotAuthorizedException("Bearer");
        }
        if (Senhas.podeMigrar(dto.senha(), armazenada)) {
            usuario.setSenha(Senhas.gerarHash(dto.senha()));
        }
        Set<String> papeis = usuario.getPerfis().stream().map(Perfil::name).collect(Collectors.toSet());
        String token = Jwt.subject(usuario.getId().toString()).groups(papeis).sign();
        return new LoginResponseDTO(token, "Bearer", duracaoToken);
    }

    @Transactional
    public void alterarSenha(Long id, AlterarSenhaDTO dto) {
        Usuario usuario = usuarios.findById(id);
        if (!Senhas.confere(dto.senhaAtual(), usuario.getSenha())) {
            throw new BadRequestException("A senha atual está incorreta.");
        }
        usuario.setSenha(Senhas.gerarHash(dto.novaSenha()));
        usuario.limparRecuperacaoSenha();
        LOG.infof("Senha alterada para o usuário %d.", id);
    }

    @Transactional
    void iniciarAdministrador(@Observes StartupEvent evento) {
        if (adminEmail.isEmpty() && adminSenha.isEmpty() && adminCpf.isEmpty()) {
            return;
        }
        if (adminEmail.isEmpty() || adminSenha.isEmpty() || adminCpf.isEmpty()) {
            throw new IllegalStateException("Configure e-mail, senha e CPF do administrador inicial.");
        }
        var existente = repository.findByLoginExato("admin");
        if (existente.isPresent()) {
            if (!existente.get().getPerfis().contains(Perfil.ADMIN)) {
                throw new IllegalStateException("O login do administrador inicial pertence a outra conta.");
            }
            return;
        }
        var dto = new CadastroDTO("admin", adminSenha.orElseThrow(), "Administrador",
                adminCpf.orElseThrow(), adminEmail.orElseThrow());
        if (!validator.validate(dto).isEmpty()) {
            throw new IllegalStateException("Dados do administrador inicial inválidos.");
        }
        criar(dto, Set.of(Perfil.ADMIN), List.of());
        LOG.info("Administrador inicial criado.");
    }

    private Usuario criar(CadastroDTO dto, Set<Perfil> perfis, List<EnderecoDTO> enderecos) {
        Usuario usuario = new Usuario();
        usuario.setLogin(dto.login());
        usuario.setSenha(dto.senha());
        usuario.setNome(dto.nome().strip());
        usuario.setCpf(dto.cpf());
        usuario.setEmail(dto.email());
        usuario.setPerfis(new HashSet<>(perfis));
        enderecos.stream().map(EnderecoMapper::toEntity).forEach(usuario::adicionarEndereco);
        return usuarios.create(usuario);
    }
}
