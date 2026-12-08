package org.acme.service;

import java.util.List;

import org.acme.dto.MosquetaoVitrineDTO;
import org.acme.mapper.MosquetaoMapper;
import org.acme.model.Favorito;
import org.acme.model.Usuario;
import org.acme.repository.FavoritoRepository;
import org.acme.repository.UsuarioRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotAuthorizedException;

@ApplicationScoped
public class ListaDesejosService {

    @Inject
    FavoritoRepository favoritos;

    @Inject
    UsuarioRepository usuarios;

    @Inject
    MosquetaoService mosquetoes;

    @Transactional
    public List<MosquetaoVitrineDTO> listar(Long usuarioId) {
        if (usuarios.findById(usuarioId) == null) {
            throw new NotAuthorizedException("Bearer");
        }
        return favoritos.findByUsuario(usuarioId).stream()
                .map(Favorito::getMosquetao).map(MosquetaoMapper::toVitrineDTO).toList();
    }

    @Transactional
    public void adicionar(Long usuarioId, Long mosquetaoId) {
        Usuario usuario = bloquearUsuario(usuarioId);
        if (!favoritos.existe(usuarioId, mosquetaoId)) {
            favoritos.persist(new Favorito(usuario, mosquetoes.findById(mosquetaoId)));
        }
    }

    @Transactional
    public void remover(Long usuarioId, Long mosquetaoId) {
        bloquearUsuario(usuarioId);
        favoritos.remover(usuarioId, mosquetaoId);
    }

    private Usuario bloquearUsuario(Long id) {
        Usuario usuario = usuarios.findByIdComBloqueio(id);
        if (usuario == null) {
            throw new NotAuthorizedException("Bearer");
        }
        return usuario;
    }
}
