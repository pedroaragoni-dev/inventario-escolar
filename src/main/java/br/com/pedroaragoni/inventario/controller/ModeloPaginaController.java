package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.dto.ModeloCadastroRequest;
import br.com.pedroaragoni.inventario.dto.ModeloAlteracaoRequest;
import br.com.pedroaragoni.inventario.exception.*;
import br.com.pedroaragoni.inventario.model.Modelo;
import br.com.pedroaragoni.inventario.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ModeloPaginaController {

    private final ModeloService modeloService;
    private final FabricanteService fabricanteService;
    private final CategoriaService categoriaService;

    public ModeloPaginaController(
            ModeloService modeloService,
            FabricanteService fabricanteService,
            CategoriaService categoriaService) {

        this.modeloService = modeloService;
        this.fabricanteService = fabricanteService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/inventario/modelos")
    public String listar(Model model) {
        model.addAttribute("modelos", modeloService.listarTodos());
        return "modelos/lista";
    }

    @GetMapping("/inventario/modelos/novo")
    public String abrirCadastro(Model model) {
        model.addAttribute(
                "cadastro",
                new ModeloCadastroRequest("", null, null)
        );
        carregarOpcoes(model);
        return "modelos/cadastro";
    }

    @PostMapping("/inventario/modelos/novo")
    public String cadastrar(
            @Valid @ModelAttribute("cadastro")
            ModeloCadastroRequest request,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (!resultado.hasErrors()) {
            try {
                modeloService.cadastrar(
                        request.nome(),
                        request.fabricanteId(),
                        request.categoriaId()
                );

                redirect.addFlashAttribute(
                        "sucesso", "Modelo cadastrado com sucesso.");

                return "redirect:/inventario/modelos";

            } catch (ModeloJaCadastradoException exception) {
                resultado.rejectValue(
                        "nome", "nome.duplicado", exception.getMessage());

            } catch (RegistroInativoException
                     | FabricanteNaoEncontradoException
                     | CategoriaNaoEncontradaException exception) {

                resultado.reject("cadastro.invalido", exception.getMessage());
            }
        }

        carregarOpcoes(model);
        return "modelos/cadastro";
    }

    private void carregarOpcoes(Model model) {
        model.addAttribute("fabricantes", fabricanteService.listarAtivos());
        model.addAttribute("categorias", categoriaService.listarAtivas());
    }

    @GetMapping("/inventario/modelos/{id}/editar")
    public String abrirEdicao(
            @PathVariable("id") Long id,
            Model model) {

        Modelo modelo = modeloService.buscarPorId(id);
        model.addAttribute("modelo", modelo);
        model.addAttribute(
                "alteracao",
                new ModeloAlteracaoRequest(modelo.getNome())
        );

        return "modelos/editar";
    }

    @PostMapping("/inventario/modelos/{id}/editar")
    public String editar(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("alteracao")
            ModeloAlteracaoRequest request,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (!resultado.hasErrors()) {
            try {
                modeloService.alterarNome(id, request.nome());

                redirect.addFlashAttribute(
                        "sucesso", "Modelo atualizado com sucesso.");

                return "redirect:/inventario/modelos";

            } catch (ModeloJaCadastradoException exception) {
                resultado.rejectValue(
                        "nome", "nome.duplicado", exception.getMessage());
            }
        }

        model.addAttribute("modelo", modeloService.buscarPorId(id));
        return "modelos/editar";
    }

    @PostMapping("/inventario/modelos/{id}/inativar")
    public String inativar(
            @PathVariable("id") Long id,
            RedirectAttributes redirect) {

        modeloService.inativar(id);
        redirect.addFlashAttribute("sucesso", "Modelo inativado com sucesso.");
        return "redirect:/inventario/modelos";
    }

    @PostMapping("/inventario/modelos/{id}/reativar")
    public String reativar(
            @PathVariable("id") Long id,
            RedirectAttributes redirect) {

        modeloService.reativar(id);
        redirect.addFlashAttribute("sucesso", "Modelo reativado com sucesso.");
        return "redirect:/inventario/modelos";
    }
}