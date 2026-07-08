package com.estoque.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDTO {
    private Long totalProdutos;
    private Long totalItensEstoque;
    private Long produtosEstoqueBaixo;
    private Long produtosNivelCritico;
    private Long produtosSemEstoque;
    private Long produtosNormal;
}
