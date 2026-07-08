package com.estoque.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Código é obrigatório")
    @Column(unique = true, nullable = false, length = 50)
    private String codigo;

    @NotBlank(message = "Nome é obrigatório")
    @Column(nullable = false, length = 200)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @NotBlank(message = "Prateleira é obrigatória")
    @Column(nullable = false, length = 50)
    private String prateleira;

    @Min(value = 0, message = "Quantidade atual não pode ser negativa")
    @Column(name = "quantidade_atual", nullable = false)
    private Integer quantidadeAtual = 0;

    @Min(value = 0, message = "Quantidade mínima não pode ser negativa")
    @Column(name = "quantidade_minima", nullable = false)
    private Integer quantidadeMinima = 5;

    @Min(value = 1, message = "Quantidade máxima deve ser maior que zero")
    @Column(name = "quantidade_maxima", nullable = false)
    private Integer quantidadeMaxima = 100;

    @DecimalMin(value = "0.0", message = "Preço não pode ser negativo")
    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario = BigDecimal.ZERO;

    @Column(name = "unidade_medida", length = 20)
    private String unidadeMedida = "UN";

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        atualizadoEm = LocalDateTime.now();
    }

    // Método de negócio: verifica se precisa de reposição
    @Transient
    public boolean isPrecisaReposicao() {
        return quantidadeAtual <= quantidadeMinima;
    }

    // Método de negócio: verifica se precisa emitir nota de compra (crítico)
    @Transient
    public boolean isPrecisaNotaCompra() {
        return quantidadeAtual == 0 || quantidadeAtual < (quantidadeMinima / 2.0);
    }

    // Status do estoque
    @Transient
    public String getStatusEstoque() {
        if (quantidadeAtual == 0) return "SEM_ESTOQUE";
        if (isPrecisaNotaCompra()) return "CRITICO";
        if (isPrecisaReposicao()) return "BAIXO";
        if (quantidadeAtual >= quantidadeMaxima) return "MAXIMO";
        return "NORMAL";
    }
}
