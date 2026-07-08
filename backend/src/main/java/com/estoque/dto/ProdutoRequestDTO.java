package com.estoque.dto;

import com.estoque.model.Produto;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// DTO para criação/atualização de produto
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProdutoRequestDTO {

    @NotBlank(message = "Código é obrigatório")
    private String codigo;

    @NotBlank(message = "Nome é obrigatório")
    private String nome;

    private String descricao;

    private Long categoriaId;

    @NotBlank(message = "Prateleira é obrigatória")
    private String prateleira;

    @Min(value = 0, message = "Quantidade atual não pode ser negativa")
    private Integer quantidadeAtual = 0;

    @Min(value = 0, message = "Quantidade mínima não pode ser negativa")
    private Integer quantidadeMinima = 5;

    @Min(value = 1, message = "Quantidade máxima deve ser maior que zero")
    private Integer quantidadeMaxima = 100;

    @DecimalMin(value = "0.0", message = "Preço não pode ser negativo")
    private BigDecimal precoUnitario = BigDecimal.ZERO;

    private String unidadeMedida = "UN";
}
