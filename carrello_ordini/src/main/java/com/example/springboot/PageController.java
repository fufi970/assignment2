package com.example.springboot;

import org.springframework.beans.factory.annotation.Value;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    private final String productsImageBaseUrl;

    public PageController(@Value("${catalog.products.image-base-url}") String productsImageBaseUrl) {
        this.productsImageBaseUrl = productsImageBaseUrl;
    }

    @GetMapping({"/", "/index.html"})
    public String home(Model model) {
        model.addAttribute("productsImageBaseUrl", productsImageBaseUrl);
        return "index";
    }

    @GetMapping("/carrello.html")
    public String carrello(HttpSession session, Model model) {
        if (session.getAttribute("utenteId") == null) {
            return "redirect:/login.html";
        }
        model.addAttribute("productsImageBaseUrl", productsImageBaseUrl);
        return "carrello";
    }

    @GetMapping("/checkout.html")
    public String checkout(HttpSession session) {
        if (session.getAttribute("utenteId") == null) {
            return "redirect:/login.html";
        }
        return "checkout";
    }

    @GetMapping("/ordini.html")
    public String ordini(HttpSession session) {
        if (session.getAttribute("utenteId") == null) {
            return "redirect:/login.html";
        }
        return "ordini";
    }

    @GetMapping("/privacy.html")
    public String privacy() {
        return "privacy";
    }
}
