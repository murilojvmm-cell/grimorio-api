package com.grimorio.api.repository;

import com.grimorio.api.model.Pista;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PistaRepository extends JpaRepository<Pista, Long> {
    List<Pista> findByCampanhaIdOrderByIdDesc(Long campanhaId);
}