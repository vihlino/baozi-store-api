package br.com.baozistore.dto;

import br.com.baozistore.model.Produto;

import java.math.BigDecimal;

/**
 * Dados de saída (JSON) de um produto.
 */
public record ProdutoResponse(
        Long id,
        String nome,
        BigDecimal preco,
        Boolean estoque
) {
    public static ProdutoResponse de(Produto produto) {
        return new ProdutoResponse(produto.getId(), produto.getNome(), produto.getPreco(), produto.getEstoque());
    }
}
