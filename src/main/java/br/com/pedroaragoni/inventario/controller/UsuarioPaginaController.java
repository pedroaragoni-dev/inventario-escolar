package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioPaginaController {

    private final UsuarioService usuarioService;

    public UsuarioPaginaController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/inventario/usuarios")
    public String listarUsuarios(Model model) {

        model.addAttribute(
                "usuarios",
                usuarioService.listarUsuariosDaEscola()
        );

        return "usuarios/lista";
    }

    @PostMapping("/inventario/usuarios/{id}/inativar")
    public String inativarFuncionario(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            usuarioService.inativarFuncionario(id);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Funcionário inativado com sucesso!");

        } catch (IllegalArgumentException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro", erro.getMessage());
        }

        return "redirect:/inventario/usuarios";
    }

    @PostMapping("/inventario/usuarios/{id}/reativar")
    public String reativarFuncionario(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            usuarioService.reativarFuncionario(id);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Funcionário reativado com sucesso!");

        } catch (IllegalArgumentException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro", erro.getMessage());
        }

        return "redirect:/inventario/usuarios";
    }
}