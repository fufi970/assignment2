package com.example.springboot.catalog;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.math.BigDecimal;

@Service
public class CatalogoProdottoClient {

    private final RestClient restClient = RestClient.create();
    private final String productUrl;

    public CatalogoProdottoClient(
            @Value("${catalog.products.product-url}") String productUrl
    ) {
        this.productUrl = productUrl;
    }

    public CatalogoProdotto recupera(String prodottoId) {
        try {
            String url = UriComponentsBuilder
                    .fromUriString(productUrl)
                    .pathSegment(prodottoId)
                    .build()
                    .toUriString();
            String xml = restClient.get().uri(url).retrieve().body(String.class);
            return parse(xml, prodottoId);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Impossibile recuperare il prodotto dal catalogo",
                    exception
            );
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Risposta non valida dal catalogo prodotti",
                    exception
            );
        }
    }

    private CatalogoProdotto parse(String xml, String prodottoId) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);

        Document document = factory.newDocumentBuilder()
                .parse(new InputSource(new StringReader(xml)));
        Element product = (Element) document.getElementsByTagName("prodotto").item(0);
        if (product == null) {
            throw new IllegalArgumentException("Prodotto non trovato");
        }

        return new CatalogoProdotto(
                text(product, "id", prodottoId),
                text(product, "nome", "Prodotto"),
                new BigDecimal(text(product, "prezzo", "0"))
        );
    }

    private String text(Element parent, String tag, String fallback) {
        var nodes = parent.getElementsByTagName(tag);
        return nodes.getLength() == 0
                ? fallback
                : nodes.item(0).getTextContent().trim();
    }
}
