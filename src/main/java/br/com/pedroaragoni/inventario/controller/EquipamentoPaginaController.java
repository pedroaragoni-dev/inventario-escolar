package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.model.StatusFuncionamento;
import br.com.pedroaragoni.inventario.service.EquipamentoService;
import br.com.pedroaragoni.inventario.service.LocalizacaoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import br.com.pedroaragoni.inventario.dto.EquipamentoCondicaoRequest;
import br.com.pedroaragoni.inventario.model.Equipamento;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import br.com.pedroaragoni.inventario.dto.EquipamentoLocalizacaoRequest;

@Controller
public class EquipamentoPaginaController {

    private final EquipamentoService equipamentoService;
    private final LocalizacaoService localizacaoService;

    public EquipamentoPaginaController(
            EquipamentoService equipamentoService,
            LocalizacaoService localizacaoService) {

        this.equipamentoService = equipamentoService;
        this.localizacaoService = localizacaoService;
    }

    @GetMapping("/inventario")
    public String exibirInventario(
            @RequestParam(name = "codigo", required = false)
            String codigo,
            @RequestParam(name = "status", required = false)
            StatusFuncionamento status,
            @RequestParam(name = "localizacaoId", required = false)
            Long localizacaoId,
            Model model) {

        model.addAttribute(
                "equipamentos",
                equipamentoService.listarFiltrados(
                        codigo, status, localizacaoId)
        );

        model.addAttribute(
                "localizacoes",
                localizacaoService.listarTodas()
        );

        model.addAttribute("codigoSelecionado", codigo);
        model.addAttribute("statusSelecionado", status);
        model.addAttribute("localizacaoSelecionada", localizacaoId);

        return "equipamentos/lista";
    }

    @GetMapping("/inventario/{id}")
    public String exibirDetalhes(
            @PathVariable("id") Long id,
            Model model) {

        model.addAttribute(
                "equipamento",
                equipamentoService.buscarPorId(id)
        );

        return "equipamentos/detalhes";
    }

    @GetMapping("/inventario/{id}/condicao")
    public String exibirFormularioCondicao(
            @PathVariable("id") Long id,
            Model model) {

        Equipamento equipamento = equipamentoService.buscarPorId(id);

        model.addAttribute("equipamento", equipamento);
        model.addAttribute(
                "condicao",
                new EquipamentoCondicaoRequest(
                        equipamento.getStatusFuncionamento(),
                        equipamento.getObservacoes()
                )
        );

        return "equipamentos/condicao";
    }

    @PostMapping("/inventario/{id}/condicao")
    public String salvarCondicao(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("condicao")
            EquipamentoCondicaoRequest request,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            model.addAttribute(
                    "equipamento",
                    equipamentoService.buscarPorId(id)
            );

            return "equipamentos/condicao";
        }

        equipamentoService.alterarCondicao(
                id,
                request.statusFuncionamento(),
                request.observacoes()
        );

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Condição do equipamento atualizada com sucesso."
        );

        return "redirect:/inventario/" + id;
    }

    @GetMapping("/inventario/{id}/localizacao")
    public String exibirFormularioLocalizacao(
            @PathVariable("id") Long id,
            Model model) {

        Equipamento equipamento = equipamentoService.buscarPorId(id);

        Long localizacaoAtualId = equipamento.getLocalizacao().isAtivo()
                ? equipamento.getLocalizacao().getId()
                : null;

        model.addAttribute("equipamento", equipamento);
        model.addAttribute(
                "localizacoes",
                localizacaoService.listarAtivas()
        );
        model.addAttribute(
                "transferencia",
                new EquipamentoLocalizacaoRequest(localizacaoAtualId)
        );

        return "equipamentos/localizacao";
    }

    @PostMapping("/inventario/{id}/localizacao")
    public String salvarLocalizacao(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("transferencia")
            EquipamentoLocalizacaoRequest request,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            model.addAttribute(
                    "equipamento",
                    equipamentoService.buscarPorId(id)
            );
            model.addAttribute(
                    "localizacoes",
                    localizacaoService.listarAtivas()
            );

            return "equipamentos/localizacao";
        }

        equipamentoService.alterarLocalizacao(
                id,
                request.localizacaoId()
        );

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Localização do equipamento atualizada com sucesso."
        );

        return "redirect:/inventario/" + id;
    }

    @PostMapping("/inventario/{id}/inativar")
    public String inativar(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        equipamentoService.inativar(id);

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Equipamento inativado com sucesso."
        );

        return "redirect:/inventario/" + id;
    }

    @PostMapping("/inventario/{id}/reativar")
    public String reativar(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        equipamentoService.reativar(id);

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Equipamento reativado com sucesso."
        );

        return "redirect:/inventario/" + id;
    }
}