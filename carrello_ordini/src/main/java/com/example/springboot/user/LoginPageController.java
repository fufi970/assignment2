package com.example.springboot.user;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

@Controller
public class LoginPageController {

    private final UtenteRepository utenteRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginPageController(UtenteRepository utenteRepository, PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping({"/login", "/login.html"})
    public String mostraPagina(
            @RequestParam(name = "registered", required = false) String registered,
            Model model
    ) {
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginForm());
        }
        if (registered != null) {
            model.addAttribute("registrationMessage", "Account creato correttamente. Ora puoi effettuare il login.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @Valid @ModelAttribute("loginForm") LoginForm form,
            BindingResult bindingResult,
            HttpSession session,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "login";
        }

        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);
        Utente utente = utenteRepository.findByEmailIgnoreCase(email).orElse(null);

        if (utente == null || !passwordEncoder.matches(form.getPassword(), utente.getPasswordHash())) {
            model.addAttribute("loginError", "Email o password non valide.");
            return "login";
        }

        session.setAttribute("utenteId", utente.getId());
        session.setAttribute("utenteNome", utente.getNome());
        session.setAttribute("utenteCognome", utente.getCognome());
        session.setAttribute("utenteIniziali", iniziali(utente.getNome(), utente.getCognome()));

        return "redirect:/index.html";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/index.html";
    }

    private String iniziali(String nome, String cognome) {
        return (nome.substring(0, 1) + cognome.substring(0, 1)).toUpperCase(Locale.ROOT);
    }
}
