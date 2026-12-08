package com.grimorio.api.repository;

import com.grimorio.api.model.Campanha;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CampanhaRepository extends JpaRepository<Campanha, Long> {
    Optional<Campanha> findByCodigoConvite(String codigoConvite);
}
