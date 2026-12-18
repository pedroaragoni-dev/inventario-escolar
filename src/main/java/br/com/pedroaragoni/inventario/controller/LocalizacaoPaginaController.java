package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.dto.LocalizacaoCadastroRequest;
import br.com.pedroaragoni.inventario.exception.LocalizacaoJaCadastradaException;
import br.com.pedroaragoni.inventario.service.LocalizacaoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import br.com.pedroaragoni.inventario.model.Localizacao;
import br.com.pedroaragoni.inventario.dto.LocalizacaoAlteracaoRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class LocalizacaoPaginaController {

    private final LocalizacaoService localizacaoService;

    public LocalizacaoPaginaController(
            LocalizacaoService localizacaoService) {
        this.localizacaoService = localizacaoService;
    }

    @GetMapping("/inventario/localizacoes")
    public String listarLocalizacoes(Model model) {
        model.addAttribute("localizacoes", localizacaoService.listarTodas());
        return "localizacoes/lista";
    }

    @GetMapping("/inventario/localizacoes/nova")
    public String exibirFormularioCadastro(Model model) {
        model.addAttribute(
                "cadastro",
                new LocalizacaoCadastroRequest("", "", "")
        );

        return "localizacoes/cadastro";
    }

    @PostMapping("/inventario/localizacoes/nova")
    public String cadastrarLocalizacao(
            @Valid @ModelAttribute("cadastro")
            LocalizacaoCadastroRequest request,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            return "localizacoes/cadastro";
        }

        try {
            localizacaoService.cadastrar(
                    request.codigo(),
                    request.nome(),
                    request.descricao()
            );

        } catch (LocalizacaoJaCadastradaException exception) {
            resultado.rejectValue(
                    "codigo",
                    "codigo.duplicado",
                    exception.getMessage()
            );

            return "localizacoes/cadastro";
        }

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Localização cadastrada com sucesso."
        );

        return "redirect:/inventario/localizacoes";
    }

    @GetMapping("/inventario/localizacoes/{id}/editar")
    public String exibirFormularioEdicao(
            @PathVariable("id") Long id,
            Model model) {

        Localizacao localizacao = localizacaoService.buscarPorId(id);

        model.addAttribute("localizacao", localizacao);
        model.addAttribute(
                "alteracao",
                new LocalizacaoAlteracaoRequest(
                        localizacao.getNome(),
                        localizacao.getDescricao()
                )
        );

        return "localizacoes/editar";
    }

    @PostMapping("/inventario/localizacoes/{id}/editar")
    public String alterarLocalizacao(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("alteracao")
            LocalizacaoAlteracaoRequest request,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            model.addAttribute(
                    "localizacao",
                    localizacaoService.buscarPorId(id)
            );

            return "localizacoes/editar";
        }

        localizacaoService.alterarDados(
                id,
                request.nome(),
                request.descricao()
        );

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Localização atualizada com sucesso."
        );

        return "redirect:/inventario/localizacoes";
    }

    @PostMapping("/inventario/localizacoes/{id}/inativar")
    public String inativarLocalizacao(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        try {
            localizacaoService.inativar(id);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Localização inativada com sucesso."
            );

        } catch (ResponseStatusException erro) {

            if (!HttpStatus.CONFLICT.equals(erro.getStatusCode())) {
                throw erro;
            }

            redirectAttributes.addFlashAttribute(
                    "erro",
                    erro.getReason()
            );
        }

        return "redirect:/inventario/localizacoes";
    }

    @PostMapping("/inventario/localizacoes/{id}/reativar")
    public String reativarLocalizacao(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        localizacaoService.reativar(id);

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Localização reativada com sucesso."
        );

        return "redirect:/inventario/localizacoes";
    }
}