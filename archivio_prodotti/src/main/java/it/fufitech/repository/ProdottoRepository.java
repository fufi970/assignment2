package it.fufitech.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import it.fufitech.MongoClientProvider;
import it.fufitech.models.Prodotto;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class ProdottoRepository {

    private final MongoCollection<Document> collection;

    public ProdottoRepository() {
        MongoDatabase database = MongoClientProvider
                .getClient()
                .getDatabase(MongoClientProvider.getDatabaseName());

        this.collection = database.getCollection(
                MongoClientProvider.getCollectionName()
        );
    }

    public List<Prodotto> cerca(
            String id,
            String nome,
            String marca,
            String[] disponibilita
    ) {
        List<Bson> criteri = new ArrayList<>();

        if (id != null && !id.isBlank()) {
            if (!ObjectId.isValid(id)) {
                throw new IllegalArgumentException(
                        "L'id deve essere un ObjectId valido"
                );
            }

            criteri.add(Filters.eq("_id", new ObjectId(id)));
        }

        if (nome != null && !nome.isBlank()) {
            criteri.add(Filters.regex(
                    "nome|descrizione",
                    ".*" + regexEscape(nome.trim()) + ".*",
                    "i"
            ));
        }

        if (marca != null && !marca.isBlank()) {
            criteri.add(Filters.regex(
                    "marca",
                    ".*" + regexEscape(marca.trim()) + ".*",
                    "i"
            ));
        }

        if (disponibilita != null && disponibilita.length > 0) {
            criteri.add(Filters.in("disponibilita", disponibilita));
        }

        Bson filtro = criteri.isEmpty()
                ? new Document()
                : Filters.and(criteri);

        List<Prodotto> prodotti = new ArrayList<>();

        for (Document document : collection.find(filtro)) {
            prodotti.add(toProdotto(document));
        }

        return prodotti;
    }

    private Prodotto toProdotto(Document document) {
        Prodotto prodotto = new Prodotto();

        prodotto.setId(document.getObjectId("_id"));
        prodotto.setNome(document.getString("nome"));
        prodotto.setDescrizione(document.getString("descrizione"));
        prodotto.setPrezzo(document.getDouble("prezzo"));
        prodotto.setMarca(document.getString("marca"));
        prodotto.setImmagine(document.getString("immagine"));
        prodotto.setDisponibilita(
                document.getString("disponibilita")
        );

        return prodotto;
    }

    private String regexEscape(String value) {
        return java.util.regex.Pattern
                .quote(value);
    }
}
