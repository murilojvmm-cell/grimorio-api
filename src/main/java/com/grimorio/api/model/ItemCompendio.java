package com.grimorio.api.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "compendio_campanha")
public class ItemCompendio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "campanha_id")
    private Campanha campanha;

    @Column(nullable = false)
    private String categoria;

    @Column(nullable = false)
    private String nome;

    private String formula;

    @Column(columnDefinition = "TEXT")
    private String descricao;
}