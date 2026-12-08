package com.grimorio.api.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.UUID;

@Data
@Entity
@Table(name = "campanhas")
public class Campanha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String sistemaBase;

    @Column(nullable = false)
    private String mestreNome;

    @Column(unique = true, nullable = false, length = 8)
    private String codigoConvite;

    @PrePersist
    public void gerarCodigo() {
        if (this.codigoConvite == null || this.codigoConvite.isBlank()) {
            this.codigoConvite = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
    }
}