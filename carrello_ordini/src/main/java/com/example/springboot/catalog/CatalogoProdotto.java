package com.example.springboot.catalog;

import java.math.BigDecimal;

public record CatalogoProdotto(
        String id,
        String nome,
        BigDecimal prezzo
) {
}
