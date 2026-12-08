package com.grimorio.api.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "pistas")
public class Pista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "campanha_id")
    private Campanha campanha;

    @Column(nullable = false)
    private String titulo;

    private String origem;
    private String tipo;
    private String status;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    private boolean ocultaDoGrupo;

    @Column(columnDefinition = "LONGTEXT")
    private String checklistJson;
}