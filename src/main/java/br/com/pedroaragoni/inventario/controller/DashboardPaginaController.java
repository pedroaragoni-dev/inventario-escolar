package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.service.EquipamentoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardPaginaController {

    private final EquipamentoService equipamentoService;

    public DashboardPaginaController(
            EquipamentoService equipamentoService) {

        this.equipamentoService = equipamentoService;
    }

    @GetMapping("/inventario/dashboard")
    public String exibirDashboard(Model model) {

        model.addAttribute(
                "resumo",
                equipamentoService.obterResumoDashboard()
        );

        model.addAttribute(
                "localizacoes",
                equipamentoService.obterResumoPorLocalizacao()
        );

        return "dashboard/inicio";
    }
}