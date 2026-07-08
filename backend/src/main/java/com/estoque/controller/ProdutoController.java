package com.estoque.controller;

import com.estoque.dto.DashboardDTO;
import com.estoque.dto.ProdutoRequestDTO;
import com.estoque.model.Produto;
import com.estoque.service.ProdutoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/produtos")
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoService produtoService;

    @GetMapping
    public ResponseEntity<List<Produto>> listarTodos(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Long categoriaId) {

        List<Produto> produtos;
        if (nome != null && !nome.isBlank()) {
            produtos = produtoService.buscarPorNome(nome);
        } else if (categoriaId != null) {
            produtos = produtoService.buscarPorCategoria(categoriaId);
        } else {
            produtos = produtoService.listarTodos();
        }
        return ResponseEntity.ok(produtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscarPorId(@PathVariable Long id) {
        return produtoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/estoque-baixo")
    public ResponseEntity<List<Produto>> listarEstoqueBaixo() {
        return ResponseEntity.ok(produtoService.listarComEstoqueBaixo());
    }

    @GetMapping("/nivel-critico")
    public ResponseEntity<List<Produto>> listarNivelCritico() {
        return ResponseEntity.ok(produtoService.listarEmNivelCritico());
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDTO> getDashboard() {
        return ResponseEntity.ok(produtoService.getDashboard());
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@Valid @RequestBody ProdutoRequestDTO dto) {
        try {
            Produto produto = produtoService.cadastrar(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(produto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoRequestDTO dto) {
        try {
            Produto produto = produtoService.atualizar(id, dto);
            return ResponseEntity.ok(produto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> inativar(@PathVariable Long id) {
        try {
            produtoService.inativar(id);
            return ResponseEntity.ok(Map.of("mensagem", "Produto inativado com sucesso"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }
}
