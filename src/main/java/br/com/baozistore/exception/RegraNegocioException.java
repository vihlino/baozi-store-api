package br.com.baozistore.exception;

import org.springframework.http.HttpStatus;

/**
 * Lançada quando uma operação viola uma regra de negócio da Baozi Store
 * (ex.: pedido de produto sem estoque, exclusão de cliente com pedidos).
 */
public class RegraNegocioException extends RuntimeException {

    private final HttpStatus status;

    public RegraNegocioException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
