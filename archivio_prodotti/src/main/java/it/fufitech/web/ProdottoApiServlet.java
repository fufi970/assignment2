package it.fufitech.web;

import it.fufitech.models.Prodotto;
import it.fufitech.repository.ProdottoRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.bson.types.ObjectId;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/** API pubblica per il recupero dei dati di un prodotto in formato XML. */
@WebServlet("/api/prodotti/*")
public class ProdottoApiServlet extends HttpServlet {

    private ProdottoRepository repository;

    @Override
    public void init() {
        repository = new ProdottoRepository();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/xml");
        response.setCharacterEncoding("UTF-8");

        String id = estraiId(request.getPathInfo());
        if (id == null && request.getPathInfo() == null) {
            String categoria = request.getParameter("categoria");
            if (categoria == null || categoria.isBlank()) {
                rispostaErrore(response, HttpServletResponse.SC_BAD_REQUEST,
                        "Il parametro categoria è obbligatorio.");
                return;
            }
            try {
                scriviProdotti(response, repository.cerca(null, null, null, categoria, null));
            } catch (RuntimeException exception) {
                getServletContext().log("Errore durante il recupero dei prodotti", exception);
                rispostaErrore(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Errore durante il collegamento al database.");
            }
            return;
        }
        if (id == null || !ObjectId.isValid(id)) {
            rispostaErrore(response, HttpServletResponse.SC_BAD_REQUEST,
                    "L'id del prodotto non è valido.");
            return;
        }

        try {
            Prodotto prodotto = repository.trovaPerId(new ObjectId(id));
            if (prodotto == null) {
                rispostaErrore(response, HttpServletResponse.SC_NOT_FOUND,
                        "Prodotto non trovato.");
                return;
            }

            response.setStatus(HttpServletResponse.SC_OK);
            try (PrintWriter writer = response.getWriter()) {
                writer.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
                writer.println("<prodotto>");
                elemento(writer, "id", prodotto.getId());
                elemento(writer, "nome", prodotto.getNome());
                elemento(writer, "descrizione", prodotto.getDescrizione());
                elemento(writer, "prezzo", prodotto.getPrezzo());
                elemento(writer, "marca", prodotto.getMarca());
                elemento(writer, "categoria", prodotto.getCategoria());
                elemento(writer, "immagine", prodotto.getImmagine());
                elemento(writer, "disponibilita", prodotto.getDisponibilita());
                writer.println("</prodotto>");
            }
        } catch (RuntimeException exception) {
            getServletContext().log("Errore durante il recupero del prodotto", exception);
            rispostaErrore(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Errore durante il collegamento al database.");
        }
    }

    private void scriviProdotti(HttpServletResponse response, List<Prodotto> prodotti)
            throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        try (PrintWriter writer = response.getWriter()) {
            writer.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
            writer.println("<prodotti>");
            for (Prodotto prodotto : prodotti) {
                writer.println("    <prodotto>");
                elemento(writer, "id", prodotto.getId());
                elemento(writer, "nome", prodotto.getNome());
                elemento(writer, "descrizione", prodotto.getDescrizione());
                elemento(writer, "prezzo", prodotto.getPrezzo());
                elemento(writer, "marca", prodotto.getMarca());
                elemento(writer, "categoria", prodotto.getCategoria());
                elemento(writer, "immagine", prodotto.getImmagine());
                elemento(writer, "disponibilita", prodotto.getDisponibilita());
                writer.println("    </prodotto>");
            }
            writer.println("</prodotti>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Il metodo HTTP richiesto non è supportato.");
    }

    private String estraiId(String pathInfo) {
        if (pathInfo == null || pathInfo.length() <= 1) {
            return null;
        }
        String id = pathInfo.substring(1);
        return id.contains("/") ? null : id.trim();
    }

    private void rispostaErrore(HttpServletResponse response, int status, String messaggio)
            throws IOException {
        response.setStatus(status);
        try (PrintWriter writer = response.getWriter()) {
            writer.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
            writer.println("<errore>");
            elemento(writer, "codice", status);
            elemento(writer, "messaggio", messaggio);
            writer.println("</errore>");
        }
    }

    private void elemento(PrintWriter writer, String nome, Object valore) {
        String contenuto = valore == null ? "" : escapeXml(String.valueOf(valore));
        writer.println("    <" + nome + ">" + contenuto + "</" + nome + ">");
    }

    private String escapeXml(String valore) {
        return valore
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
