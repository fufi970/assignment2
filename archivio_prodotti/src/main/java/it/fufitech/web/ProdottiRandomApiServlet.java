package it.fufitech.web;

import it.fufitech.models.Prodotto;
import it.fufitech.repository.ProdottoRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/** API pubblica per il recupero casuale di prodotti in formato XML. */
@WebServlet("/api/prodotti/random")
public class ProdottiRandomApiServlet extends HttpServlet {

    private static final int QUANTITA_MASSIMA = 100;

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

        Integer quantita = parseQuantita(request.getParameter("n"));
        if (quantita == null) {
            rispostaErrore(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Il parametro n deve essere un numero intero compreso tra 1 e "
                            + QUANTITA_MASSIMA + ".");
            return;
        }

        try {
            List<Prodotto> prodotti = repository.casuali(quantita);
            response.setStatus(HttpServletResponse.SC_OK);
            try (PrintWriter writer = response.getWriter()) {
                writer.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
                writer.println("<prodotti>");
                for (Prodotto prodotto : prodotti) {
                    scriviProdotto(writer, prodotto);
                }
                writer.println("</prodotti>");
            }
        } catch (RuntimeException exception) {
            getServletContext().log("Errore durante il recupero casuale dei prodotti", exception);
            rispostaErrore(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Errore durante il collegamento al database.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Il metodo HTTP richiesto non è supportato.");
    }

    private Integer parseQuantita(String valore) {
        if (valore == null || valore.isBlank()) {
            return null;
        }
        try {
            int quantita = Integer.parseInt(valore.trim());
            return quantita >= 1 && quantita <= QUANTITA_MASSIMA ? quantita : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void scriviProdotto(PrintWriter writer, Prodotto prodotto) {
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
        writer.println("        <" + nome + ">" + contenuto + "</" + nome + ">");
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
