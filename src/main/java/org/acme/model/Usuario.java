package org.acme.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Version;

@Entity
public class Usuario extends DefaultEntity {

    @Version
    @Column(name = "versao_conta")
    private Long versaoConta;

    @Column(name = "login", nullable = false, unique = true)
    private String login;

    @Column(name = "senha", nullable = false)
    private String senha;

    @Column(name = "recuperacao_senha_hash", length = 64, unique = true)
    private String recuperacaoSenhaHash;

    @Column(name = "recuperacao_senha_expira_em")
    private Instant recuperacaoSenhaExpiraEm;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "cpf", nullable = false, unique = true, length = 11)
    private String cpf;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_perfil", joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "perfil", nullable = false)
    private Set<Perfil> perfis = new HashSet<>();

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Endereco> enderecos = new ArrayList<>();

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public Long getVersaoConta() {
        return versaoConta;
    }

    public void setVersaoConta(Long versaoConta) {
        this.versaoConta = versaoConta;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Instant getRecuperacaoSenhaExpiraEm() {
        return recuperacaoSenhaExpiraEm;
    }

    public void definirRecuperacaoSenha(String hash, Instant expiraEm) {
        recuperacaoSenhaHash = hash;
        recuperacaoSenhaExpiraEm = expiraEm;
    }

    public void limparRecuperacaoSenha() {
        definirRecuperacaoSenha(null, null);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<Perfil> getPerfis() {
        return perfis;
    }

    public void setPerfis(Set<Perfil> perfis) {
        this.perfis = perfis;
    }

    public List<Endereco> getEnderecos() {
        return enderecos;
    }

    public void setEnderecos(List<Endereco> enderecos) {
        this.enderecos = enderecos;
    }

    public void adicionarEndereco(Endereco endereco) {
        if (endereco == null || enderecos.contains(endereco)) {
            return;
        }
        endereco.setUsuario(this);
        enderecos.add(endereco);
    }

    public void removerEndereco(Endereco endereco) {
        if (enderecos.remove(endereco)) {
            endereco.setUsuario(null);
        }
    }
}
