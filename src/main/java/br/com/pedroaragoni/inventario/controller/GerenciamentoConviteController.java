package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.service.ConviteService;
import br.com.pedroaragoni.inventario.service.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.thymeleaf.exceptions.TemplateEngineException;

@Controller
public class GerenciamentoConviteController {

    private final ConviteService conviteService;
    private final EmailService emailService;

    @Value("${app.url-base:http://localhost:8080}")
    private String urlBase;

    public GerenciamentoConviteController(
            ConviteService conviteService,
            EmailService emailService) {

        this.conviteService = conviteService;
        this.emailService = emailService;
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

    // Gera o convite e envia por e-mail.
    @PostMapping("/inventario/usuarios/convites")
    public String gerarConvite(
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {

        ConviteService.ConviteGerado convite;

        try {
            convite = conviteService.gerarConvite(email);

        } catch (IllegalArgumentException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro", erro.getMessage());

            return "redirect:/inventario/usuarios/convites";
        }

        String link = urlBase + "/convite?token=" + convite.token();

        // Mantém disponível a opção de copiar o link.
        redirectAttributes.addFlashAttribute(
                "linkConvite", link);

        try {
            emailService.enviarConvite(
                    convite.email(),
                    convite.escola(),
                    link
            );

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Convite enviado por e-mail com sucesso!");

        } catch (MailException | TemplateEngineException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "O convite foi criado, mas não foi possível "
                            + "enviar o e-mail. Copie o link abaixo e "
                            + "envie manualmente ao funcionário.");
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