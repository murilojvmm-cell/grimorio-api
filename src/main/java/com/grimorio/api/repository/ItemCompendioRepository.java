package com.grimorio.api.repository;

import com.grimorio.api.model.ItemCompendio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemCompendioRepository extends JpaRepository<ItemCompendio, Long> {
    List<ItemCompendio> findByCampanhaId(Long campanhaId);
}