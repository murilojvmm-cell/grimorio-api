package com.grimorio.api.repository;

import com.grimorio.api.model.RolagemHistorico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RolagemRepository extends JpaRepository<RolagemHistorico, Long> {
    List<RolagemHistorico> findTop20ByCampanhaIdOrderByCriadoEmDesc(Long campanhaId);
}