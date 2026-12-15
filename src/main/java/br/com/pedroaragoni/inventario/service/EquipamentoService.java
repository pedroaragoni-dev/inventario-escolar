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

@Service
public class EquipamentoService {

    private final EquipamentoRepository equipamentoRepository;
    private final ModeloService modeloService;
    private final LocalizacaoService localizacaoService;
    private final MovimentacaoEquipamentoRepository movimentacaoRepository;

    public EquipamentoService(
            EquipamentoRepository equipamentoRepository,
            ModeloService modeloService,
            LocalizacaoService localizacaoService,
            MovimentacaoEquipamentoRepository movimentacaoRepository) {

        this.equipamentoRepository = equipamentoRepository;
        this.modeloService = modeloService;
        this.localizacaoService = localizacaoService;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    public List<Equipamento> listarTodos() {
        return equipamentoRepository.buscarFiltrados(
                "",
                List.of(StatusFuncionamento.values()),
                null,
                null
        );
    }

    @Transactional
    public Equipamento cadastrar(
            String numeroSerie,
            Long modeloId,
            Long localizacaoId,
            StatusFuncionamento statusFuncionamento,
            String observacoes) {

        Modelo modelo = modeloService.buscarPorId(modeloId);
        Localizacao localizacao = localizacaoService.buscarPorId(localizacaoId);

        if (!modelo.isAtivo()) {
            throw new RegistroInativoException(
                    "Não é possível cadastrar equipamento com modelo inativo");
        }

        if (!localizacao.isAtivo()) {
            throw new RegistroInativoException(
                    "Não é possível cadastrar equipamento em localização inativa");
        }

        if (equipamentoRepository.existsByNumeroSerie(numeroSerie)) {
            throw new EquipamentoJaCadastradoException();
        }

        Long numero = equipamentoRepository.obterProximoNumeroCodigo();
        String codigo = "EQ-" + numero;

        Equipamento equipamento = new Equipamento(
                codigo,
                numeroSerie,
                modelo,
                localizacao,
                statusFuncionamento,
                observacoes
        );

        return equipamentoRepository.save(equipamento);
    }

    public Equipamento buscarPorId(Long id) {
        return equipamentoRepository.findById(id)
                .orElseThrow(() -> new EquipamentoNaoEncontradoException(id));
    }

    public Equipamento buscarPorCodigo(String codigo) {
        return equipamentoRepository.findByIdentificadorInterno(codigo)
                .orElseThrow(() -> new EquipamentoNaoEncontradoException(codigo));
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

        return movimentacaoRepository
                .findByEquipamento_IdOrderByDataMovimentacaoDescIdDesc(
                        equipamentoId);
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
        return equipamentoRepository.findByAtivoTrue();
    }

    public List<Equipamento> listarAtivosPorLocalizacao(Long localizacaoId) {
        localizacaoService.buscarPorId(localizacaoId);

        return equipamentoRepository
                .findByLocalizacao_IdAndAtivoTrue(localizacaoId);
    }

    public long contarAtivosPorLocalizacao(Long localizacaoId) {
        localizacaoService.buscarPorId(localizacaoId);
        return equipamentoRepository
                .countByLocalizacao_IdAndAtivoTrue(localizacaoId);
    }

    public List<Equipamento> listarAtivosPorStatus(
            StatusFuncionamento statusFuncionamento) {

        return equipamentoRepository
                .findByStatusFuncionamentoAndAtivoTrue(statusFuncionamento);
    }

    public List<Equipamento> listarPorStatus(
            StatusFuncionamento statusFuncionamento) {

        return equipamentoRepository.buscarFiltrados(
                "",
                List.of(statusFuncionamento),
                null,
                null
        );
    }

    public List<Equipamento> listarFiltrados(
            String codigo,
            List<StatusFuncionamento> status,
            Long localizacaoId,
            Boolean ativo) {

        String codigoFiltro = "";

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

        if (localizacaoId != null) {
            localizacaoService.buscarPorId(localizacaoId);
        }

        // Se nenhum estado for selecionado, considera todos.
        List<StatusFuncionamento> statusFiltro =
                (status == null || status.isEmpty())
                        ? List.of(StatusFuncionamento.values())
                        : status;

        return equipamentoRepository.buscarFiltrados(
                codigoFiltro,
                statusFiltro,
                localizacaoId,
                ativo
        );
    }

    @Transactional(readOnly = true)
    public DashboardResumoResponse obterResumoDashboard() {

        long total = equipamentoRepository.count();

        long ativos = equipamentoRepository.countByAtivoTrue();

        long inativos = equipamentoRepository.countByAtivoFalse();

        long ok = equipamentoRepository
                .countByStatusFuncionamentoAndAtivoTrue(
                        StatusFuncionamento.OK);

        long atencao = equipamentoRepository
                .countByStatusFuncionamentoAndAtivoTrue(
                        StatusFuncionamento.ATENCAO);

        long criticos = equipamentoRepository
                .countByStatusFuncionamentoAndAtivoTrue(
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

    @Transactional(readOnly = true)
    public List<DashboardLocalizacaoResponse>
    obterResumoPorLocalizacao() {

        return equipamentoRepository
                .contarEquipamentosPorLocalizacao();
    }
}