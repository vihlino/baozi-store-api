package br.com.baozistore.dto;

import br.com.baozistore.model.Pedido;

import java.math.BigDecimal;

/**
 * Dados de saída (JSON) de um pedido. Além dos campos do DER (id, clienteId,
 * produtoId, quantidade), devolve o nome do cliente, o nome do produto, o preço
 * unitário e o valor total, para facilitar a leitura da resposta.
 */
public record PedidoResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        Long produtoId,
        String produtoNome,
        BigDecimal precoUnitario,
        Integer quantidade,
        BigDecimal valorTotal
) {
    public static PedidoResponse de(Pedido pedido) {
        BigDecimal preco = pedido.getProduto().getPreco();
        BigDecimal total = preco.multiply(BigDecimal.valueOf(pedido.getQuantidade()));
        return new PedidoResponse(
                pedido.getId(),
                pedido.getCliente().getId(),
                pedido.getCliente().getNome(),
                pedido.getProduto().getId(),
                pedido.getProduto().getNome(),
                preco,
                pedido.getQuantidade(),
                total);
    }
}
