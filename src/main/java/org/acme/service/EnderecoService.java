package org.acme.service;

import java.util.List;

import org.acme.model.Endereco;

public interface EnderecoService {

    Endereco create(Endereco endereco);

    Endereco update(Long id, Endereco endereco);

    void delete(Long id);

    Endereco findById(Long id);

    List<Endereco> findByUsuarioId(Long usuarioId);

    List<Endereco> findAll();
}
