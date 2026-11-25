package org.acme.repository;

import java.util.List;

import org.acme.model.Pix;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped 
public class PixRepository implements PanacheRepository<Pix> {
    // public List<Pix> findByCodigoPg()
}
