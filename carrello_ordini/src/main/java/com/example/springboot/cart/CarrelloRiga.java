package com.example.springboot.cart;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "carrello_righe",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_carrello_prodotto",
                columnNames = {"carrello_id", "prodotto_id"}
        )
)
public class CarrelloRiga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carrello_id", nullable = false)
    private Carrello carrello;

    @Column(name = "prodotto_id", nullable = false, length = 24)
    private String prodottoId;

    @Column(name = "quantita", nullable = false)
    private int quantita;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected CarrelloRiga() {
    }

    public CarrelloRiga(Carrello carrello, String prodottoId) {
        this.carrello = carrello;
        this.prodottoId = prodottoId;
        this.quantita = 1;
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getProdottoId() {
        return prodottoId;
    }

    public Long getCarrelloId() {
        return carrello.getId();
    }

    public int getQuantita() {
        return quantita;
    }

    public void setQuantita(int quantita) {
        this.quantita = quantita;
    }
}
