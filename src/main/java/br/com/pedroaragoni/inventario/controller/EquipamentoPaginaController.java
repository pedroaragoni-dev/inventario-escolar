package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.service.EquipamentoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EquipamentoPaginaController {

    private final EquipamentoService equipamentoService;

    public EquipamentoPaginaController(
            EquipamentoService equipamentoService) {
        this.equipamentoService = equipamentoService;
    }

    @GetMapping("/inventario")
    public String exibirInventario(Model model) {
        model.addAttribute(
                "equipamentos",
                equipamentoService.listarTodos()
        );

        return "equipamentos/lista";
    }
}