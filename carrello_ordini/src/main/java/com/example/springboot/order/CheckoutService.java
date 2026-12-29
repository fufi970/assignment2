package com.example.springboot.order;

import com.example.springboot.catalog.CatalogoProdotto;
import com.example.springboot.catalog.CatalogoProdottoClient;
import com.example.springboot.cart.Carrello;
import com.example.springboot.cart.CarrelloRepository;
import com.example.springboot.cart.CarrelloRiga;
import com.example.springboot.cart.CarrelloRigaRepository;
import com.example.springboot.user.Utente;
import com.example.springboot.user.UtenteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class CheckoutService {

    private final UtenteRepository utenteRepository;
    private final CarrelloRepository carrelloRepository;
    private final CarrelloRigaRepository carrelloRigaRepository;
    private final OrdineRepository ordineRepository;
    private final OrdineRigaRepository ordineRigaRepository;
    private final CatalogoProdottoClient catalogoProdottoClient;

    public CheckoutService(
            UtenteRepository utenteRepository,
            CarrelloRepository carrelloRepository,
            CarrelloRigaRepository carrelloRigaRepository,
            OrdineRepository ordineRepository,
            OrdineRigaRepository ordineRigaRepository,
            CatalogoProdottoClient catalogoProdottoClient
    ) {
        this.utenteRepository = utenteRepository;
        this.carrelloRepository = carrelloRepository;
        this.carrelloRigaRepository = carrelloRigaRepository;
        this.ordineRepository = ordineRepository;
        this.ordineRigaRepository = ordineRigaRepository;
        this.catalogoProdottoClient = catalogoProdottoClient;
    }

    @Transactional
    public CheckoutResponse conferma(Long utenteId, CheckoutRequest request) {
        Utente utente = utenteRepository.findById(utenteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utente non trovato"
                ));
        Carrello carrello = carrelloRepository.findByUtente_Id(utenteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Il carrello dell'utente non è stato trovato"
                ));
        List<CarrelloRiga> righeCarrello = carrelloRigaRepository
                .findAllByCarrello_IdOrderByIdAsc(carrello.getId());

        if (righeCarrello.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Il carrello è vuoto"
            );
        }

        Ordine ordine = new Ordine(
                utente,
                UUID.randomUUID().toString(),
                request.nome().trim(),
                request.cognome().trim(),
                request.indirizzo().trim(),
                request.citta().trim(),
                request.cap().trim(),
                request.pagamento().trim().toUpperCase(Locale.ROOT)
        );
        ordineRepository.saveAndFlush(ordine);

        BigDecimal totale = BigDecimal.ZERO.setScale(2);
        for (CarrelloRiga rigaCarrello : righeCarrello) {
            CatalogoProdotto prodotto = catalogoProdottoClient.recupera(
                    rigaCarrello.getProdottoId()
            );
            BigDecimal prezzo = prodotto.prezzo().setScale(2, RoundingMode.HALF_UP);
            BigDecimal subtotale = prezzo
                    .multiply(BigDecimal.valueOf(rigaCarrello.getQuantita()))
                    .setScale(2, RoundingMode.HALF_UP);

            ordineRigaRepository.save(new OrdineRiga(
                    ordine,
                    rigaCarrello.getProdottoId(),
                    prodotto.nome(),
                    prezzo,
                    rigaCarrello.getQuantita(),
                    subtotale
            ));
            totale = totale.add(subtotale);
        }

        ordine.setTotale(totale.setScale(2, RoundingMode.HALF_UP));
        ordineRepository.saveAndFlush(ordine);
        carrelloRigaRepository.deleteAll(righeCarrello);
        carrelloRigaRepository.flush();

        return new CheckoutResponse(
                ordine.getId(),
                ordine.getNumeroOrdine(),
                ordine.getTotale()
        );
    }
}
