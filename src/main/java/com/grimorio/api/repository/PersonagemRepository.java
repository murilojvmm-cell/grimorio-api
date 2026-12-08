package com.grimorio.api.repository;

import com.grimorio.api.model.Personagem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PersonagemRepository extends JpaRepository<Personagem, Long> {
    List<Personagem> findByCampanhaId(Long campanhaId);
}