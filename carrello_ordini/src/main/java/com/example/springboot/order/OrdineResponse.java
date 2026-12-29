package com.example.springboot.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrdineResponse(
        Long id,
        String numeroOrdine,
        String stato,
        BigDecimal totale,
        String nomeDestinatario,
        String cognomeDestinatario,
        String indirizzoSpedizione,
        String cittaSpedizione,
        String capSpedizione,
        String metodoPagamento,
        LocalDateTime createdAt,
        List<OrdineRigaResponse> righe
) {
}
