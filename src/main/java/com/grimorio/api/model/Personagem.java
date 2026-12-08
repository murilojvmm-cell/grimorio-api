package com.grimorio.api.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "personagens")
public class Personagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "campanha_id")
    private Campanha campanha;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String tipo;

    private String donoNome;
    private int pvAtual;
    private int pvMax;
    private String recursoNome;
    private int recursoAtual;
    private int recursoMax;
    private int iniciativa;

    @Column(columnDefinition = "TEXT")
    private String notaMestre;

    @Column(columnDefinition = "LONGTEXT")
    private String dadosJson;
}