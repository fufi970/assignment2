package com.example.springboot.cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AggiornaQuantitaCarrelloRigaRequest(
        @NotNull(message = "La quantità è obbligatoria")
        @Min(value = 1, message = "La quantità deve essere almeno 1")
        Integer quantita
) {
}
