package com.estoque.repository;

import com.estoque.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    Optional<Produto> findByCodigo(String codigo);

    List<Produto> findByAtivoTrue();

    List<Produto> findByNomeContainingIgnoreCaseAndAtivoTrue(String nome);

    List<Produto> findByCategoriaIdAndAtivoTrue(Long categoriaId);

    // Produtos com estoque abaixo do mínimo
    @Query("SELECT p FROM Produto p WHERE p.ativo = true AND p.quantidadeAtual <= p.quantidadeMinima")
    List<Produto> findProdutosComEstoqueBaixo();

    // Produtos sem estoque ou em nível crítico
    @Query("SELECT p FROM Produto p WHERE p.ativo = true AND (p.quantidadeAtual = 0 OR p.quantidadeAtual < (p.quantidadeMinima / 2.0))")
    List<Produto> findProdutosEmNivelCritico();

    // Total em estoque
    @Query("SELECT COALESCE(SUM(p.quantidadeAtual), 0) FROM Produto p WHERE p.ativo = true")
    Long totalItensEmEstoque();

    boolean existsByCodigo(String codigo);
}
