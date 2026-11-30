package br.com.baozistore;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração: sobem a aplicação completa com H2 em memória e
 * exercitam os endpoints REST de ponta a ponta (controller -> service ->
 * repository -> banco).
 */
@SpringBootTest
@AutoConfigureMockMvc
class BaoziStoreApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    private long criar(String url, String json) throws Exception {
        MvcResult r = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();
        JsonNode body = mapper.readTree(r.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    @Test
    @DisplayName("CRUD completo de Cliente")
    void crudCliente() throws Exception {
        long id = criar("/api/clientes", "{\"nome\":\"Teste123\",\"clienteDesde\":\"2026-01-10\"}");

        mvc.perform(get("/api/clientes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Teste123"))
                .andExpect(jsonPath("$.clienteDesde").value("2026-01-10"));

        mvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mvc.perform(put("/api/clientes/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Teste123 Atualizado\",\"clienteDesde\":\"2026-01-11\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Teste123 Atualizado"));

        mvc.perform(delete("/api/clientes/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/clientes/" + id)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("CRUD completo de Produto")
    void crudProduto() throws Exception {
        long id = criar("/api/produtos", "{\"nome\":\"Baozi Teste\",\"preco\":7.50,\"estoque\":true}");

        mvc.perform(get("/api/produtos/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preco").value(7.50))
                .andExpect(jsonPath("$.estoque").value(true));

        mvc.perform(put("/api/produtos/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Baozi Teste\",\"preco\":8.00,\"estoque\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estoque").value(false));

        mvc.perform(get("/api/produtos")).andExpect(status().isOk());
        mvc.perform(delete("/api/produtos/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/produtos/" + id)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("CRUD de Pedido e relacionamento com Cliente e Produto")
    void crudPedido() throws Exception {
        long cliente = criar("/api/clientes", "{\"nome\":\"Cliente Pedido\",\"clienteDesde\":\"2026-02-01\"}");
        long produto = criar("/api/produtos", "{\"nome\":\"Baozi Pedido\",\"preco\":5.00,\"estoque\":true}");

        long pedido = criar("/api/pedidos",
                "{\"clienteId\":" + cliente + ",\"produtoId\":" + produto + ",\"quantidade\":4}");

        mvc.perform(get("/api/pedidos/" + pedido))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(cliente))
                .andExpect(jsonPath("$.produtoId").value(produto))
                .andExpect(jsonPath("$.quantidade").value(4))
                .andExpect(jsonPath("$.valorTotal").value(20.00));

        // Cliente com pedido não pode ser excluído (integridade referencial)
        mvc.perform(delete("/api/clientes/" + cliente)).andExpect(status().isConflict());
        mvc.perform(delete("/api/produtos/" + produto)).andExpect(status().isConflict());

        mvc.perform(put("/api/pedidos/" + pedido).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":" + cliente + ",\"produtoId\":" + produto + ",\"quantidade\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(10));

        mvc.perform(get("/api/pedidos")).andExpect(status().isOk());
        mvc.perform(delete("/api/pedidos/" + pedido)).andExpect(status().isNoContent());
        mvc.perform(get("/api/pedidos/" + pedido)).andExpect(status().isNotFound());

        // Depois de excluir o pedido, o cliente pode ser excluído
        mvc.perform(delete("/api/clientes/" + cliente)).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Validações e tratamento de erros")
    void erros() throws Exception {
        mvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.clienteDesde").exists());

        mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"X\",\"preco\":-1,\"estoque\":true}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":999999,\"produtoId\":1,\"quantidade\":1}"))
                .andExpect(status().isNotFound());

        long cliente = criar("/api/clientes", "{\"nome\":\"Sem Estoque\",\"clienteDesde\":\"2026-03-01\"}");
        long produto = criar("/api/produtos", "{\"nome\":\"Esgotado\",\"preco\":3.00,\"estoque\":false}");
        mvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":" + cliente + ",\"produtoId\":" + produto + ",\"quantidade\":1}"))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(get("/api/clientes/abc")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content("{json invalido"))
                .andExpect(status().isBadRequest());
    }
}
