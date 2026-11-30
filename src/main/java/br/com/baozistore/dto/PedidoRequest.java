package br.com.baozistore.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Dados de entrada (JSON) para registrar ou atualizar um pedido.
 * Exemplo: {"clienteId": 1, "produtoId": 1, "quantidade": 6}
 */
public record PedidoRequest(

        @NotNull(message = "O clienteId é obrigatório")
        Long clienteId,

        @NotNull(message = "O produtoId é obrigatório")
        Long produtoId,

        @NotNull(message = "A quantidade é obrigatória")
        @Min(value = 1, message = "A quantidade deve ser de pelo menos 1 unidade")
        @Max(value = 1000, message = "A quantidade máxima por pedido é 1000 unidades")
        Integer quantidade
) {
}
