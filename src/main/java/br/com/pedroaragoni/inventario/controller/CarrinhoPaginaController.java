package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.dto.CarrinhoForm;
import br.com.pedroaragoni.inventario.exception.LocalizacaoNaoEncontradaException;
import br.com.pedroaragoni.inventario.service.CarrinhoService;
import br.com.pedroaragoni.inventario.service.LocalizacaoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PathVariable;
import br.com.pedroaragoni.inventario.dto.CarrinhoAlteracaoRequest;
import br.com.pedroaragoni.inventario.model.Carrinho;
import org.springframework.web.bind.annotation.RequestParam;
import br.com.pedroaragoni.inventario.service.ModeloCarrinhoService;

@Controller
@RequestMapping("/inventario/carrinhos")
public class CarrinhoPaginaController {

    private final CarrinhoService carrinhoService;
    private final LocalizacaoService localizacaoService;
    private final ModeloCarrinhoService modeloCarrinhoService;

    public CarrinhoPaginaController(
            CarrinhoService carrinhoService,
            LocalizacaoService localizacaoService,
            ModeloCarrinhoService modeloCarrinhoService) {

        this.carrinhoService = carrinhoService;
        this.localizacaoService = localizacaoService;
        this.modeloCarrinhoService = modeloCarrinhoService;
    }

    // Exibe os carrinhos da escola.
    @GetMapping
    public String listarCarrinhos(Model model) {

        model.addAttribute(
                "carrinhos",
                carrinhoService.listarTodos()
        );

        return "carrinhos/lista";
    }

    // Exibe o formulário de cadastro.
    @GetMapping("/novo")
    public String exibirFormularioCadastro(Model model) {

        model.addAttribute(
                "cadastro",
                new CarrinhoForm("", null, null, null, "")
        );

        model.addAttribute(
                "localizacoes",
                localizacaoService.listarAtivas()
        );

        return "carrinhos/cadastro";
    }

    // Recebe e valida os dados do cadastro.
    @PostMapping("/novo")
    public String cadastrarCarrinho(
            @Valid @ModelAttribute("cadastro") CarrinhoForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {

            model.addAttribute(
                    "localizacoes",
                    localizacaoService.listarAtivas()
            );

            return "carrinhos/cadastro";
        }

        try {
            carrinhoService.cadastrar(
                    form.nome(),
                    form.localizacaoId(),
                    form.capacidadeEquipamentos(),
                    form.quantidadeCarregadores(),
                    form.observacoes()
            );

        } catch (LocalizacaoNaoEncontradaException erro) {

            resultado.rejectValue(
                    "localizacaoId",
                    "localizacao.invalida",
                    "Selecione uma localização válida."
            );

        } catch (IllegalArgumentException erro) {

            resultado.reject(
                    "cadastro.invalido",
                    erro.getMessage()
            );
        }

        if (resultado.hasErrors()) {

            model.addAttribute(
                    "localizacoes",
                    localizacaoService.listarAtivas()
            );

            return "carrinhos/cadastro";
        }

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Carrinho cadastrado com sucesso!"
        );

        return "redirect:/inventario/carrinhos";
    }

    // Exibe os detalhes de um carrinho da escola.
    @GetMapping("/{id}")
    public String exibirDetalhes(
            @PathVariable("id") Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute(
                    "carrinho",
                    carrinhoService.buscarPorId(id)
            );

            model.addAttribute(
                    "modelosReferencia",
                    modeloCarrinhoService.listarModelosDoCarrinho(id)
            );

            return "carrinhos/detalhes";

        } catch (IllegalArgumentException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Carrinho não encontrado."
            );

            return "redirect:/inventario/carrinhos";
        }
    }

    // Exibe o formulário com os dados atuais do carrinho.
    @GetMapping("/{id}/editar")
    public String exibirFormularioEdicao(
            @PathVariable("id") Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Carrinho carrinho = carrinhoService.buscarPorId(id);

            model.addAttribute("carrinho", carrinho);

            model.addAttribute(
                    "edicao",
                    new CarrinhoAlteracaoRequest(
                            carrinho.getNome(),
                            carrinho.getCapacidadeEquipamentos(),
                            carrinho.getQuantidadeCarregadores(),
                            carrinho.getObservacoes()
                    )
            );

            return "carrinhos/editar";

        } catch (IllegalArgumentException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Carrinho não encontrado."
            );

            return "redirect:/inventario/carrinhos";
        }
    }

    // Salva as alterações do carrinho.
    @PostMapping("/{id}/editar")
    public String editarCarrinho(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("edicao")
            CarrinhoAlteracaoRequest request,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        Carrinho carrinho;

        try {
            carrinho = carrinhoService.buscarPorId(id);

        } catch (IllegalArgumentException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Carrinho não encontrado."
            );

            return "redirect:/inventario/carrinhos";
        }

        model.addAttribute("carrinho", carrinho);

        if (resultado.hasErrors()) {
            return "carrinhos/editar";
        }

        try {
            carrinhoService.alterarDados(
                    id,
                    request.nome(),
                    request.capacidadeEquipamentos(),
                    request.quantidadeCarregadores(),
                    request.observacoes()
            );

        } catch (IllegalArgumentException erro) {

            resultado.reject(
                    "edicao.invalida",
                    erro.getMessage()
            );

            return "carrinhos/editar";
        }

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Carrinho atualizado com sucesso!"
        );

        return "redirect:/inventario/carrinhos/" + id;
    }

    // Exibe as localizações disponíveis para transferência.
    @GetMapping("/{id}/localizacao")
    public String exibirAlteracaoLocalizacao(
            @PathVariable("id") Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Carrinho carrinho = carrinhoService.buscarPorId(id);

            model.addAttribute("carrinho", carrinho);

            // Exclui a localização atual das opções de destino.
            model.addAttribute(
                    "localizacoes",
                    localizacaoService.listarAtivas()
                            .stream()
                            .filter(localizacao ->
                                    !localizacao.getId().equals(
                                            carrinho.getLocalizacao().getId()))
                            .toList()
            );

            return "carrinhos/localizacao";

        } catch (IllegalArgumentException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro", "Carrinho não encontrado.");

            return "redirect:/inventario/carrinhos";
        }
    }

    // Salva a nova localização do carrinho.
    @PostMapping("/{id}/localizacao")
    public String alterarLocalizacao(
            @PathVariable("id") Long id,
            @RequestParam(value = "localizacaoId", required = false)
            Long localizacaoId,
            RedirectAttributes redirectAttributes) {

        try {
            carrinhoService.alterarLocalizacao(id, localizacaoId);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Localização do carrinho alterada com sucesso!"
            );

        } catch (LocalizacaoNaoEncontradaException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Selecione uma localização válida."
            );

            return "redirect:/inventario/carrinhos/" + id + "/localizacao";

        } catch (IllegalArgumentException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro", erro.getMessage());

            return "redirect:/inventario/carrinhos/" + id + "/localizacao";
        }

        return "redirect:/inventario/carrinhos/" + id;
    }

    // Inativa o carrinho.
    @PostMapping("/{id}/inativar")
    public String inativarCarrinho(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        try {
            carrinhoService.inativar(id);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Carrinho inativado com sucesso!"
            );

        } catch (IllegalArgumentException | IllegalStateException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro", erro.getMessage());
        }

        return "redirect:/inventario/carrinhos/" + id;
    }

    // Reativa o carrinho.
    @PostMapping("/{id}/reativar")
    public String reativarCarrinho(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        try {
            carrinhoService.reativar(id);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Carrinho reativado com sucesso!"
            );

        } catch (IllegalArgumentException | IllegalStateException erro) {

            redirectAttributes.addFlashAttribute(
                    "erro", erro.getMessage());
        }

        return "redirect:/inventario/carrinhos/" + id;
    }
}