package br.com.baozistore.exception;

/**
 * Lançada quando um registro procurado pelo ID não existe (HTTP 404).
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " com id " + id + " não encontrado");
    }
}
