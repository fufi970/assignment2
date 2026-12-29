package it.fufitech.models;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProdottoTest {
    @Test
    void conservaTuttiIValoriDelProdotto() {
        Prodotto prodotto = new Prodotto();
        ObjectId id = new ObjectId();
        prodotto.setId(id);
        prodotto.setNome("Lampada Alba");
        prodotto.setDescrizione("Lampada da tavolo");
        prodotto.setPrezzo(49.90);
        prodotto.setMarca("Casa Viva");
        prodotto.setCategoria("Lampade");
        prodotto.setDisponibilita("Disponibile");

        assertEquals(id, prodotto.getId());
        assertEquals("Lampada Alba", prodotto.getNome());
        assertEquals("Lampada da tavolo", prodotto.getDescrizione());
        assertEquals(49.90, prodotto.getPrezzo());
        assertEquals("Casa Viva", prodotto.getMarca());
        assertEquals("Lampade", prodotto.getCategoria());
        assertEquals("Disponibile", prodotto.getDisponibilita());
    }
}
