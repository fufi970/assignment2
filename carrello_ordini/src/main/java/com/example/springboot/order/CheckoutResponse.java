package com.example.springboot.order;

import java.math.BigDecimal;

public record CheckoutResponse(
        Long ordineId,
        String numeroOrdine,
        BigDecimal totale
) {
}
