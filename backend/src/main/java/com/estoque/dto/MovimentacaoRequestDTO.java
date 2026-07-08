package com.estoque.dto;

import com.estoque.model.Movimentacao;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimentacaoRequestDTO {

    @NotNull(message = "Produto é obrigatório")
    private Long produtoId;

    @NotNull(message = "Tipo de movimentação é obrigatório")
    private Movimentacao.TipoMovimentacao tipo;

    @Min(value = 1, message = "Quantidade deve ser maior que zero")
    private Integer quantidade;

    private String observacao;

    private String responsavel;
}
