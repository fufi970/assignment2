package com.example.springboot.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ordine_righe")
public class OrdineRiga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordine_id", nullable = false)
    private Ordine ordine;

    @Column(name = "prodotto_id", nullable = false, length = 24)
    private String prodottoId;

    @Column(name = "nome_prodotto", nullable = false, length = 255)
    private String nomeProdotto;

    @Column(name = "prezzo_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal prezzoUnitario;

    @Column(nullable = false)
    private int quantita;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotale;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected OrdineRiga() {
    }

    public OrdineRiga(
            Ordine ordine,
            String prodottoId,
            String nomeProdotto,
            BigDecimal prezzoUnitario,
            int quantita,
            BigDecimal subtotale
    ) {
        this.ordine = ordine;
        this.prodottoId = prodottoId;
        this.nomeProdotto = nomeProdotto;
        this.prezzoUnitario = prezzoUnitario;
        this.quantita = quantita;
        this.subtotale = subtotale;
    }

    public Long getId() {
        return id;
    }

    public String getProdottoId() {
        return prodottoId;
    }

    public String getNomeProdotto() {
        return nomeProdotto;
    }

    public BigDecimal getPrezzoUnitario() {
        return prezzoUnitario;
    }

    public int getQuantita() {
        return quantita;
    }

    public BigDecimal getSubtotale() {
        return subtotale;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
