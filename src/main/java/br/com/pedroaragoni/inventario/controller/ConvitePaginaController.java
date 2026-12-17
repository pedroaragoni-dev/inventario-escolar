package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.service.ConviteService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ConvitePaginaController {

    private final ConviteService conviteService;

    public ConvitePaginaController(
            ConviteService conviteService) {

        this.conviteService = conviteService;
    }

    // Exibe a tela de cadastro pelo convite.
    @GetMapping("/convite")
    public String exibirConvite(
            @RequestParam(required = false) String token,
            Model model,
            HttpServletResponse response) {

        response.setHeader("Referrer-Policy", "no-referrer");
        response.setHeader("Cache-Control", "no-store");

        try {
            var dados = conviteService.obterDadosConvite(token);

            model.addAttribute("convite", dados);
            model.addAttribute("token", token);

            return "convites/aceitar";

        } catch (IllegalArgumentException erro) {

            return "convites/invalido";
        }
    }

    // Finaliza o cadastro do funcionário.
    @PostMapping("/convite")
    public String aceitarConvite(
            @RequestParam String token,
            @RequestParam String nome,
            @RequestParam String senha,
            @RequestParam String confirmarSenha,
            Model model,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes) {

        try {
            conviteService.aceitarConvite(
                    token, nome, senha, confirmarSenha);

            redirectAttributes.addFlashAttribute(
                    "cadastroSucesso",
                    "Conta criada com sucesso! Faça seu login.");

            return "redirect:/login";

        } catch (IllegalArgumentException
                 | IllegalStateException erro) {

            model.addAttribute("erro", erro.getMessage());
            model.addAttribute("nome", nome);

            return exibirConvite(token, model, response);
        }
    }
}