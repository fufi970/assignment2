package com.example.springboot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
public class CatalogoProdottiController {

    private final RestClient restClient;
    private final String randomProductsUrl;
    private final int randomProductsCount;
    private final String productUrl;

    public CatalogoProdottiController(
            @Value("${catalog.products.random-url}") String randomProductsUrl,
            @Value("${catalog.products.random-count}") int randomProductsCount,
            @Value("${catalog.products.product-url}") String productUrl
    ) {
        this.restClient = RestClient.create();
        this.randomProductsUrl = randomProductsUrl;
        this.randomProductsCount = randomProductsCount;
        this.productUrl = productUrl;
    }

    @GetMapping(value = "/api/prodotti/random", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> prodottiCasuali() {
        try {
            String requestUrl = UriComponentsBuilder
                    .fromUriString(randomProductsUrl)
                    .replaceQueryParam("n", randomProductsCount)
                    .build()
                    .toUriString();

            String xml = restClient.get()
                    .uri(requestUrl)
                    .retrieve()
                    .body(String.class);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_XML)
                    .body(xml);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Il catalogo prodotti non è raggiungibile",
                    exception
            );
        }
    }

    @GetMapping(value = "/api/prodotti", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> prodottiPerCategoria(
            @RequestParam String categoria
    ) {
        if (categoria == null || categoria.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La categoria è obbligatoria"
            );
        }

        try {
            String requestUrl = UriComponentsBuilder
                    .fromUriString(productUrl)
                    .queryParam("categoria", categoria.trim())
                    .build()
                    .toUriString();
            String xml = restClient.get()
                    .uri(requestUrl)
                    .retrieve()
                    .body(String.class);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_XML)
                    .body(xml);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "I prodotti della categoria non sono raggiungibili dal catalogo",
                    exception
            );
        }
    }

    @GetMapping(value = "/api/prodotti/{id}", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> prodotto(@PathVariable String id) {
        if (!id.matches("[0-9a-fA-F]{24}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "L'id del prodotto non è valido"
            );
        }

        try {
            String requestUrl = UriComponentsBuilder
                    .fromUriString(productUrl)
                    .pathSegment(id)
                    .build()
                    .toUriString();

            String xml = restClient.get()
                    .uri(requestUrl)
                    .retrieve()
                    .body(String.class);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_XML)
                    .body(xml);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Il prodotto non è raggiungibile dal catalogo",
                    exception
            );
        }
    }
}
