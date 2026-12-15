package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.MovimentacaoEquipamento;
import br.com.pedroaragoni.inventario.model.Escola;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimentacaoEquipamentoRepository
        extends JpaRepository<MovimentacaoEquipamento, Long> {

    // Histórico do equipamento restrito à escola atual.
    List<MovimentacaoEquipamento>
    findByEquipamento_IdAndEscolaOrderByDataMovimentacaoDescIdDesc(
            Long equipamentoId,
            Escola escola);
}