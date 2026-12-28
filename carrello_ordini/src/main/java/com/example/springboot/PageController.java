package com.example.springboot;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping({"/", "/index.html"})
    public String home() {
        return "index";
    }

    @GetMapping("/carrello.html")
    public String carrello() {
        return "carrello";
    }

    @GetMapping("/checkout.html")
    public String checkout() {
        return "checkout";
    }

    @GetMapping("/privacy.html")
    public String privacy() {
        return "privacy";
    }
}
