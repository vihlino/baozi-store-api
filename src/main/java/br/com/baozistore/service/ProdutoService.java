package br.com.baozistore.service;

import br.com.baozistore.dto.ProdutoRequest;
import br.com.baozistore.dto.ProdutoResponse;
import br.com.baozistore.exception.RecursoNaoEncontradoException;
import br.com.baozistore.exception.RegraNegocioException;
import br.com.baozistore.model.Produto;
import br.com.baozistore.repository.PedidoRepository;
import br.com.baozistore.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio relacionadas a produtos.
 */
@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    public ProdutoService(ProdutoRepository produtoRepository, PedidoRepository pedidoRepository) {
        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest dados) {
        Produto produto = new Produto(dados.nome().trim(), dados.preco(), dados.estoque());
        return ProdutoResponse.de(produtoRepository.save(produto));
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar() {
        return produtoRepository.findAll().stream().map(ProdutoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscarPorId(Long id) {
        return ProdutoResponse.de(buscarEntidade(id));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest dados) {
        Produto produto = buscarEntidade(id);
        produto.setNome(dados.nome().trim());
        produto.setPreco(dados.preco());
        produto.setEstoque(dados.estoque());
        return ProdutoResponse.de(produtoRepository.save(produto));
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = buscarEntidade(id);
        if (pedidoRepository.existsByProdutoId(id)) {
            throw new RegraNegocioException(HttpStatus.CONFLICT,
                    "Não é possível excluir o produto " + id + " porque ele está em pedidos registrados. "
                            + "Exclua os pedidos do produto primeiro.");
        }
        produtoRepository.delete(produto);
    }

    /** Usado também pelo PedidoService para validar o produto do pedido. */
    @Transactional(readOnly = true)
    public Produto buscarEntidade(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }
}
