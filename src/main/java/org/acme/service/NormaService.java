package org.acme.service;

import java.util.List;

import org.acme.model.Norma;

public interface NormaService {
    Norma create(Norma norma);
    void update(Long id, Norma norma);
    void delete(Long id);
    Norma findById(Long id);
    List<Norma> findByCodigo(String codigo);
    List<Norma> findAll();
} 