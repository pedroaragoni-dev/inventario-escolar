package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.dto.DashboardLocalizacaoResponse;
import br.com.pedroaragoni.inventario.model.Equipamento;
import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.model.StatusFuncionamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EquipamentoRepository
        extends JpaRepository<Equipamento, Long> {

    // Verifica duplicidade do número de série na escola.
    boolean existsByNumeroSerieAndEscola(
            String numeroSerie, Escola escola);

    // Gera o próximo número individualmente para cada escola.
    @Query(value = "SELECT proximo_codigo_equipamento(:escolaId)",
            nativeQuery = true)
    Long obterProximoNumeroCodigo(
            @Param("escolaId") Long escolaId);

    // Busca equipamento pelo ID e escola.
    Optional<Equipamento> findByIdAndEscola(
            Long id, Escola escola);

    // Busca equipamento pelo código interno e escola.
    Optional<Equipamento> findByIdentificadorInternoAndEscola(
            String identificadorInterno, Escola escola);

    // Conta equipamentos ativos de uma localização.
    long countByLocalizacao_IdAndEscolaAndAtivoTrue(
            Long localizacaoId, Escola escola);

    // Busca equipamentos utilizando filtros opcionais.
    @Query("""
        SELECT e FROM Equipamento e
        WHERE e.escola = :escola
          AND (:codigo = '' OR e.identificadorInterno = :codigo)
          AND e.statusFuncionamento IN :status
          AND (:localizacaoId IS NULL OR e.localizacao.id = :localizacaoId)
          AND (:ativo IS NULL OR e.ativo = :ativo)
        ORDER BY LENGTH(e.identificadorInterno) ASC,
                 e.identificadorInterno ASC
        """)
    List<Equipamento> buscarFiltrados(
            @Param("escola") Escola escola,
            @Param("codigo") String codigo,
            @Param("status") List<StatusFuncionamento> status,
            @Param("localizacaoId") Long localizacaoId,
            @Param("ativo") Boolean ativo);

    // Indicadores do Dashboard.
    long countByEscola(Escola escola);

    long countByEscolaAndAtivoTrue(Escola escola);

    long countByEscolaAndAtivoFalse(Escola escola);

    long countByEscolaAndStatusFuncionamentoAndAtivoTrue(
            Escola escola,
            StatusFuncionamento statusFuncionamento);

    // Distribuição de equipamentos ativos por localização.
    @Query("""
        SELECT new br.com.pedroaragoni.inventario.dto.DashboardLocalizacaoResponse(
            l.id,
            l.nome,
            COUNT(e.id)
        )
        FROM Localizacao l
        LEFT JOIN Equipamento e
            ON e.localizacao = l
            AND e.escola = :escola
            AND e.ativo = true
        WHERE l.ativo = true
          AND l.escola = :escola
        GROUP BY l.id, l.nome
        ORDER BY COUNT(e.id) DESC, l.nome ASC
        """)
    List<DashboardLocalizacaoResponse> contarEquipamentosPorLocalizacao(
            @Param("escola") Escola escola);
}