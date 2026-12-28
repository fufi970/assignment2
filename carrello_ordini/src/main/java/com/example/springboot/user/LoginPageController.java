package com.example.springboot.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginPageController {

    @GetMapping("/login")
    public String mostraPagina(
            @RequestParam(name = "registered", required = false) String registered,
            Model model
    ) {
        if (registered != null) {
            model.addAttribute("registrationMessage", "Account creato correttamente. Ora puoi effettuare il login.");
        }
        return "login";
    }
}
