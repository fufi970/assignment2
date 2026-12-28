package com.example.springboot.user;

public record RegistrazioneResponse(
        Long utenteId,
        Long carrelloId,
        String nome,
        String cognome,
        String email
) {
}
