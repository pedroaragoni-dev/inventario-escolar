package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;
import java.util.List;
import br.com.pedroaragoni.inventario.model.StatusFuncionamento;
import org.springframework.data.repository.query.Param;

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

    @Query("""
        SELECT e FROM Equipamento e
        WHERE (:codigo = '' OR e.identificadorInterno = :codigo)
          AND (:status IS NULL OR e.statusFuncionamento = :status)
          AND (:localizacaoId IS NULL OR e.localizacao.id = :localizacaoId)
            ORDER BY LENGTH(e.identificadorInterno) ASC,
                 e.identificadorInterno ASC
        """)
    List<Equipamento> buscarFiltrados(
            @Param("codigo") String codigo,
            @Param("status") StatusFuncionamento status,
            @Param("localizacaoId") Long localizacaoId);
}
