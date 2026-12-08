package com.grimorio.api.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "historico_rolagens")
public class RolagemHistorico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "campanha_id")
    private Campanha campanha;

    private String personagem;
    private String rotulo;
    private String formula;
    private String dadosRolados;
    private int total;
    private String faixa2d6;

    private LocalDateTime criadoEm = LocalDateTime.now();
}