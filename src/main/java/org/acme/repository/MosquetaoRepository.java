package org.acme.repository;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.DefaultEntity;
import org.acme.model.Material;
import org.acme.model.Modalidade;
import org.acme.model.Mosquetao;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class MosquetaoRepository implements PanacheRepository<Mosquetao> {

    @Inject
    EntityManager entityManager;

    public <T extends DefaultEntity> T resolverReferencia(T referencia) {
        if (referencia == null) {
            return null;
        }
        if (referencia.getId() == null) {
            entityManager.persist(referencia);
            return referencia;
        }

        @SuppressWarnings("unchecked")
        Class<T> tipo = (Class<T>) referencia.getClass();
        T encontrada = entityManager.find(tipo, referencia.getId());
        if (encontrada == null) {
            throw new NotFoundException("O " + tipo.getSimpleName() + " informado nao existe.");
        }
        return encontrada;
    }

    public List<Mosquetao> findByNome(String nome) {
        return list("upper(nome) LIKE upper(?1)", "%" + nome + "%");
    }

    public List<Mosquetao> findByPreco(BigDecimal preco) {
        return list("preco", preco);
    }

    public List<Mosquetao> findByFormatoId(Long formatoId) {
        return list("formato.id", formatoId);
    }

    public List<Mosquetao> findByFormato(String formato) {
        return list("upper(formato.nome) LIKE upper(?1)", "%" + formato + "%");
    }

    public List<Mosquetao> findByTravaSegurancaId(Long travaSegurancaId) {
        return list("travaSeguranca.id", travaSegurancaId);
    }

    public List<Mosquetao> findByTravaSeguranca(String travaSeguranca) {
        return list("upper(travaSeguranca.nome) LIKE upper(?1)", "%" + travaSeguranca + "%");
    }

    public List<Mosquetao> findByGatilhoId(Long gatilhoId) {
        return list("gatilho.id", gatilhoId);
    }

    public List<Mosquetao> findByGatilho(String gatilho) {
        return list("upper(gatilho.nome) LIKE upper(?1)", "%" + gatilho + "%");
    }

    public List<Mosquetao> findByMarcaId(Long marcaId) {
        return list("marca.id", marcaId);
    }

    public List<Mosquetao> findByMarca(String marca) {
        return list("upper(marca.nome) LIKE upper(?1)", "%" + marca + "%");
    }

    public List<Mosquetao> findByNormaId(Long normaId) {
        return list("norma.id", normaId);
    }

    public List<Mosquetao> findByNorma(String norma) {
        return list("upper(norma.codigo) LIKE upper(?1)", "%" + norma + "%");
    }

    public List<Mosquetao> findByFornecedorId(Long fornecedorId) {
        return list("fornecedor.id", fornecedorId);
    }

    public List<Mosquetao> findByFornecedor(String fornecedor) {
        return list("upper(fornecedor.nome) LIKE upper(?1)", "%" + fornecedor + "%");
    }

    public List<Mosquetao> findByMaterial(Material material) {
        return list("material", material);
    }

    public List<Mosquetao> findByModalidade(Modalidade modalidade) {
        return list("modalidade", modalidade);
    }
}
