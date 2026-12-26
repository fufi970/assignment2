package it.fufitech.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import jakarta.servlet.ServletException;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response) throws IOException, ServletException {
        Object loggedIn = request.getSession(false) == null
                ? null : request.getSession(false).getAttribute("loggedIn");
        if (!Boolean.TRUE.equals(loggedIn)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
        /*
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().println("""
            <html>
              <body>
                <h1>Applicazione Jakarta EE funzionante</h1>
                <p>Server: Apache Tomcat bis</p>
              </body>
            </html>
            """);*/
    }
}
