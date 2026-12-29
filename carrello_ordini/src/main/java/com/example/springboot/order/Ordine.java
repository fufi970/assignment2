package com.example.springboot.order;

import com.example.springboot.user.Utente;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ordine")
public class Ordine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_ordine", nullable = false, unique = true, length = 36)
    private String numeroOrdine;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utente_id", nullable = false)
    private Utente utente;

    @Column(nullable = false, length = 30)
    private String stato;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totale;

    @Column(name = "nome_destinatario", nullable = false, length = 100)
    private String nomeDestinatario;

    @Column(name = "cognome_destinatario", nullable = false, length = 100)
    private String cognomeDestinatario;

    @Column(name = "indirizzo_spedizione", nullable = false, length = 255)
    private String indirizzoSpedizione;

    @Column(name = "citta_spedizione", nullable = false, length = 100)
    private String cittaSpedizione;

    @Column(name = "cap_spedizione", nullable = false, length = 5)
    private String capSpedizione;

    @Column(name = "metodo_pagamento", nullable = false, length = 30)
    private String metodoPagamento;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Ordine() {
    }

    public Ordine(
            Utente utente,
            String numeroOrdine,
            String nomeDestinatario,
            String cognomeDestinatario,
            String indirizzoSpedizione,
            String cittaSpedizione,
            String capSpedizione,
            String metodoPagamento
    ) {
        this.utente = utente;
        this.numeroOrdine = numeroOrdine;
        this.stato = "CREATO";
        this.totale = BigDecimal.ZERO.setScale(2);
        this.nomeDestinatario = nomeDestinatario;
        this.cognomeDestinatario = cognomeDestinatario;
        this.indirizzoSpedizione = indirizzoSpedizione;
        this.cittaSpedizione = cittaSpedizione;
        this.capSpedizione = capSpedizione;
        this.metodoPagamento = metodoPagamento;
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

    public String getNumeroOrdine() {
        return numeroOrdine;
    }

    public BigDecimal getTotale() {
        return totale;
    }

    public Long getUtenteId() {
        return utente.getId();
    }

    public String getStato() {
        return stato;
    }

    public String getNomeDestinatario() {
        return nomeDestinatario;
    }

    public String getCognomeDestinatario() {
        return cognomeDestinatario;
    }

    public String getIndirizzoSpedizione() {
        return indirizzoSpedizione;
    }

    public String getCittaSpedizione() {
        return cittaSpedizione;
    }

    public String getCapSpedizione() {
        return capSpedizione;
    }

    public String getMetodoPagamento() {
        return metodoPagamento;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setTotale(BigDecimal totale) {
        this.totale = totale;
    }
}
