package com.example.springboot.cart;

public record AggiungiCarrelloRigaResponse(
        Long rigaId,
        Long carrelloId,
        String prodottoId,
        int quantita
) {
}
