package com.estoque.service;

import com.estoque.dto.DashboardDTO;
import com.estoque.dto.ProdutoRequestDTO;
import com.estoque.model.Categoria;
import com.estoque.model.Produto;
import com.estoque.repository.CategoriaRepository;
import com.estoque.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    public List<Produto> listarTodos() {
        return produtoRepository.findByAtivoTrue();
    }

    public Optional<Produto> buscarPorId(Long id) {
        return produtoRepository.findById(id);
    }

    public List<Produto> buscarPorNome(String nome) {
        return produtoRepository.findByNomeContainingIgnoreCaseAndAtivoTrue(nome);
    }

    public List<Produto> buscarPorCategoria(Long categoriaId) {
        return produtoRepository.findByCategoriaIdAndAtivoTrue(categoriaId);
    }

    public List<Produto> listarComEstoqueBaixo() {
        return produtoRepository.findProdutosComEstoqueBaixo();
    }

    public List<Produto> listarEmNivelCritico() {
        return produtoRepository.findProdutosEmNivelCritico();
    }

    @Transactional
    public Produto cadastrar(ProdutoRequestDTO dto) {
        if (produtoRepository.existsByCodigo(dto.getCodigo())) {
            throw new IllegalArgumentException("Código de produto já existe: " + dto.getCodigo());
        }

        Produto produto = new Produto();
        preencherProduto(produto, dto);
        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto atualizar(Long id, ProdutoRequestDTO dto) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + id));

        // Verifica código duplicado (excluindo o próprio produto)
        Optional<Produto> comMesmoCodigo = produtoRepository.findByCodigo(dto.getCodigo());
        if (comMesmoCodigo.isPresent() && !comMesmoCodigo.get().getId().equals(id)) {
            throw new IllegalArgumentException("Código de produto já existe: " + dto.getCodigo());
        }

        preencherProduto(produto, dto);
        return produtoRepository.save(produto);
    }

    @Transactional
    public void inativar(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + id));
        produto.setAtivo(false);
        produtoRepository.save(produto);
    }

    public DashboardDTO getDashboard() {
        List<Produto> todos = produtoRepository.findByAtivoTrue();
        long criticos = todos.stream().filter(Produto::isPrecisaNotaCompra).count();
        long semEstoque = todos.stream().filter(p -> p.getQuantidadeAtual() == 0).count();
        long baixo = todos.stream().filter(p -> p.isPrecisaReposicao() && !p.isPrecisaNotaCompra()).count();
        long normal = todos.stream().filter(p -> !p.isPrecisaReposicao()).count();

        return DashboardDTO.builder()
                .totalProdutos((long) todos.size())
                .totalItensEstoque(produtoRepository.totalItensEmEstoque())
                .produtosEstoqueBaixo(baixo + criticos + semEstoque)
                .produtosNivelCritico(criticos)
                .produtosSemEstoque(semEstoque)
                .produtosNormal(normal)
                .build();
    }

    private void preencherProduto(Produto produto, ProdutoRequestDTO dto) {
        produto.setCodigo(dto.getCodigo().toUpperCase().trim());
        produto.setNome(dto.getNome().trim());
        produto.setDescricao(dto.getDescricao());
        produto.setPrateleira(dto.getPrateleira().toUpperCase().trim());
        produto.setQuantidadeAtual(dto.getQuantidadeAtual() != null ? dto.getQuantidadeAtual() : 0);
        produto.setQuantidadeMinima(dto.getQuantidadeMinima() != null ? dto.getQuantidadeMinima() : 5);
        produto.setQuantidadeMaxima(dto.getQuantidadeMaxima() != null ? dto.getQuantidadeMaxima() : 100);
        produto.setPrecoUnitario(dto.getPrecoUnitario());
        produto.setUnidadeMedida(dto.getUnidadeMedida() != null ? dto.getUnidadeMedida() : "UN");
        produto.setAtivo(true);

        if (dto.getCategoriaId() != null) {
            Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                    .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada: " + dto.getCategoriaId()));
            produto.setCategoria(categoria);
        } else {
            produto.setCategoria(null);
        }
    }
}
