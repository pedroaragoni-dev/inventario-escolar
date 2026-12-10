package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.model.StatusFuncionamento;
import br.com.pedroaragoni.inventario.service.EquipamentoService;
import br.com.pedroaragoni.inventario.service.LocalizacaoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
}