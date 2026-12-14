package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.dto.DashboardLocalizacaoResponse;
import br.com.pedroaragoni.inventario.model.Equipamento;
import br.com.pedroaragoni.inventario.model.StatusFuncionamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

    boolean existsByNumeroSerie(String numeroSerie);

    @Query(value = "SELECT nextval('equipamento_codigo_seq')", nativeQuery = true)
    Long obterProximoNumeroCodigo();

    Optional<Equipamento> findByIdentificadorInterno(String identificadorInterno);

    List<Equipamento> findByAtivoTrue();

    List<Equipamento> findByLocalizacao_IdAndAtivoTrue(Long localizacaoId);

    long countByLocalizacao_IdAndAtivoTrue(Long localizacaoId);

    List<Equipamento> findByStatusFuncionamentoAndAtivoTrue(
            StatusFuncionamento statusFuncionamento);

    List<Equipamento> findByStatusFuncionamentoOrderByIdentificadorInternoAsc(
            StatusFuncionamento statusFuncionamento);

    List<Equipamento> findByLocalizacao_IdOrderByIdentificadorInternoAsc(
            Long localizacaoId);

    List<Equipamento> findByStatusFuncionamentoAndLocalizacao_IdOrderByIdentificadorInternoAsc(
            StatusFuncionamento statusFuncionamento,
            Long localizacaoId);

    // Busca equipamentos utilizando filtros opcionais.
    // Busca equipamentos utilizando filtros opcionais.
    // Busca equipamentos utilizando filtros opcionais.
    @Query("""
    SELECT e FROM Equipamento e
    WHERE (:codigo = '' OR e.identificadorInterno = :codigo)
      AND e.statusFuncionamento IN :status
      AND (:localizacaoId IS NULL OR e.localizacao.id = :localizacaoId)
      AND (:ativo IS NULL OR e.ativo = :ativo)
    ORDER BY LENGTH(e.identificadorInterno) ASC,
             e.identificadorInterno ASC
    """)
    List<Equipamento> buscarFiltrados(
            @Param("codigo") String codigo,
            @Param("status") List<StatusFuncionamento> status,
            @Param("localizacaoId") Long localizacaoId,
            @Param("ativo") Boolean ativo);

    // Conta todos os equipamentos ativos.
    long countByAtivoTrue();

    // Conta todos os equipamentos inativos.
    long countByAtivoFalse();

    // Conta os equipamentos ativos por estado de funcionamento.
    long countByStatusFuncionamentoAndAtivoTrue(
            StatusFuncionamento statusFuncionamento);

    // Conta os equipamentos ativos de cada localização ativa.
    // Inclui localizações que ainda não possuem equipamentos.
    @Query("""
        SELECT new br.com.pedroaragoni.inventario.dto.DashboardLocalizacaoResponse(
            l.id,
            l.nome,
            COUNT(e.id)
        )
        FROM Localizacao l
        LEFT JOIN Equipamento e
            ON e.localizacao = l AND e.ativo = true
        WHERE l.ativo = true
        GROUP BY l.id, l.nome
        ORDER BY COUNT(e.id) DESC, l.nome ASC
        """)
    List<DashboardLocalizacaoResponse> contarEquipamentosPorLocalizacao();

}