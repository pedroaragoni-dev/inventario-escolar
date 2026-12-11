package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.dto.FabricanteCadastroRequest;
import br.com.pedroaragoni.inventario.exception.FabricanteJaCadastradoException;
import br.com.pedroaragoni.inventario.service.FabricanteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import br.com.pedroaragoni.inventario.model.Fabricante;
import br.com.pedroaragoni.inventario.dto.FabricanteAlteracaoRequest;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class FabricantePaginaController {

    private final FabricanteService fabricanteService;

    public FabricantePaginaController(FabricanteService fabricanteService) {
        this.fabricanteService = fabricanteService;
    }

    @GetMapping("/inventario/fabricantes")
    public String listarFabricantes(Model model) {
        model.addAttribute("fabricantes", fabricanteService.listarTodos());
        return "fabricantes/lista";
    }

    @GetMapping("/inventario/fabricantes/novo")
    public String exibirFormularioCadastro(Model model) {
        model.addAttribute("cadastro", new FabricanteCadastroRequest(""));
        return "fabricantes/cadastro";
    }

    @PostMapping("/inventario/fabricantes/novo")
    public String cadastrarFabricante(
            @Valid @ModelAttribute("cadastro")
            FabricanteCadastroRequest request,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            return "fabricantes/cadastro";
        }

        try {
            fabricanteService.cadastrar(request.nome());

        } catch (FabricanteJaCadastradoException exception) {
            resultado.rejectValue(
                    "nome",
                    "nome.duplicado",
                    exception.getMessage()
            );

            return "fabricantes/cadastro";
        }

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Fabricante cadastrado com sucesso."
        );

        return "redirect:/inventario/fabricantes";
    }

    @GetMapping("/inventario/fabricantes/{id}/editar")
    public String exibirFormularioEdicao(
            @PathVariable("id") Long id,
            Model model) {

        Fabricante fabricante = fabricanteService.buscarPorId(id);

        model.addAttribute("fabricanteId", id);
        model.addAttribute(
                "alteracao",
                new FabricanteAlteracaoRequest(fabricante.getNome())
        );

        return "fabricantes/editar";
    }

    @PostMapping("/inventario/fabricantes/{id}/editar")
    public String alterarFabricante(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("alteracao")
            FabricanteAlteracaoRequest request,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        model.addAttribute("fabricanteId", id);

        if (resultado.hasErrors()) {
            return "fabricantes/editar";
        }

        try {
            fabricanteService.alterarNome(id, request.nome());

        } catch (FabricanteJaCadastradoException exception) {
            resultado.rejectValue(
                    "nome",
                    "nome.duplicado",
                    exception.getMessage()
            );

            return "fabricantes/editar";
        }

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Fabricante atualizado com sucesso."
        );

        return "redirect:/inventario/fabricantes";
    }

    @PostMapping("/inventario/fabricantes/{id}/inativar")
    public String inativarFabricante(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        fabricanteService.inativar(id);

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Fabricante inativado com sucesso."
        );

        return "redirect:/inventario/fabricantes";
    }

    @PostMapping("/inventario/fabricantes/{id}/reativar")
    public String reativarFabricante(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        fabricanteService.reativar(id);

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Fabricante reativado com sucesso."
        );

        return "redirect:/inventario/fabricantes";
    }
}