package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.service.CategoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import br.com.pedroaragoni.inventario.dto.CategoriaCadastroRequest;
import br.com.pedroaragoni.inventario.exception.CategoriaJaCadastradaException;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import br.com.pedroaragoni.inventario.model.Categoria;
import br.com.pedroaragoni.inventario.dto.CategoriaAlteracaoRequest;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class CategoriaPaginaController {

    private final CategoriaService categoriaService;

    public CategoriaPaginaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/inventario/categorias")
    public String listarCategorias(Model model) {

        model.addAttribute(
                "categorias",
                categoriaService.listarTodas()
        );

        return "categorias/lista";
    }

    @GetMapping("/inventario/categorias/nova")
    public String exibirFormularioCadastro(Model model) {

        model.addAttribute(
                "cadastro",
                new CategoriaCadastroRequest("")
        );

        return "categorias/cadastro";
    }

    @PostMapping("/inventario/categorias/nova")
    public String cadastrarCategoria(
            @Valid @ModelAttribute("cadastro")
            CategoriaCadastroRequest request,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            return "categorias/cadastro";
        }

        try {
            categoriaService.cadastrar(request.nome());

        } catch (CategoriaJaCadastradaException exception) {
            resultado.rejectValue(
                    "nome",
                    "nome.duplicado",
                    exception.getMessage()
            );

            return "categorias/cadastro";
        }

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Categoria cadastrada com sucesso."
        );

        return "redirect:/inventario/categorias";
    }

    @GetMapping("/inventario/categorias/{id}/editar")
    public String exibirFormularioEdicao(
            @PathVariable("id") Long id,
            Model model) {

        Categoria categoria = categoriaService.buscarPorId(id);

        model.addAttribute("categoriaId", id);
        model.addAttribute(
                "alteracao",
                new CategoriaAlteracaoRequest(categoria.getNome())
        );

        return "categorias/editar";
    }

    @PostMapping("/inventario/categorias/{id}/editar")
    public String alterarCategoria(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("alteracao")
            CategoriaAlteracaoRequest request,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        model.addAttribute("categoriaId", id);

        if (resultado.hasErrors()) {
            return "categorias/editar";
        }

        try {
            categoriaService.alterarNome(id, request.nome());

        } catch (CategoriaJaCadastradaException exception) {
            resultado.rejectValue(
                    "nome",
                    "nome.duplicado",
                    exception.getMessage()
            );

            return "categorias/editar";
        }

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Categoria atualizada com sucesso."
        );

        return "redirect:/inventario/categorias";
    }

    @PostMapping("/inventario/categorias/{id}/inativar")
    public String inativarCategoria(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        categoriaService.inativar(id);

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Categoria inativada com sucesso."
        );

        return "redirect:/inventario/categorias";
    }

    @PostMapping("/inventario/categorias/{id}/reativar")
    public String reativarCategoria(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        categoriaService.reativar(id);

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Categoria reativada com sucesso."
        );

        return "redirect:/inventario/categorias";
    }
}