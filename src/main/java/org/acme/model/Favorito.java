package org.acme.model;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "usuario_id", "mosquetao_id" }))
public class Favorito extends DefaultEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mosquetao_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Mosquetao mosquetao;

    protected Favorito() {
    }

    public Favorito(Usuario usuario, Mosquetao mosquetao) {
        this.usuario = usuario;
        this.mosquetao = mosquetao;
    }

    public Mosquetao getMosquetao() {
        return mosquetao;
    }
}
