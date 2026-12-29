package com.example.springboot.order;

import org.springframework.stereotype.Service;

@Service
public class OrdineXmlService {

    private final OrdineQueryService ordineQueryService;

    public OrdineXmlService(OrdineQueryService ordineQueryService) {
        this.ordineQueryService = ordineQueryService;
    }

    public String dettaglio(Long utenteId, Long ordineId) {
        OrdineResponse ordine = ordineQueryService.dettaglio(utenteId, ordineId);
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<ordine>\n");
        elemento(xml, "id", ordine.id());
        elemento(xml, "numeroOrdine", ordine.numeroOrdine());
        elemento(xml, "data", ordine.createdAt());
        elemento(xml, "stato", ordine.stato());
        elemento(xml, "totale", ordine.totale());
        elemento(xml, "nomeDestinatario", ordine.nomeDestinatario());
        elemento(xml, "cognomeDestinatario", ordine.cognomeDestinatario());
        elemento(xml, "indirizzoSpedizione", ordine.indirizzoSpedizione());
        elemento(xml, "cittaSpedizione", ordine.cittaSpedizione());
        elemento(xml, "capSpedizione", ordine.capSpedizione());
        elemento(xml, "metodoPagamento", ordine.metodoPagamento());
        for (OrdineRigaResponse riga : ordine.righe()) {
            xml.append("    <elemento>\n");
            elemento(xml, "idRiga", riga.id(), 8);
            elemento(xml, "idProdotto", riga.prodottoId(), 8);
            elemento(xml, "nome", riga.nomeProdotto(), 8);
            elemento(xml, "prezzoUnitario", riga.prezzoUnitario(), 8);
            elemento(xml, "quantita", riga.quantita(), 8);
            elemento(xml, "subtotale", riga.subtotale(), 8);
            xml.append("    </elemento>\n");
        }
        xml.append("</ordine>\n");
        return xml.toString();
    }

    private void elemento(StringBuilder xml, String nome, Object valore) {
        elemento(xml, nome, valore, 4);
    }

    private void elemento(StringBuilder xml, String nome, Object valore, int spazi) {
        xml.append(" ".repeat(spazi))
                .append('<').append(nome).append('>')
                .append(escapeXml(valore))
                .append("</").append(nome).append(">\n");
    }

    private String escapeXml(Object valore) {
        if (valore == null) return "";
        return String.valueOf(valore)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
