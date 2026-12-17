package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.service.ConviteService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class GerenciamentoConviteController {

    private final ConviteService conviteService;

    @Value("${app.url-base:http://localhost:8080}")
    private String urlBase;

    public GerenciamentoConviteController(
            ConviteService conviteService) {

        this.conviteService = conviteService;
    }

    // Exibe os convites da escola.
    @GetMapping("/inventario/usuarios/convites")
    public String listarConvites(Model model) {

        model.addAttribute(
                "convites",
                conviteService.listarConvites()
        );

        return "convites/lista";
    }

    // Gera um novo link de convite.
    @PostMapping("/inventario/usuarios/convites")
    public String gerarConvite(
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {

        try {
            String token = conviteService.gerarConvite(email);

            String link = urlBase + "/convite?token=" + token;

            redirectAttributes.addFlashAttribute(
                    "linkConvite", link);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Convite gerado com sucesso!");

        } catch (IllegalArgumentException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro", erro.getMessage());
        }

        return "redirect:/inventario/usuarios/convites";
    }

    // Cancela um convite pendente.
    @PostMapping("/inventario/usuarios/convites/{id}/cancelar")
    public String cancelarConvite(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            conviteService.cancelarConvite(id);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Convite cancelado com sucesso!");

        } catch (IllegalArgumentException
                 | IllegalStateException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro", erro.getMessage());
        }

        return "redirect:/inventario/usuarios/convites";
    }
}