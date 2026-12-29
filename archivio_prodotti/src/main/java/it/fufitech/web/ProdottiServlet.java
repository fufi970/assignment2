
package it.fufitech.web;

import it.fufitech.models.Prodotto;
import it.fufitech.repository.ProdottoRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.Part;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.List;
import org.bson.types.ObjectId;

@WebServlet("/prodotti/*")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class ProdottiServlet extends HttpServlet {

    private ProdottoRepository repository;

    @Override
    public void init() {
        repository = new ProdottoRepository();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (!autorizzato(request, response)) return;
        if ("/nuovo".equals(request.getPathInfo())) {
            nuovo(request, response);
            return;
        }
        if ("/modifica".equals(request.getPathInfo())) {
            modifica(request, response);
            return;
        }
        if ("/elimina".equals(request.getPathInfo())) {
            elimina(request, response);
            return;
        }
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException, ServletException {
        if ("/nuovo".equals(request.getPathInfo())) {
            nuovo(request, response);
            return;
        }
        if ("/modifica".equals(request.getPathInfo())) {
            modifica(request, response);
            return;
        }
        if ("/dettaglio".equals(request.getPathInfo())) {
            dettaglio(request, response);
            return;
        }

        String id = parametro(request, "id");
        String query = parametro(request, "q");
        String nome = parametro(request, "nome");
        String marca = parametro(request, "marca");
        String categoria = parametro(request, "categoria");
        String[] disponibilita =
                request.getParameterValues("disponibilita");

        try {
            List<Prodotto> prodotti = query != null && !query.isBlank()
                    ? repository.cercaGlobale(query)
                    : repository.cerca(id, nome, marca, categoria, disponibilita);

            request.setAttribute("prodotti", prodotti);
            request.setAttribute("productId", id);
            request.setAttribute("nome", nome);
            request.setAttribute("marca", marca);
            request.setAttribute("query", query);
            request.setAttribute(
                    "disponibilita",
                    disponibilita
            );
            request.setAttribute("disponibileSelezionato",
                    disponibilita == null || contiene(disponibilita, "Disponibile"));
            request.setAttribute("nonDisponibileSelezionato",
                    disponibilita == null || contiene(disponibilita, "Non disponibile"));
        } catch (IllegalArgumentException exception) {
            response.setStatus(
                    HttpServletResponse.SC_BAD_REQUEST
            );
            request.setAttribute(
                    "searchMessage",
                    exception.getMessage()
            );
        } catch (RuntimeException exception) {
            getServletContext().log(
                    "Errore durante la ricerca dei prodotti",
                    exception
            );
            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );
            request.setAttribute(
                    "searchMessage",
                    "Errore durante il collegamento al database."
            );
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/prodotti.jsp"
        ).forward(request, response);
    }

    private boolean contiene(String[] valori, String valore) {
        for (String elemento : valori) {
            if (valore.equals(elemento)) return true;
        }
        return false;
    }

    private void nuovo(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (!autorizzato(request, response)) return;
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            request.getRequestDispatcher("/WEB-INF/views/prodotto-nuovo.jsp")
                    .forward(request, response);
            return;
        }

        String nome = parametro(request, "nome");
        String descrizione = parametro(request, "descrizione");
        String marca = parametro(request, "marca");
        String categoria = parametro(request, "categoria");
        String disponibilita = parametro(request, "disponibilita");
        String prezzoTesto = parametro(request, "prezzo");
        if (nome == null || prezzoTesto == null) {
            request.setAttribute("formError", "Nome e prezzo sono obbligatori.");
            request.getRequestDispatcher("/WEB-INF/views/prodotto-nuovo.jsp").forward(request, response);
            return;
        }

        final double prezzo;
        try {
            prezzo = Double.parseDouble(prezzoTesto.replace(',', '.'));
        } catch (NumberFormatException exception) {
            request.setAttribute("formError", "Il prezzo non è valido.");
            request.getRequestDispatcher("/WEB-INF/views/prodotto-nuovo.jsp").forward(request, response);
            return;
        }

        ObjectId id = new ObjectId();
        String percorsoImmagine = null;
        Part file = request.getPart("immagine");
        if (file != null && file.getSize() > 0) {
            String originale = Path.of(file.getSubmittedFileName()).getFileName().toString();
            String estensione = estensioneImmagine(originale);
            if (estensione == null) {
                request.setAttribute("formError", "Sono ammesse immagini JPG, PNG, GIF o WEBP.");
                request.getRequestDispatcher("/WEB-INF/views/prodotto-nuovo.jsp").forward(request, response);
                return;
            }
            String base = nome.replaceAll("[^a-zA-Z0-9_-]", "_").toLowerCase(Locale.ROOT);
            Path directory = Path.of(getServletContext().getRealPath("/static/images"));
            Files.createDirectories(directory);
            String fileName = base + "_" + id.toHexString() + estensione;
            Files.copy(file.getInputStream(), directory.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            percorsoImmagine = "/static/images/" + fileName;
        }

        Prodotto prodotto = new Prodotto();
        prodotto.setId(id);
        prodotto.setNome(nome);
        prodotto.setDescrizione(descrizione);
        prodotto.setPrezzo(prezzo);
        prodotto.setMarca(marca);
        prodotto.setCategoria(categoria);
        prodotto.setImmagine(percorsoImmagine);
        prodotto.setDisponibilita(disponibilita == null ? "Disponibile" : disponibilita);
        repository.inserisci(prodotto);
        response.sendRedirect(request.getContextPath() + "/prodotti/dettaglio?id=" + id.toHexString());
    }

    private boolean autorizzato(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Object loggedIn = request.getSession(false) == null
                ? null : request.getSession(false).getAttribute("loggedIn");
        if (!Boolean.TRUE.equals(loggedIn)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    private void modifica(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String idTesto = parametro(request, "id");
        if (idTesto == null || !ObjectId.isValid(idTesto)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "L'id del prodotto non è valido");
            return;
        }
        ObjectId id = new ObjectId(idTesto);
        Prodotto prodotto = repository.trovaPerId(id);
        if (prodotto == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Prodotto non trovato");
            return;
        }
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            request.setAttribute("prodotto", prodotto);
            request.getRequestDispatcher("/WEB-INF/views/prodotto-modifica.jsp").forward(request, response);
            return;
        }

        String nome = parametro(request, "nome");
        String prezzoTesto = parametro(request, "prezzo");
        if (nome == null || prezzoTesto == null) {
            returnModificaConErrore(request, response, prodotto, "Nome e prezzo sono obbligatori.");
            return;
        }
        final double prezzo;
        try {
            prezzo = Double.parseDouble(prezzoTesto.replace(',', '.'));
        } catch (NumberFormatException exception) {
            returnModificaConErrore(request, response, prodotto, "Il prezzo non è valido.");
            return;
        }

        Part file = request.getPart("immagine");
        String immagine = prodotto.getImmagine();
        if (file != null && file.getSize() > 0) {
            String originale = Path.of(file.getSubmittedFileName()).getFileName().toString();
            String estensione = estensioneImmagine(originale);
            if (estensione == null) {
                returnModificaConErrore(request, response, prodotto, "Sono ammesse immagini JPG, PNG, GIF o WEBP.");
                return;
            }
            String base = nome.replaceAll("[^a-zA-Z0-9_-]", "_").toLowerCase(Locale.ROOT);
            Path directory = Path.of(getServletContext().getRealPath("/static/images"));
            Files.createDirectories(directory);
            String fileName = base + "_" + id.toHexString() + estensione;
            Files.copy(file.getInputStream(), directory.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            immagine = "/static/images/" + fileName;
        }

        prodotto.setNome(nome);
        prodotto.setDescrizione(parametro(request, "descrizione"));
        prodotto.setPrezzo(prezzo);
        prodotto.setMarca(parametro(request, "marca"));
        prodotto.setCategoria(parametro(request, "categoria"));
        prodotto.setDisponibilita(parametro(request, "disponibilita"));
        prodotto.setImmagine(immagine);
        repository.aggiorna(prodotto);
        response.sendRedirect(request.getContextPath() + "/prodotti/dettaglio?id=" + id.toHexString());
    }

    private void elimina(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String idTesto = parametro(request, "id");
        if (idTesto == null || !ObjectId.isValid(idTesto)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "L'id del prodotto non è valido");
            return;
        }

        ObjectId id = new ObjectId(idTesto);
        if (repository.trovaPerId(id) == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Prodotto non trovato");
            return;
        }
        repository.elimina(id);
        response.sendRedirect(request.getContextPath() + "/prodotti");
    }

    private void returnModificaConErrore(HttpServletRequest request, HttpServletResponse response,
                                         Prodotto prodotto, String messaggio)
            throws IOException, ServletException {
        request.setAttribute("prodotto", prodotto);
        request.setAttribute("formError", messaggio);
        request.getRequestDispatcher("/WEB-INF/views/prodotto-modifica.jsp").forward(request, response);
    }

    private String estensioneImmagine(String nome) {
        int punto = nome.lastIndexOf('.');
        if (punto < 0) return null;
        String estensione = nome.substring(punto).toLowerCase(Locale.ROOT);
        return Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp").contains(estensione)
                ? estensione : null;
    }

    private void dettaglio(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException, ServletException {
        String id = parametro(request, "id");

        if (id == null || !ObjectId.isValid(id)) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "L'id del prodotto non è valido"
            );
            return;
        }

        Prodotto prodotto = repository.trovaPerId(new ObjectId(id));
        if (prodotto == null) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Prodotto non trovato"
            );
            return;
        }

        request.setAttribute("prodotto", prodotto);
        request.getRequestDispatcher(
                "/WEB-INF/views/prodotto-dettaglio.jsp"
        ).forward(request, response);
    }

    private String parametro(
            HttpServletRequest request,
            String nome
    ) {
        String valore = request.getParameter(nome);

        if (valore == null) {
            return null;
        }

        valore = valore.trim();
        return valore.isEmpty() ? null : valore;
    }
}
