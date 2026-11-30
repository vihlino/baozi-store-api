package br.com.baozistore.service;

import br.com.baozistore.dto.ClienteRequest;
import br.com.baozistore.dto.ClienteResponse;
import br.com.baozistore.exception.RecursoNaoEncontradoException;
import br.com.baozistore.exception.RegraNegocioException;
import br.com.baozistore.model.Cliente;
import br.com.baozistore.repository.ClienteRepository;
import br.com.baozistore.repository.PedidoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio relacionadas a clientes.
 */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;

    public ClienteService(ClienteRepository clienteRepository, PedidoRepository pedidoRepository) {
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest dados) {
        Cliente cliente = new Cliente(dados.nome().trim(), dados.clienteDesde());
        return ClienteResponse.de(clienteRepository.save(cliente));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream().map(ClienteResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id) {
        return ClienteResponse.de(buscarEntidade(id));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest dados) {
        Cliente cliente = buscarEntidade(id);
        cliente.setNome(dados.nome().trim());
        cliente.setClienteDesde(dados.clienteDesde());
        return ClienteResponse.de(clienteRepository.save(cliente));
    }

    @Transactional
    public void excluir(Long id) {
        Cliente cliente = buscarEntidade(id);
        if (pedidoRepository.existsByClienteId(id)) {
            throw new RegraNegocioException(HttpStatus.CONFLICT,
                    "Não é possível excluir o cliente " + id + " porque ele possui pedidos registrados. "
                            + "Exclua os pedidos do cliente primeiro.");
        }
        clienteRepository.delete(cliente);
    }

    /** Usado também pelo PedidoService para validar o cliente do pedido. */
    @Transactional(readOnly = true)
    public Cliente buscarEntidade(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }
}
