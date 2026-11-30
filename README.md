# Baozi Store API

API REST para o controle básico de **clientes**, **produtos** e **pedidos** da Baozi Store, uma pequena loja fictícia de pão chinês (baozi).

Trabalho da disciplina **Desenvolvimento Web Back-End** (UNINTER).

| | |
|---|---|
| Aluna | Vitória Lino Horácio e Silva |
| RU | 5445481 |
| Curso | Análise e Desenvolvimento de Sistemas |
| Cidade | Anápolis-GO |

## Tecnologias

- Java 17+ (testado com Java 25 / JetBrains Runtime)
- Spring Boot 3.5.6 (Spring Web MVC, Spring Data JPA, Bean Validation)
- Hibernate ORM 6
- Banco relacional H2 em modo arquivo (MySQL opcional pelo perfil `mysql`)
- Maven
- JUnit 5 + MockMvc (testes automatizados)
- Postman (testes manuais dos endpoints)

## Estrutura (padrão MVC do Spring)

```
src/main/java/br/com/baozistore
├── BaoziStoreApplication.java   # classe principal
├── model/        # entidades JPA: Cliente, Produto, Pedido
├── repository/   # interfaces Spring Data JPA
├── service/      # regras de negócio
├── controller/   # endpoints REST (JSON)
├── dto/          # objetos de entrada/saída (records)
└── exception/    # exceções e tratamento global de erros
```

## Como executar

### Opção 1 — Windows, com um clique
Dê dois cliques em `compilar_e_executar.bat`. O script localiza o JDK e o Maven
(do sistema ou embutidos no IntelliJ IDEA), compila, roda os testes e inicia a API.

### Opção 2 — Linha de comando
Pré-requisitos: JDK 17 ou superior e Maven 3.9+.

```bash
mvn clean package          # compila e executa os testes
java -jar target/baozi-store-api.jar
```

### Opção 3 — IntelliJ IDEA
Abra a pasta do projeto (o IntelliJ reconhece o `pom.xml`), aguarde o download das
dependências e execute a classe `BaoziStoreApplication`.

A API fica disponível em **http://localhost:8080**.

Console do banco H2: http://localhost:8080/h2-console
(JDBC URL `jdbc:h2:file:./data/baozi_store`, usuário `sa`, senha em branco).

### Usando MySQL (opcional)
```bash
# crie o banco: CREATE DATABASE baozi_store;
set DB_USER=root
set DB_PASSWORD=sua_senha
java -jar target/baozi-store-api.jar --spring.profiles.active=mysql
```

## Entidades

| Entidade | Campos |
|---|---|
| Cliente | `id` (Long), `nome` (String), `clienteDesde` (LocalDate, `yyyy-MM-dd`) |
| Produto | `id` (Long), `nome` (String), `preco` (BigDecimal), `estoque` (Boolean: `true` = disponível) |
| Pedido | `id` (Long), `clienteId` (Long → Cliente), `produtoId` (Long → Produto), `quantidade` (Integer) |

Um pedido registra **um cliente** comprando **um único produto** em determinada quantidade.

## Endpoints

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/api/clientes` | Cadastrar cliente | 201 |
| GET | `/api/clientes` | Listar clientes | 200 |
| GET | `/api/clientes/{id}` | Consultar cliente por ID | 200 |
| PUT | `/api/clientes/{id}` | Atualizar cliente | 200 |
| DELETE | `/api/clientes/{id}` | Excluir cliente | 204 |
| POST | `/api/produtos` | Cadastrar produto | 201 |
| GET | `/api/produtos` | Listar produtos | 200 |
| GET | `/api/produtos/{id}` | Consultar produto por ID | 200 |
| PUT | `/api/produtos/{id}` | Atualizar produto | 200 |
| DELETE | `/api/produtos/{id}` | Excluir produto | 204 |
| POST | `/api/pedidos` | Registrar pedido | 201 |
| GET | `/api/pedidos` | Listar pedidos | 200 |
| GET | `/api/pedidos/{id}` | Consultar pedido por ID | 200 |
| PUT | `/api/pedidos/{id}` | Atualizar pedido | 200 |
| DELETE | `/api/pedidos/{id}` | Excluir pedido | 204 |

Erros retornam JSON padronizado (`timestamp`, `status`, `erro`, `mensagem`, `caminho`, `campos`):
400 (dados inválidos), 404 (registro inexistente), 405 (método não suportado),
409 (exclusão de cliente/produto que possui pedidos) e 422 (pedido de produto sem estoque).

### Exemplos de corpo JSON

```json
POST /api/clientes
{ "nome": "Vitória5445481", "clienteDesde": "2026-11-30" }

POST /api/produtos
{ "nome": "Baozi de Porco Tradicional", "preco": 7.50, "estoque": true }

POST /api/pedidos
{ "clienteId": 1, "produtoId": 1, "quantidade": 6 }
```

## Testes

- **Automatizados:** `mvn test` executa 4 testes de integração (CRUD de cada entidade e
  tratamento de erros) com banco H2 em memória.
- **Postman:** importe `postman/Baozi_Store_API.postman_collection.json` e execute as pastas
  na ordem (Clientes → Produtos → Pedidos → Tratamento de erros). Os IDs criados são
  guardados em variáveis da coleção.
