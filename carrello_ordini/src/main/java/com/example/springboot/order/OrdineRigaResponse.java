package com.example.springboot.order;

import java.math.BigDecimal;

public record OrdineRigaResponse(
        Long id,
        String prodottoId,
        String nomeProdotto,
        BigDecimal prezzoUnitario,
        int quantita,
        BigDecimal subtotale
) {
}
