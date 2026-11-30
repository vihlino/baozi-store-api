package br.com.baozistore.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Dados de entrada (JSON) para cadastrar ou atualizar um produto.
 * Exemplo: {"nome": "Baozi de Porco Tradicional", "preco": 7.50, "estoque": true}
 */
public record ProdutoRequest(

        @NotBlank(message = "O nome do produto é obrigatório")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        String nome,

        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "O preço deve ter no máximo 2 casas decimais")
        BigDecimal preco,

        @NotNull(message = "O campo estoque é obrigatório (true = disponível, false = indisponível)")
        Boolean estoque
) {
}
