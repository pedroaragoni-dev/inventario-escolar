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
import br.com.pedroaragoni.inventario.service.ModeloService;
import br.com.pedroaragoni.inventario.dto.EquipamentoCadastroRequest;
import br.com.pedroaragoni.inventario.exception.EquipamentoJaCadastradoException;
import br.com.pedroaragoni.inventario.exception.RegistroInativoException;
import br.com.pedroaragoni.inventario.exception.ModeloNaoEncontradoException;
import br.com.pedroaragoni.inventario.exception.LocalizacaoNaoEncontradaException;
import java.util.List;
import br.com.pedroaragoni.inventario.service.ModeloCarrinhoService;
import br.com.pedroaragoni.inventario.model.Carrinho;

@Controller
public class EquipamentoPaginaController {

    private final EquipamentoService equipamentoService;
    private final LocalizacaoService localizacaoService;
    private final ModeloService modeloService;
    private final ModeloCarrinhoService modeloCarrinhoService;

    public EquipamentoPaginaController(
            EquipamentoService equipamentoService,
            LocalizacaoService localizacaoService,
            ModeloService modeloService,
            ModeloCarrinhoService modeloCarrinhoService) {

        this.equipamentoService = equipamentoService;
        this.localizacaoService = localizacaoService;
        this.modeloService = modeloService;
        this.modeloCarrinhoService = modeloCarrinhoService;
    }

    @GetMapping("/inventario")
    public String exibirInventario(
            @RequestParam(name = "codigo", required = false)
            String codigo,

            @RequestParam(name = "status", required = false)
            List<StatusFuncionamento> status,

            @RequestParam(name = "localizacaoId", required = false)
            Long localizacaoId,

            @RequestParam(name = "ativo", required = false)
            Boolean ativo,

            Model model) {

        // Remove valores nulos antes de utilizar a lista.
        status = status == null
                ? List.of()
                : status.stream()
                .filter(java.util.Objects::nonNull)
                .toList();

        // Busca os equipamentos conforme os filtros.
        model.addAttribute(
                "equipamentos",
                equipamentoService.listarFiltrados(
                        codigo, status, localizacaoId, ativo)
        );

        // Carrega as localizações disponíveis.
        model.addAttribute(
                "localizacoes",
                localizacaoService.listarTodas()
        );

        // Prepara os estados selecionados para o HTML.
        List<String> statusSelecionados = status.stream()
                .map(StatusFuncionamento::name)
                .toList();

        // Mantém os filtros preenchidos após a pesquisa.
        model.addAttribute("codigoSelecionado", codigo);
        model.addAttribute("statusSelecionados", statusSelecionados);
        model.addAttribute("localizacaoSelecionada", localizacaoId);
        model.addAttribute("ativoSelecionado", ativo);

        return "equipamentos/lista";
    }

    @GetMapping("/inventario/{id}")
    public String exibirDetalhes(
            @PathVariable("id") Long id,
            Model model) {

        Equipamento equipamento =
                equipamentoService.buscarPorId(id);

        model.addAttribute("equipamento", equipamento);

        // Busca os carrinhos ativos do modelo que estão
        // na mesma localização do equipamento.
        List<Carrinho> carrinhosReferencia =
                modeloCarrinhoService.listarCarrinhosDoModelo(
                                equipamento.getModelo().getId())
                        .stream()
                        .filter(carrinho ->
                                carrinho.getLocalizacao().getId()
                                        .equals(equipamento
                                                .getLocalizacao().getId()))
                        .toList();

        model.addAttribute(
                "carrinhosReferencia",
                carrinhosReferencia
        );

        // Mantém o histórico de movimentações.
        model.addAttribute(
                "movimentacoes",
                equipamentoService.listarMovimentacoes(id)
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

    @GetMapping("/inventario/novo")
    public String exibirFormularioCadastro(Model model) {

        model.addAttribute(
                "cadastro",
                new EquipamentoCadastroRequest(
                        "",
                        null,
                        null,
                        StatusFuncionamento.OK,
                        ""
                )
        );

        model.addAttribute("modelos", modeloService.listarAtivos());
        model.addAttribute("localizacoes", localizacaoService.listarAtivas());

        return "equipamentos/cadastro";
    }

    @PostMapping("/inventario/novo")
    public String cadastrarEquipamento(
            @Valid @ModelAttribute("cadastro")
            EquipamentoCadastroRequest request,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!resultado.hasErrors()) {
            try {
                Equipamento equipamento = equipamentoService.cadastrar(
                        request.numeroSerie(),
                        request.modeloId(),
                        request.localizacaoId(),
                        request.statusFuncionamento(),
                        request.observacoes()
                );

                redirectAttributes.addFlashAttribute(
                        "sucesso",
                        "Equipamento cadastrado com sucesso."
                );

                return "redirect:/inventario/" + equipamento.getId();

            } catch (EquipamentoJaCadastradoException exception) {
                resultado.rejectValue(
                        "numeroSerie",
                        "numeroSerie.duplicado",
                        exception.getMessage()
                );

            } catch (RegistroInativoException
                     | ModeloNaoEncontradoException
                     | LocalizacaoNaoEncontradaException exception) {

                resultado.reject(
                        "cadastro.invalido",
                        exception.getMessage()
                );
            }
        }

        model.addAttribute("modelos", modeloService.listarAtivos());
        model.addAttribute("localizacoes", localizacaoService.listarAtivas());

        return "equipamentos/cadastro";
    }
}