package br.com.baozistore.repository;

import br.com.baozistore.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /** Verifica se existe algum pedido vinculado ao cliente informado. */
    boolean existsByClienteId(Long clienteId);

    /** Verifica se existe algum pedido vinculado ao produto informado. */
    boolean existsByProdutoId(Long produtoId);
}
