package it.fufitech.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Properties;

@WebServlet({"/login", "/autenticazione", "/logout"})
public class Autenticazione extends HttpServlet {

    private String adminPasswordHash;
    private String adminUser;

    @Override
    public void init() throws ServletException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(Path.of("/run/secrets/admin.properties"))) {
            properties.load(input);
        } catch (IOException exception) {
            try (InputStream input = Files.newInputStream(Path.of("config/admin.properties"))) {
                properties.load(input);
            } catch (IOException fallbackException) {
                throw new ServletException("Impossibile leggere admin.properties", fallbackException);
            }
        }
        adminPasswordHash = properties.getProperty("adminPassword", "").trim().toLowerCase();
        adminUser = properties.getProperty("adminUser", "admin").trim();
        if (!adminPasswordHash.matches("[0-9a-f]{64}")) {
            throw new ServletException("adminPassword deve contenere un hash SHA-256 valido");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if ("/logout".equals(request.getServletPath())) {
            HttpSession session = request.getSession(false);
            if (session != null) session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String user = parametro(request, "user");
        String password = request.getParameter("password");
        if (adminUser.equals(user) && password != null
                && MessageDigest.isEqual(hash(password).getBytes(StandardCharsets.US_ASCII),
                adminPasswordHash.getBytes(StandardCharsets.US_ASCII))) {
            HttpSession session = request.getSession(true);
            session.setAttribute("loggedIn", Boolean.TRUE);
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        request.setAttribute("loginError", "Nome utente o password non validi.");
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    private String parametro(HttpServletRequest request, String nome) {
        String valore = request.getParameter(nome);
        return valore == null ? null : valore.trim();
    }

    private String hash(String valore) throws ServletException {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(valore.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new ServletException("SHA-256 non disponibile", exception);
        }
    }
}
