package com.example.springboot.order;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ordini")
public class OrdineXmlController {

    private final OrdineXmlService ordineXmlService;

    public OrdineXmlController(OrdineXmlService ordineXmlService) {
        this.ordineXmlService = ordineXmlService;
    }

    @GetMapping(value = "/{id}/xml", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> dettaglioXml(
            @PathVariable Long id,
            HttpSession session
    ) {
        Object utenteId = session.getAttribute("utenteId");
        if (!(utenteId instanceof Number number)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "È necessario effettuare il login"
            );
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_XML)
                .body(ordineXmlService.dettaglio(number.longValue(), id));
    }
}
