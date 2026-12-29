package com.example.springboot.order;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ordini")
public class OrdineController {

    private final OrdineQueryService ordineQueryService;

    public OrdineController(OrdineQueryService ordineQueryService) {
        this.ordineQueryService = ordineQueryService;
    }

    @GetMapping
    public List<OrdineResponse> elenco(HttpSession session) {
        return ordineQueryService.elenco(utenteId(session));
    }

    @GetMapping("/{id}")
    public OrdineResponse dettaglio(
            @PathVariable Long id,
            HttpSession session
    ) {
        return ordineQueryService.dettaglio(utenteId(session), id);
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
