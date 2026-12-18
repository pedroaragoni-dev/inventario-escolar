package br.com.pedroaragoni.inventario.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ModeloCarrinhoRepository {

    private final JdbcClient jdbcClient;

    public ModeloCarrinhoRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // Busca os carrinhos associados a um modelo da escola.
    public List<Long> buscarIdsCarrinhosPorModelo(
            Long escolaId,
            Long modeloId) {

        return jdbcClient.sql("""
                SELECT id_carrinho
                FROM modelo_carrinho
                WHERE id_escola = :escolaId
                  AND id_modelo = :modeloId
                """)
                .param("escolaId", escolaId)
                .param("modeloId", modeloId)
                .query(Long.class)
                .list();
    }

    // Associa um modelo a um carrinho de referência.
    public void associar(
            Long escolaId,
            Long modeloId,
            Long carrinhoId) {

        jdbcClient.sql("""
                INSERT INTO modelo_carrinho
                    (id_escola, id_modelo, id_carrinho)
                VALUES
                    (:escolaId, :modeloId, :carrinhoId)
                ON CONFLICT DO NOTHING
                """)
                .param("escolaId", escolaId)
                .param("modeloId", modeloId)
                .param("carrinhoId", carrinhoId)
                .update();
    }

    // Remove as associações de um modelo da escola.
    public void removerAssociacoesDoModelo(
            Long escolaId,
            Long modeloId) {

        jdbcClient.sql("""
                DELETE FROM modelo_carrinho
                WHERE id_escola = :escolaId
                  AND id_modelo = :modeloId
                """)
                .param("escolaId", escolaId)
                .param("modeloId", modeloId)
                .update();
    }

    // Consulta os modelos associados a um carrinho.
    public List<Long> buscarIdsModelosPorCarrinho(
            Long escolaId,
            Long carrinhoId) {

        return jdbcClient.sql("""
                SELECT id_modelo
                FROM modelo_carrinho
                WHERE id_escola = :escolaId
                  AND id_carrinho = :carrinhoId
                """)
                .param("escolaId", escolaId)
                .param("carrinhoId", carrinhoId)
                .query(Long.class)
                .list();
    }
}