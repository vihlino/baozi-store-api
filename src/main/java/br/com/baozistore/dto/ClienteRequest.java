package br.com.baozistore.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Dados de entrada (JSON) para cadastrar ou atualizar um cliente.
 * Exemplo: {"nome": "Vitória5445481", "clienteDesde": "2026-11-30"}
 */
public record ClienteRequest(

        @NotBlank(message = "O nome do cliente é obrigatório")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        String nome,

        @NotNull(message = "A data clienteDesde é obrigatória (formato yyyy-MM-dd)")
        @PastOrPresent(message = "A data clienteDesde não pode estar no futuro")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate clienteDesde
) {
}
