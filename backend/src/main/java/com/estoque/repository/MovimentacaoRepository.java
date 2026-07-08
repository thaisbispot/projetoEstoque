package com.estoque.repository;

import com.estoque.model.Movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {

    List<Movimentacao> findByProdutoIdOrderByCriadoEmDesc(Long produtoId);

    List<Movimentacao> findAllByOrderByCriadoEmDesc();

    @Query("SELECT m FROM Movimentacao m ORDER BY m.criadoEm DESC")
    List<Movimentacao> findRecentMovimentacoes();

    @Query("SELECT COALESCE(SUM(m.quantidade), 0) FROM Movimentacao m WHERE m.produto.id = :produtoId AND m.tipo = 'ENTRADA'")
    Long totalEntradasPorProduto(@Param("produtoId") Long produtoId);

    @Query("SELECT COALESCE(SUM(m.quantidade), 0) FROM Movimentacao m WHERE m.produto.id = :produtoId AND m.tipo = 'SAIDA'")
    Long totalSaidasPorProduto(@Param("produtoId") Long produtoId);
}
