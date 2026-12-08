package org.acme.repository;

import java.util.List;

import org.acme.model.Favorito;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FavoritoRepository implements PanacheRepository<Favorito> {

    public List<Favorito> findByUsuario(Long usuarioId) {
        return list("usuario.id = ?1 order by id", usuarioId);
    }

    public boolean existe(Long usuarioId, Long mosquetaoId) {
        return count("usuario.id = ?1 and mosquetao.id = ?2", usuarioId, mosquetaoId) > 0;
    }

    public void remover(Long usuarioId, Long mosquetaoId) {
        delete("usuario.id = ?1 and mosquetao.id = ?2", usuarioId, mosquetaoId);
    }
}
