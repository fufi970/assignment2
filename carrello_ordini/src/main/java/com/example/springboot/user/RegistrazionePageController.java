package com.example.springboot.user;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
public class RegistrazionePageController {

    private final RegistrazioneService registrazioneService;

    public RegistrazionePageController(RegistrazioneService registrazioneService) {
        this.registrazioneService = registrazioneService;
    }

    @GetMapping("/registrazione")
    public String mostraPagina(Model model) {
        if (!model.containsAttribute("registrazioneForm")) {
            model.addAttribute("registrazioneForm", new RegistrazioneForm());
        }
        return "registrazione";
    }

    @PostMapping("/registrazione")
    public String registra(
            @Valid @ModelAttribute("registrazioneForm") RegistrazioneForm form,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMessages", bindingResult.getAllErrors().stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toList());
            return "registrazione";
        }

        try {
            registrazioneService.registra(form.toRequest());
            return "redirect:/login?registered";
        } catch (ResponseStatusException exception) {
            bindingResult.rejectValue("email", "email.duplicata", exception.getReason());
            model.addAttribute("errorMessages", List.of(exception.getReason()));
            return "registrazione";
        }
    }
}
