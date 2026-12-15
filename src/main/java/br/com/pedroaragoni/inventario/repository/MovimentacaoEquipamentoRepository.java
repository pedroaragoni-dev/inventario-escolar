package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.MovimentacaoEquipamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimentacaoEquipamentoRepository
        extends JpaRepository<MovimentacaoEquipamento, Long> {

    List<MovimentacaoEquipamento>
    findByEquipamento_IdOrderByDataMovimentacaoDescIdDesc(
            Long equipamentoId);
}