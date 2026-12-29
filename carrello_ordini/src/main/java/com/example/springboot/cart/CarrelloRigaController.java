package com.example.springboot.cart;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/carrello")
public class CarrelloRigaController {

    private final CarrelloRigaService carrelloRigaService;

    public CarrelloRigaController(CarrelloRigaService carrelloRigaService) {
        this.carrelloRigaService = carrelloRigaService;
    }

    @GetMapping("/righe")
    public List<AggiungiCarrelloRigaResponse> elenco(HttpSession session) {
        return carrelloRigaService.elenco(utenteId(session));
    }

    @PostMapping("/righe")
    public ResponseEntity<AggiungiCarrelloRigaResponse> aggiungi(
            @Valid @RequestBody AggiungiCarrelloRigaRequest request,
            HttpSession session
    ) {
        AggiungiCarrelloRigaResponse response = carrelloRigaService.aggiungi(
                utenteId(session),
                request.prodottoId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/righe/{prodottoId}")
    public AggiungiCarrelloRigaResponse aggiornaQuantita(
            @PathVariable String prodottoId,
            @Valid @RequestBody AggiornaQuantitaCarrelloRigaRequest request,
            HttpSession session
    ) {
        return carrelloRigaService.aggiornaQuantita(
                utenteId(session),
                prodottoId,
                request.quantita()
        );
    }

    @DeleteMapping("/righe/{prodottoId}")
    public ResponseEntity<Void> elimina(
            @PathVariable String prodottoId,
            HttpSession session
    ) {
        carrelloRigaService.elimina(utenteId(session), prodottoId);
        return ResponseEntity.noContent().build();
    }

    private Long utenteId(HttpSession session) {
        Object utenteId = session.getAttribute("utenteId");
        if (!(utenteId instanceof Number number)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "È necessario effettuare il login"
            );
        }
        return number.longValue();
    }
}
