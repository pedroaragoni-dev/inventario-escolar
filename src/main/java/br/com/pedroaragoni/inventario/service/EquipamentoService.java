package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Equipamento;
import br.com.pedroaragoni.inventario.repository.EquipamentoRepository;
import org.springframework.stereotype.Service;
import br.com.pedroaragoni.inventario.exception.EquipamentoJaCadastradoException;
import br.com.pedroaragoni.inventario.model.Modelo;
import br.com.pedroaragoni.inventario.model.Localizacao;
import br.com.pedroaragoni.inventario.model.StatusFuncionamento;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
import br.com.pedroaragoni.inventario.exception.EquipamentoNaoEncontradoException;
import java.util.List;
import br.com.pedroaragoni.inventario.exception.RegistroInativoException;
import br.com.pedroaragoni.inventario.dto.DashboardResumoResponse;
import br.com.pedroaragoni.inventario.dto.DashboardLocalizacaoResponse;
import br.com.pedroaragoni.inventario.model.MovimentacaoEquipamento;
import br.com.pedroaragoni.inventario.repository.MovimentacaoEquipamentoRepository;
import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.exception.ModeloNaoEncontradoException;
import br.com.pedroaragoni.inventario.exception.LocalizacaoNaoEncontradaException;

@Service
public class EquipamentoService {

    private final EquipamentoRepository equipamentoRepository;
    private final ModeloService modeloService;
    private final LocalizacaoService localizacaoService;
    private final MovimentacaoEquipamentoRepository movimentacaoRepository;
    private final EscolaService escolaService;

    public EquipamentoService(
            EquipamentoRepository equipamentoRepository,
            ModeloService modeloService,
            LocalizacaoService localizacaoService,
            MovimentacaoEquipamentoRepository movimentacaoRepository,
            EscolaService escolaService) {

        this.equipamentoRepository = equipamentoRepository;
        this.modeloService = modeloService;
        this.localizacaoService = localizacaoService;
        this.movimentacaoRepository = movimentacaoRepository;
        this.escolaService = escolaService;
    }

    public List<Equipamento> listarTodos() {
        return listarFiltrados(null, null, null, null);
    }

    @Transactional
    public Equipamento cadastrar(
            String numeroSerie,
            Long modeloId,
            Long localizacaoId,
            StatusFuncionamento statusFuncionamento,
            String observacoes) {

        Escola escola = escolaService.obterEscolaAtual();

        Modelo modelo = modeloService.buscarPorId(modeloId);
        Localizacao localizacao = localizacaoService.buscarPorId(localizacaoId);

        // Verifica se o modelo pertence à escola atual.
        if (!modelo.getEscola().getId().equals(escola.getId())) {
            throw new ModeloNaoEncontradoException(modeloId);
        }

        // Verifica se a localização pertence à escola atual.
        if (!localizacao.getEscola().getId().equals(escola.getId())) {
            throw new LocalizacaoNaoEncontradaException(localizacaoId);
        }

        if (!modelo.isAtivo()) {
            throw new RegistroInativoException(
                    "Não é possível cadastrar equipamento com modelo inativo");
        }

        if (!localizacao.isAtivo()) {
            throw new RegistroInativoException(
                    "Não é possível cadastrar equipamento em localização inativa");
        }

        if (equipamentoRepository.existsByNumeroSerieAndEscola(
                numeroSerie, escola)) {

            throw new EquipamentoJaCadastradoException();
        }

        Long numero = equipamentoRepository.obterProximoNumeroCodigo(
                escola.getId());
        String codigo = "EQ-" + numero;

        Equipamento equipamento = new Equipamento(
                codigo,
                numeroSerie,
                modelo,
                localizacao,
                statusFuncionamento,
                observacoes,
                escola
        );

        return equipamentoRepository.save(equipamento);
    }

    public Equipamento buscarPorId(Long id) {
        return equipamentoRepository.findByIdAndEscola(
                        id, escolaService.obterEscolaAtual())
                .orElseThrow(() ->
                        new EquipamentoNaoEncontradoException(id));
    }

    public Equipamento buscarPorCodigo(String codigo) {
        return equipamentoRepository
                .findByIdentificadorInternoAndEscola(
                        codigo, escolaService.obterEscolaAtual())
                .orElseThrow(() ->
                        new EquipamentoNaoEncontradoException(codigo));
    }

    @Transactional
    public Equipamento alterarCondicao(
            Long id,
            StatusFuncionamento statusFuncionamento,
            String observacoes) {

        Equipamento equipamento = buscarPorId(id);
        equipamento.alterarStatusFuncionamento(statusFuncionamento);
        equipamento.alterarObservacoes(observacoes);

        return equipamentoRepository.save(equipamento);
    }

    @Transactional
    public Equipamento alterarLocalizacao(Long id, Long localizacaoId) {

        Equipamento equipamento = buscarPorId(id);

        Localizacao origem = equipamento.getLocalizacao();
        Localizacao destino = localizacaoService.buscarPorId(localizacaoId);

        Escola escola = escolaService.obterEscolaAtual();

        // Impede a transferência de equipamentos de outra escola.
        if (!equipamento.getEscola().getId().equals(escola.getId())) {
            throw new EquipamentoNaoEncontradoException(id);
        }

        // Impede transferências para localizações de outra escola.
        if (!destino.getEscola().getId().equals(escola.getId())) {
            throw new LocalizacaoNaoEncontradaException(localizacaoId);
        }

        // Impede transferências para localizações inativas.
        if (!destino.isAtivo()) {
            throw new RegistroInativoException(
                    "Não é possível transferir equipamento para localização inativa");
        }

        // Evita registrar uma movimentação sem mudança de local.
        if (origem.getId().equals(destino.getId())) {
            return equipamento;
        }

        // Cria o registro histórico da transferência.
        MovimentacaoEquipamento movimentacao =
                new MovimentacaoEquipamento(
                        equipamento,
                        origem,
                        destino
                );

        // Atualiza a localização atual.
        equipamento.alterarLocalizacao(destino);

        // Salva a movimentação.
        movimentacaoRepository.save(movimentacao);

        return equipamentoRepository.save(equipamento);
    }

    // Consulta o histórico de movimentações do equipamento.
    @Transactional(readOnly = true)
    public List<MovimentacaoEquipamento> listarMovimentacoes(
            Long equipamentoId) {

        Equipamento equipamento = buscarPorId(equipamentoId);

        return movimentacaoRepository
                .findByEquipamento_IdAndEscolaOrderByDataMovimentacaoDescIdDesc(
                        equipamentoId,
                        equipamento.getEscola());
    }

    @Transactional
    public Equipamento inativar(Long id) {
        Equipamento equipamento = buscarPorId(id);
        equipamento.inativar();
        return equipamentoRepository.save(equipamento);
    }

    @Transactional
    public Equipamento reativar(Long id) {
        Equipamento equipamento = buscarPorId(id);
        equipamento.reativar();
        return equipamentoRepository.save(equipamento);
    }

    public List<Equipamento> listarAtivos() {
        return listarFiltrados(null, null, null, true);
    }

    public List<Equipamento> listarAtivosPorLocalizacao(
            Long localizacaoId) {

        return listarFiltrados(
                null, null, localizacaoId, true);
    }

    public long contarAtivosPorLocalizacao(Long localizacaoId) {

        Localizacao localizacao =
                localizacaoService.buscarPorId(localizacaoId);

        return equipamentoRepository
                .countByLocalizacao_IdAndEscolaAndAtivoTrue(
                        localizacaoId,
                        localizacao.getEscola());
    }

    public List<Equipamento> listarAtivosPorStatus(
            StatusFuncionamento statusFuncionamento) {

        return listarFiltrados(
                null, List.of(statusFuncionamento), null, true);
    }

    public List<Equipamento> listarPorStatus(
            StatusFuncionamento statusFuncionamento) {

        return listarFiltrados(
                null, List.of(statusFuncionamento), null, null);
    }

    // Pesquisa equipamentos da escola atual.
    public List<Equipamento> listarFiltrados(
            String codigo,
            List<StatusFuncionamento> status,
            Long localizacaoId,
            Boolean ativo) {

        Escola escola = escolaService.obterEscolaAtual();

        String codigoFiltro = "";

        // Normaliza o código digitado pelo usuário.
        if (codigo != null && !codigo.isBlank()) {

            codigoFiltro = codigo.strip().toUpperCase(Locale.ROOT);

            if (codigoFiltro.matches("[0-9]+")) {
                codigoFiltro = "EQ-" + codigoFiltro;
            }

            if (codigoFiltro.matches("EQ-[0-9]+")) {
                codigoFiltro = codigoFiltro.replaceFirst(
                        "^EQ-0+(?=[0-9])", "EQ-");
            }
        }

        // Valida a localização informada.
        if (localizacaoId != null) {
            localizacaoService.buscarPorId(localizacaoId);
        }

        // Considera todos os estados quando nenhum for selecionado.
        List<StatusFuncionamento> statusFiltro =
                (status == null || status.isEmpty())
                        ? List.of(StatusFuncionamento.values())
                        : status;

        return equipamentoRepository.buscarFiltrados(
                escola,
                codigoFiltro,
                statusFiltro,
                localizacaoId,
                ativo
        );
    }

    // Obtém os indicadores do Dashboard da escola atual.
    @Transactional(readOnly = true)
    public DashboardResumoResponse obterResumoDashboard() {

        Escola escola = escolaService.obterEscolaAtual();

        long total = equipamentoRepository.countByEscola(escola);

        long ativos = equipamentoRepository
                .countByEscolaAndAtivoTrue(escola);

        long inativos = equipamentoRepository
                .countByEscolaAndAtivoFalse(escola);

        long ok = equipamentoRepository
                .countByEscolaAndStatusFuncionamentoAndAtivoTrue(
                        escola,
                        StatusFuncionamento.OK);

        long atencao = equipamentoRepository
                .countByEscolaAndStatusFuncionamentoAndAtivoTrue(
                        escola,
                        StatusFuncionamento.ATENCAO);

        long criticos = equipamentoRepository
                .countByEscolaAndStatusFuncionamentoAndAtivoTrue(
                        escola,
                        StatusFuncionamento.CRITICO);

        return new DashboardResumoResponse(
                total,
                ativos,
                inativos,
                ok,
                atencao,
                criticos
        );
    }

    // Obtém a distribuição dos equipamentos por localização.
    @Transactional(readOnly = true)
    public List<DashboardLocalizacaoResponse>
    obterResumoPorLocalizacao() {

        return equipamentoRepository
                .contarEquipamentosPorLocalizacao(
                        escolaService.obterEscolaAtual());
    }
}