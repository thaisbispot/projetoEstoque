package com.estoque.service;

import com.estoque.dto.MovimentacaoRequestDTO;
import com.estoque.model.Movimentacao;
import com.estoque.model.Produto;
import com.estoque.repository.MovimentacaoRepository;
import com.estoque.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MovimentacaoService {

    private final MovimentacaoRepository movimentacaoRepository;
    private final ProdutoRepository produtoRepository;

    public List<Movimentacao> listarTodas() {
        return movimentacaoRepository.findAllByOrderByCriadoEmDesc();
    }

    public List<Movimentacao> listarPorProduto(Long produtoId) {
        return movimentacaoRepository.findByProdutoIdOrderByCriadoEmDesc(produtoId);
    }

    @Transactional
    public Movimentacao registrar(MovimentacaoRequestDTO dto) {
        Produto produto = produtoRepository.findById(dto.getProdutoId())
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + dto.getProdutoId()));

        if (!produto.getAtivo()) {
            throw new IllegalArgumentException("Produto inativo: " + produto.getNome());
        }

        int quantidadeAntes = produto.getQuantidadeAtual();

        if (dto.getTipo() == Movimentacao.TipoMovimentacao.SAIDA) {
            if (produto.getQuantidadeAtual() < dto.getQuantidade()) {
                throw new IllegalArgumentException(
                    "Quantidade insuficiente em estoque. Disponível: " + produto.getQuantidadeAtual() +
                    ", Solicitado: " + dto.getQuantidade()
                );
            }
            produto.setQuantidadeAtual(produto.getQuantidadeAtual() - dto.getQuantidade());
        } else {
            produto.setQuantidadeAtual(produto.getQuantidadeAtual() + dto.getQuantidade());
        }

        produtoRepository.save(produto);

        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setProduto(produto);
        movimentacao.setTipo(dto.getTipo());
        movimentacao.setQuantidade(dto.getQuantidade());
        movimentacao.setQuantidadeAntes(quantidadeAntes);
        movimentacao.setQuantidadeDepois(produto.getQuantidadeAtual());
        movimentacao.setObservacao(dto.getObservacao());
        movimentacao.setResponsavel(dto.getResponsavel());

        return movimentacaoRepository.save(movimentacao);
    }
}
