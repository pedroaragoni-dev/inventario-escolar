package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.exception.ModeloNaoEncontradoException;
import br.com.pedroaragoni.inventario.model.Modelo;
import br.com.pedroaragoni.inventario.service.CarrinhoService;
import br.com.pedroaragoni.inventario.service.ModeloCarrinhoService;
import br.com.pedroaragoni.inventario.service.ModeloService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/inventario/modelos")
public class ModeloCarrinhoPaginaController {

    private final ModeloService modeloService;
    private final CarrinhoService carrinhoService;
    private final ModeloCarrinhoService modeloCarrinhoService;

    public ModeloCarrinhoPaginaController(
            ModeloService modeloService,
            CarrinhoService carrinhoService,
            ModeloCarrinhoService modeloCarrinhoService) {

        this.modeloService = modeloService;
        this.carrinhoService = carrinhoService;
        this.modeloCarrinhoService = modeloCarrinhoService;
    }

    // Exibe os carrinhos disponíveis para o modelo.
    @GetMapping("/{id}/carrinhos")
    public String exibirReferencias(
            @PathVariable("id") Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Modelo modelo = modeloService.buscarPorId(id);

            if (!modelo.isAtivo()) {

                redirectAttributes.addFlashAttribute(
                        "erro",
                        "Este modelo está inativo."
                );

                return "redirect:/inventario/modelos";
            }

            model.addAttribute("modelo", modelo);

            model.addAttribute(
                    "carrinhos",
                    carrinhoService.listarAtivos()
            );

            model.addAttribute(
                    "carrinhosSelecionados",
                    modeloCarrinhoService.buscarIdsCarrinhosPorModelo(id)
            );

            return "modelos/carrinhos";

        } catch (ModeloNaoEncontradoException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Modelo não encontrado."
            );

            return "redirect:/inventario/modelos";
        }
    }

    // Salva os carrinhos de referência selecionados.
    @PostMapping("/{id}/carrinhos")
    public String salvarReferencias(
            @PathVariable("id") Long id,
            @RequestParam(value = "carrinhoIds", required = false)
            List<Long> carrinhoIds,
            RedirectAttributes redirectAttributes) {

        try {
            modeloCarrinhoService.atualizarReferencias(
                    id,
                    carrinhoIds
            );

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Carrinhos de referência atualizados com sucesso!"
            );

        } catch (ModeloNaoEncontradoException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Modelo não encontrado."
            );

        } catch (IllegalArgumentException | IllegalStateException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    erro.getMessage()
            );
        }

        return "redirect:/inventario/modelos";
    }
}