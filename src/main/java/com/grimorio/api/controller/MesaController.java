package com.grimorio.api.controller;

import com.grimorio.api.model.*;
import com.grimorio.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mesas")
@RequiredArgsConstructor
public class MesaController {

    private final CampanhaRepository campanhaRepo;
    private final PersonagemRepository personagemRepo;
    private final PistaRepository pistaRepo;
    private final ItemCompendioRepository compendioRepo;
    private final RolagemRepository rolagemRepo;

    @PostMapping
    public Campanha criarCampanha(@RequestBody Campanha campanha) {
        return campanhaRepo.save(campanha);
    }

    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<Campanha> entrarPorCodigo(@PathVariable String codigo) {
        return campanhaRepo.findByCodigoConvite(codigo.toUpperCase())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{campanhaId}/estado")
    public Map<String, Object> buscarEstadoMesa(@PathVariable Long campanhaId) {
        return Map.of(
                "personagens", personagemRepo.findByCampanhaId(campanhaId),
                "pistas", pistaRepo.findByCampanhaIdOrderByIdDesc(campanhaId),
                "compendio", compendioRepo.findByCampanhaId(campanhaId),
                "rolagens", rolagemRepo.findTop20ByCampanhaIdOrderByCriadoEmDesc(campanhaId)
        );
    }

    @PostMapping("/{campanhaId}/personagens")
    public ResponseEntity<Personagem> salvarPersonagem(
            @PathVariable Long campanhaId,
            @RequestBody Personagem personagem
    ) {
        return campanhaRepo.findById(campanhaId).map(campanha -> {
            personagem.setCampanha(campanha);
            return ResponseEntity.ok(personagemRepo.save(personagem));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/personagens/{id}")
    public ResponseEntity<Void> deletarPersonagem(@PathVariable Long id) {
        personagemRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{campanhaId}/pistas")
    public ResponseEntity<Pista> salvarPista(
            @PathVariable Long campanhaId,
            @RequestBody Pista pista
    ) {
        return campanhaRepo.findById(campanhaId).map(campanha -> {
            pista.setCampanha(campanha);
            return ResponseEntity.ok(pistaRepo.save(pista));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/pistas/{id}/revelar")
    public ResponseEntity<Pista> revelarPista(@PathVariable Long id) {
        return pistaRepo.findById(id).map(pista -> {
            pista.setOcultaDoGrupo(false);
            return ResponseEntity.ok(pistaRepo.save(pista));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/pistas/{id}")
    public ResponseEntity<Void> deletarPista(@PathVariable Long id) {
        pistaRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{campanhaId}/compendio")
    public ResponseEntity<ItemCompendio> salvarItemCompendio(
            @PathVariable Long campanhaId,
            @RequestBody ItemCompendio item
    ) {
        return campanhaRepo.findById(campanhaId).map(campanha -> {
            item.setCampanha(campanha);
            return ResponseEntity.ok(compendioRepo.save(item));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{campanhaId}/rolagens")
    public ResponseEntity<RolagemHistorico> registrarRolagem(
            @PathVariable Long campanhaId,
            @RequestBody RolagemHistorico rolagem
    ) {
        return campanhaRepo.findById(campanhaId).map(campanha -> {
            rolagem.setCampanha(campanha);
            return ResponseEntity.ok(rolagemRepo.save(rolagem));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{campanhaId}/rolagens")
    public ResponseEntity<Void> limparHistoricoRolagens(@PathVariable Long campanhaId) {
        List<RolagemHistorico> todas = rolagemRepo.findTop20ByCampanhaIdOrderByCriadoEmDesc(campanhaId);
        while (!todas.isEmpty()) {
            rolagemRepo.deleteAll(todas);
            todas = rolagemRepo.findTop20ByCampanhaIdOrderByCriadoEmDesc(campanhaId);
        }
        return ResponseEntity.noContent().build();
    }
}