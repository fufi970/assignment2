package com.example.springboot.user;

import com.example.springboot.cart.Carrello;
import com.example.springboot.cart.CarrelloRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RegistrazioneService {

    private final UtenteRepository utenteRepository;
    private final CarrelloRepository carrelloRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrazioneService(UtenteRepository utenteRepository,
                                CarrelloRepository carrelloRepository,
                                PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.carrelloRepository = carrelloRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegistrazioneResponse registra(RegistrazioneRequest request) {
        String email = request.email().trim().toLowerCase();

        if (utenteRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esiste già un account con questa email"
            );
        }

        Utente utente = new Utente(
                request.nome().trim(),
                request.cognome().trim(),
                email,
                passwordEncoder.encode(request.password())
        );

        try {
            Utente utenteSalvato = utenteRepository.saveAndFlush(utente);
            Carrello carrello = carrelloRepository.save(new Carrello(utenteSalvato));

            return new RegistrazioneResponse(
                    utenteSalvato.getId(),
                    carrello.getId(),
                    utenteSalvato.getNome(),
                    utenteSalvato.getCognome(),
                    utenteSalvato.getEmail()
            );
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Non è stato possibile registrare l'email indicata"
            );
        }
    }
}
