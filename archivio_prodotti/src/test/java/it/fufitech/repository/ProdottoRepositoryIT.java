package it.fufitech.repository;

import it.fufitech.models.Prodotto;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProdottoRepositoryIT {
    @Test
    void esegueCrudERicercaSuMongoDB() {
        Assumptions.assumeTrue(Boolean.getBoolean("mongodb.integration"));
        ProdottoRepository repository = new ProdottoRepository();
        Prodotto prodotto = new Prodotto();
        prodotto.setId(new ObjectId());
        prodotto.setNome("Test automatico");
        prodotto.setDescrizione("Prodotto per test CRUD");
        prodotto.setPrezzo(1.0);
        prodotto.setMarca("Marca test");
        prodotto.setCategoria("Categoria test");
        prodotto.setDisponibilita("Disponibile");

        repository.inserisci(prodotto);
        try {
            assertNotNull(repository.trovaPerId(prodotto.getId()));
            assertFalse(repository.cercaGlobale("Prodotto per test CRUD").isEmpty());
            prodotto.setNome("Test automatico modificato");
            repository.aggiorna(prodotto);
            assertEquals("Test automatico modificato", repository.trovaPerId(prodotto.getId()).getNome());
        } finally {
            repository.elimina(prodotto.getId());
        }
        assertNull(repository.trovaPerId(prodotto.getId()));
    }
}
