package com.example.springboot.order;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CheckoutRequest(
        @NotBlank @Size(max = 100)
        String nome,

        @NotBlank @Size(max = 100)
        String cognome,

        @NotBlank @Size(max = 255)
        String indirizzo,

        @NotBlank @Size(max = 100)
        String citta,

        @NotBlank @Pattern(regexp = "[0-9]{5}")
        String cap,

        @NotBlank @Pattern(regexp = "CARTA|CONTRASSEGNO")
        String pagamento
) {
}
