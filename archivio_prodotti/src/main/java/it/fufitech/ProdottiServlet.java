
package it.fufitech;

import it.fufitech.models.Prodotto;
import it.fufitech.repository.ProdottoRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/prodotti")
public class ProdottiServlet extends HttpServlet {

    private ProdottoRepository repository;

    @Override
    public void init() {
        repository = new ProdottoRepository();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException, ServletException {

        String id = parametro(request, "id");
        String nome = parametro(request, "nome");
        String marca = parametro(request, "marca");
        String[] disponibilita =
                request.getParameterValues("disponibilita");

        try {
            List<Prodotto> prodotti = repository.cerca(
                    id,
                    nome,
                    marca,
                    disponibilita
            );

            request.setAttribute("prodotti", prodotti);
            request.setAttribute("productId", id);
            request.setAttribute("nome", nome);
            request.setAttribute("marca", marca);
            request.setAttribute(
                    "disponibilita",
                    disponibilita
            );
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
