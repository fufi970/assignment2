package com.example.springboot.order;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrdineQueryService {

    private final OrdineRepository ordineRepository;
    private final OrdineRigaRepository ordineRigaRepository;

    public OrdineQueryService(
            OrdineRepository ordineRepository,
            OrdineRigaRepository ordineRigaRepository
    ) {
        this.ordineRepository = ordineRepository;
        this.ordineRigaRepository = ordineRigaRepository;
    }

    @Transactional(readOnly = true)
    public List<OrdineResponse> elenco(Long utenteId) {
        return ordineRepository.findAllByUtente_IdOrderByCreatedAtDesc(utenteId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrdineResponse dettaglio(Long utenteId, Long ordineId) {
        Ordine ordine = ordineRepository.findByIdAndUtente_Id(ordineId, utenteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ordine non trovato"
                ));
        return toResponse(ordine);
    }

    private OrdineResponse toResponse(Ordine ordine) {
        List<OrdineRigaResponse> righe = ordineRigaRepository
                .findAllByOrdine_IdOrderByIdAsc(ordine.getId())
                .stream()
                .map(riga -> new OrdineRigaResponse(
                        riga.getId(),
                        riga.getProdottoId(),
                        riga.getNomeProdotto(),
                        riga.getPrezzoUnitario(),
                        riga.getQuantita(),
                        riga.getSubtotale()
                ))
                .toList();

        return new OrdineResponse(
                ordine.getId(),
                ordine.getNumeroOrdine(),
                ordine.getStato(),
                ordine.getTotale(),
                ordine.getNomeDestinatario(),
                ordine.getCognomeDestinatario(),
                ordine.getIndirizzoSpedizione(),
                ordine.getCittaSpedizione(),
                ordine.getCapSpedizione(),
                ordine.getMetodoPagamento(),
                ordine.getCreatedAt(),
                righe
        );
    }
}
