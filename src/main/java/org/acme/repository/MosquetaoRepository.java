package org.acme.repository;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.Material;
import org.acme.model.Modalidade;
import org.acme.model.Mosquetao;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MosquetaoRepository implements PanacheRepository<Mosquetao> {
    public List<Mosquetao> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1) ", "%" + nome + "%").list();
    }

    public List<Mosquetao> findByPreco(BigDecimal preco) {
        return find("upper(preco) LIKE upper(?1)", "%" + preco + "%").list();
    }

    public List<Mosquetao> findByFormatoId(Long formatoId) {
        return find("upper(formatoId) LIKE upper(?1)", "%" + formatoId + "%").list();
    }

    public List<Mosquetao> findByFormato(String formato) {
        return find("upper(formato) LIKE upper(?1)", "%" + formato + "%").list();
    }

    public List<Mosquetao> findByTravaSegurancaId(Long travaSegurancaId) {
        return find("upper(travaSegurancaId) LIKE upper(?1)", "%" + travaSegurancaId + "%").list();
    }

    public List<Mosquetao> findByTravaSeguranca(String travaSeguranca) {
        return find("upper(travaSeguranca) LIKE upper(?1)", "%" + travaSeguranca + "%").list();
    }

    public List<Mosquetao> findByGatilhoId(Long gatilhoId) {
        return find("upper(gatilhoId) LIKE upper(?1)", "%" + gatilhoId + "%").list();
    }

    public List<Mosquetao> findByGatilho(String gatilho) {
        return find("upper(gatilho) LIKE upper(?1)", "%" + gatilho + "%").list();
    }

    public List<Mosquetao> findByMarcaId(Long marcaId) {
        return find("upper(marcaId) LIKE upper(?1)", "%" + marcaId + "%").list();
    }

    public List<Mosquetao> findByMarca(String marca) {
        return find("upper(marca) LIKE upper(?1)", "%" + marca + "%").list();
    }

    public List<Mosquetao> findByNormaId(Long normaId) {
        return find("upper(normaId) LIKE upper(?1)", "%" + normaId + "%").list();
    }

    public List<Mosquetao> findByNorma(String norma) {
        return find("upper(norma) LIKE upper(?1)", "%" + norma + "%").list();
    }

    public List<Mosquetao> findByFornecedorId(Long fornecedorId) {
        return find("upper(fornecedorId) LIKE upper(?1)", "%" + fornecedorId + "%").list();
    }

    public List<Mosquetao> findByFornecedor(String fornecedor) {
        return find("upper(fornecedor) LIKE upper(?1)", "%" + fornecedor + "%").list();
    }

    public List<Mosquetao> findByMaterial(Material material) {
        return find("upper(material) LIKE upper(?1)", "%" + material + "%").list();
    }

    public List<Mosquetao> findByModalidade(Modalidade modalidade) {
        return find("upper(modalidade) LIKE upper(?1)", "%" + modalidade + "%").list();
    }
}
