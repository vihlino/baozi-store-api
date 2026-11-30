package br.com.baozistore.dto;

import br.com.baozistore.model.Cliente;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

/**
 * Dados de saída (JSON) de um cliente.
 */
public record ClienteResponse(
        Long id,
        String nome,
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate clienteDesde
) {
    public static ClienteResponse de(Cliente cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getNome(), cliente.getClienteDesde());
    }
}
