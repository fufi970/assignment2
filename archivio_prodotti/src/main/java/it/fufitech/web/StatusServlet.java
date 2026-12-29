package it.fufitech.web;

import com.mongodb.client.MongoDatabase;
import it.fufitech.config.MongoClientProvider;
import it.fufitech.config.StatusConfiguration;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

@WebServlet("/status")
public class StatusServlet extends HttpServlet {
    private Properties configuration;

    @Override
    public void init() throws ServletException {
        try {
            configuration = StatusConfiguration.load();
        } catch (RuntimeException exception) {
            throw new ServletException(exception);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("catalogoDb", verificaCatalogo());
        request.setAttribute("frontendUrl", verificaFrontend());
        request.setAttribute("frontendDb", verificaDatabaseFrontend());
        request.getRequestDispatcher("/WEB-INF/views/status.jsp").forward(request, response);
    }

    private boolean verificaCatalogo() {
        try {
            MongoDatabase database = MongoClientProvider.getClient()
                    .getDatabase(MongoClientProvider.getDatabaseName());
            database.runCommand(new org.bson.Document("ping", 1));
            return true;
        } catch (RuntimeException exception) {
            getServletContext().log("Database catalogo non disponibile", exception);
            return false;
        }
    }

    private boolean verificaFrontend() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(configuration.getProperty("frontend.health.url")).toURL().openConnection();
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);
            connection.setRequestMethod("GET");
            int status = connection.getResponseCode();
            return status >= 200 && status < 400;
        } catch (Exception exception) {
            return false;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private boolean verificaDatabaseFrontend() {
        String host = configuration.getProperty("frontend.db.host", "localhost");
        String port = configuration.getProperty("frontend.db.port", "3306");
        String database = configuration.getProperty("frontend.db.name");
        String user = configuration.getProperty("frontend.db.user");
        String password = configuration.getProperty("frontend.db.password", "");
        if (database == null || user == null || database.isBlank() || user.isBlank()) return false;
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?connectTimeout=3000&socketTimeout=3000";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             Statement statement = connection.createStatement()) {
            statement.execute("SELECT 1");
            return true;
        } catch (SQLException exception) {
            getServletContext().log("Database frontend non disponibile", exception);
            return false;
        }
    }
}
