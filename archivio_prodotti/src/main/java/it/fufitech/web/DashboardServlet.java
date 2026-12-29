package it.fufitech.web;

import it.fufitech.models.Prodotto;
import it.fufitech.repository.ProdottoRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private ProdottoRepository repository;

    @Override
    public void init() { repository = new ProdottoRepository(); }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Prodotto> prodotti = repository.cerca(null, null, null, null, null);
        int disponibili = 0;
        Map<String, Integer> categorie = new LinkedHashMap<>();
        Map<String, Integer> marche = new LinkedHashMap<>();
        for (Prodotto prodotto : prodotti) {
            if ("disponibile".equalsIgnoreCase(prodotto.getDisponibilita())) disponibili++;
            String categoria = prodotto.getCategoria();
            if (categoria == null || categoria.isBlank()) categoria = "Senza categoria";
            categorie.merge(categoria, 1, Integer::sum);
            String marca = prodotto.getMarca();
            if (marca == null || marca.isBlank()) marca = "Senza marca";
            marche.merge(marca, 1, Integer::sum);
        }
        request.setAttribute("totale", prodotti.size());
        request.setAttribute("disponibili", disponibili);
        request.setAttribute("nonDisponibili", prodotti.size() - disponibili);
        request.setAttribute("categorie", categorie);
        request.setAttribute("marche", marche);
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }
}
