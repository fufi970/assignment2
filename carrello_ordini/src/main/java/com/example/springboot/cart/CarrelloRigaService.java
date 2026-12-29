package com.example.springboot.cart;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class CarrelloRigaService {

    private final CarrelloRepository carrelloRepository;
    private final CarrelloRigaRepository carrelloRigaRepository;

    public CarrelloRigaService(
            CarrelloRepository carrelloRepository,
            CarrelloRigaRepository carrelloRigaRepository
    ) {
        this.carrelloRepository = carrelloRepository;
        this.carrelloRigaRepository = carrelloRigaRepository;
    }

    @Transactional
    public AggiungiCarrelloRigaResponse aggiungi(Long utenteId, String prodottoId) {
        String prodottoIdNormalizzato = prodottoId.trim().toLowerCase(Locale.ROOT);
        Carrello carrello = carrelloRepository.findByUtente_Id(utenteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Il carrello dell'utente non è stato trovato"
                ));

        if (carrelloRigaRepository.existsByCarrello_IdAndProdottoId(
                carrello.getId(), prodottoIdNormalizzato
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Il prodotto è già presente nel carrello"
            );
        }

        try {
            CarrelloRiga riga = carrelloRigaRepository.saveAndFlush(
                    new CarrelloRiga(carrello, prodottoIdNormalizzato)
            );
            return new AggiungiCarrelloRigaResponse(
                    riga.getId(),
                    carrello.getId(),
                    riga.getProdottoId(),
                    riga.getQuantita()
            );
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Il prodotto è già presente nel carrello",
                    exception
            );
        }
    }

    @Transactional(readOnly = true)
    public List<AggiungiCarrelloRigaResponse> elenco(Long utenteId) {
        Carrello carrello = carrelloRepository.findByUtente_Id(utenteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Il carrello dell'utente non è stato trovato"
                ));

        return carrelloRigaRepository.findAllByCarrello_IdOrderByIdAsc(carrello.getId())
                .stream()
                .map(riga -> new AggiungiCarrelloRigaResponse(
                        riga.getId(),
                        carrello.getId(),
                        riga.getProdottoId(),
                        riga.getQuantita()
                ))
                .toList();
    }

    @Transactional
    public AggiungiCarrelloRigaResponse aggiornaQuantita(
            Long utenteId,
            String prodottoId,
            int quantita
    ) {
        CarrelloRiga riga = trovaRiga(utenteId, prodottoId);
        riga.setQuantita(quantita);
        CarrelloRiga rigaAggiornata = carrelloRigaRepository.saveAndFlush(riga);
        return toResponse(rigaAggiornata);
    }

    @Transactional
    public void elimina(Long utenteId, String prodottoId) {
        CarrelloRiga riga = trovaRiga(utenteId, prodottoId);
        carrelloRigaRepository.delete(riga);
    }

    private CarrelloRiga trovaRiga(Long utenteId, String prodottoId) {
        Carrello carrello = carrelloRepository.findByUtente_Id(utenteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Il carrello dell'utente non è stato trovato"
                ));
        String prodottoIdNormalizzato = prodottoId.trim().toLowerCase(Locale.ROOT);
        return carrelloRigaRepository.findByCarrello_IdAndProdottoId(
                        carrello.getId(), prodottoIdNormalizzato
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Il prodotto non è presente nel carrello"
                ));
    }

    private AggiungiCarrelloRigaResponse toResponse(CarrelloRiga riga) {
        return new AggiungiCarrelloRigaResponse(
                riga.getId(),
                riga.getCarrelloId(),
                riga.getProdottoId(),
                riga.getQuantita()
        );
    }
}
