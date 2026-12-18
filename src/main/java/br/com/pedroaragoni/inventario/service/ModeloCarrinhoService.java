package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Carrinho;
import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.model.Modelo;
import br.com.pedroaragoni.inventario.repository.CarrinhoRepository;
import br.com.pedroaragoni.inventario.repository.ModeloCarrinhoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ModeloCarrinhoService {

    private final ModeloCarrinhoRepository modeloCarrinhoRepository;
    private final CarrinhoRepository carrinhoRepository;
    private final ModeloService modeloService;
    private final EscolaService escolaService;
    private final EntityManager entityManager;

    public ModeloCarrinhoService(
            ModeloCarrinhoRepository modeloCarrinhoRepository,
            CarrinhoRepository carrinhoRepository,
            ModeloService modeloService,
            EscolaService escolaService,
            EntityManager entityManager) {

        this.modeloCarrinhoRepository = modeloCarrinhoRepository;
        this.carrinhoRepository = carrinhoRepository;
        this.modeloService = modeloService;
        this.escolaService = escolaService;
        this.entityManager = entityManager;
    }

    // Busca os identificadores dos carrinhos associados.
    @Transactional(readOnly = true)
    public List<Long> buscarIdsCarrinhosPorModelo(Long modeloId) {

        Modelo modelo = modeloService.buscarPorId(modeloId);

        return modeloCarrinhoRepository
                .buscarIdsCarrinhosPorModelo(
                        modelo.getEscola().getId(),
                        modelo.getId()
                );
    }

    // Lista os carrinhos ativos associados ao modelo.
    @Transactional(readOnly = true)
    public List<Carrinho> listarCarrinhosDoModelo(Long modeloId) {

        Escola escola = escolaService.obterEscolaAtual();

        Set<Long> idsAssociados = new HashSet<>(
                buscarIdsCarrinhosPorModelo(modeloId)
        );

        return carrinhoRepository
                .findByEscolaAndAtivoTrueOrderByNomeAsc(escola)
                .stream()
                .filter(carrinho ->
                        idsAssociados.contains(carrinho.getId()))
                .toList();
    }

    // Atualiza os carrinhos de referência de um modelo.
    public void atualizarReferencias(
            Long modeloId,
            List<Long> carrinhosSelecionados) {

        Modelo modelo = modeloService.buscarPorId(modeloId);

        Escola escola = modelo.getEscola();

        // Evita alterações simultâneas nas referências do modelo.
        entityManager.lock(
                modelo,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (!modelo.isAtivo()) {
            throw new IllegalStateException(
                    "Não é possível alterar as referências "
                            + "de um modelo inativo."
            );
        }

        // Permite salvar sem nenhum carrinho selecionado.
        Set<Long> idsSelecionados =
                carrinhosSelecionados == null
                        ? new HashSet<>()
                        : new HashSet<>(carrinhosSelecionados);

        // Obtém os carrinhos ativos da escola atual.
        Set<Long> idsPermitidos = carrinhoRepository
                .findByEscolaAndAtivoTrueOrderByNomeAsc(escola)
                .stream()
                .map(Carrinho::getId)
                .collect(Collectors.toSet());

        // Impede a seleção de carrinhos inválidos.
        if (!idsPermitidos.containsAll(idsSelecionados)) {

            throw new IllegalArgumentException(
                    "Um ou mais carrinhos selecionados "
                            + "são inválidos ou estão inativos."
            );
        }

        // Remove as referências anteriores.
        modeloCarrinhoRepository.removerAssociacoesDoModelo(
                escola.getId(),
                modelo.getId()
        );

        // Salva as referências selecionadas.
        for (Long carrinhoId : idsSelecionados) {

            modeloCarrinhoRepository.associar(
                    escola.getId(),
                    modelo.getId(),
                    carrinhoId
            );
        }
    }

    // Lista os modelos ativos associados ao carrinho.
    @Transactional(readOnly = true)
    public List<Modelo> listarModelosDoCarrinho(Long carrinhoId) {

        Escola escola = escolaService.obterEscolaAtual();

        Set<Long> idsAssociados = new HashSet<>(
                modeloCarrinhoRepository.buscarIdsModelosPorCarrinho(
                        escola.getId(),
                        carrinhoId
                )
        );

        return modeloService.listarAtivos()
                .stream()
                .filter(modelo ->
                        idsAssociados.contains(modelo.getId()))
                .sorted(java.util.Comparator.comparing(
                        Modelo::getNome,
                        String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}