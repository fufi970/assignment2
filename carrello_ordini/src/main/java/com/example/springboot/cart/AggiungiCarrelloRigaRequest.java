package com.example.springboot.cart;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AggiungiCarrelloRigaRequest(
        @NotBlank(message = "L'id del prodotto è obbligatorio")
        @Pattern(
                regexp = "[0-9a-fA-F]{24}",
                message = "L'id del prodotto deve essere un ObjectId MongoDB valido"
        )
        String prodottoId
) {
}
