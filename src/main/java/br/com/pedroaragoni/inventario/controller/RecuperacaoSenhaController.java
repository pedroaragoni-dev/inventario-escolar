package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.service.RecuperacaoSenhaService;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RecuperacaoSenhaController {

    private static final Logger log =
            LoggerFactory.getLogger(RecuperacaoSenhaController.class);

    private final RecuperacaoSenhaService recuperacaoSenhaService;

    public RecuperacaoSenhaController(
            RecuperacaoSenhaService recuperacaoSenhaService) {

        this.recuperacaoSenhaService = recuperacaoSenhaService;
    }

    // Exibe a página de recuperação de senha.
    @GetMapping("/esqueci-senha")
    public String exibirRecuperacao() {

        return "recuperacao/solicitar";
    }

    // Solicita o envio do e-mail de recuperação.
    @PostMapping("/esqueci-senha")
    public String solicitarRecuperacao(
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {

        try {
            recuperacaoSenhaService.solicitarRecuperacao(email);

        } catch (MailException erro) {

            log.error("Falha no envio do e-mail de recuperação.");
        }

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Se houver uma conta ativa vinculada a este e-mail, "
                        + "você receberá as instruções de recuperação.");

        return "redirect:/esqueci-senha";
    }

    // Exibe a página de definição da nova senha.
    @GetMapping("/redefinir-senha")
    public String exibirRedefinicao(
            @RequestParam(required = false) String token,
            Model model,
            HttpServletResponse response) {

        response.setHeader("Referrer-Policy", "no-referrer");
        response.setHeader("Cache-Control", "no-store");

        if (!recuperacaoSenhaService.tokenValido(token)) {
            return "recuperacao/invalido";
        }

        model.addAttribute("token", token);

        return "recuperacao/redefinir";
    }

    // Salva a nova senha.
    @PostMapping("/redefinir-senha")
    public String redefinirSenha(
            @RequestParam String token,
            @RequestParam String novaSenha,
            @RequestParam String confirmarSenha,
            Model model,
            HttpServletResponse response) {

        try {
            recuperacaoSenhaService.redefinirSenha(
                    token, novaSenha, confirmarSenha);

            return "redirect:/login?senhaAlterada";

        } catch (IllegalArgumentException
                 | IllegalStateException erro) {

            model.addAttribute("erro", erro.getMessage());

            return exibirRedefinicao(token, model, response);
        }
    }
}