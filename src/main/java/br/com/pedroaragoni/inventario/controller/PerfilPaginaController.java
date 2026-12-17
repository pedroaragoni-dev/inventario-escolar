package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.model.Usuario;
import br.com.pedroaragoni.inventario.service.PerfilService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

@Controller
public class PerfilPaginaController {

    private final PerfilService perfilService;

    public PerfilPaginaController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping("/inventario/perfil")
    public String exibirPerfil(Model model) {

        Usuario usuario = perfilService.obterUsuarioAtual();

        model.addAttribute("nome", usuario.getNome());
        model.addAttribute("email", usuario.getEmail());
        model.addAttribute("escola", usuario.getEscola().getNome());
        model.addAttribute("dataCadastro", usuario.getDataCadastro());

        return "perfil/meu-perfil";
    }

    @PostMapping("/inventario/perfil/nome")
    public String alterarNome(
            @RequestParam String nome,
            RedirectAttributes redirectAttributes) {

        try {
            perfilService.alterarNome(nome);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Nome atualizado com sucesso!");

        } catch (IllegalArgumentException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro", erro.getMessage());
        }

        return "redirect:/inventario/perfil";
    }

    @PostMapping("/inventario/perfil/senha")
    public String alterarSenha(
            @RequestParam String senhaAtual,
            @RequestParam String novaSenha,
            @RequestParam String confirmarSenha,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) {

        try {
            perfilService.alterarSenha(
                    senhaAtual, novaSenha, confirmarSenha);

        } catch (IllegalArgumentException erro) {

            redirectAttributes.addFlashAttribute(
                    "erroSenha", erro.getMessage());

            return "redirect:/inventario/perfil#seguranca";
        }

        // Encerra a sessão atual após alterar a senha.
        new SecurityContextLogoutHandler()
                .logout(request, response, authentication);

        return "redirect:/login?senhaAlterada";
    }
}