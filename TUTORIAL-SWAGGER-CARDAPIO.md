# Guia Passo a Passo — Implementar Swagger (OpenAPI 3) no `cardapio-service`

Este tutorial explica, etapa por etapa, como configurar e documentar o **`cardapio-service`** com **Springdoc OpenAPI (Swagger UI)** no **Spring Boot 4.1.1**.

> **Dica no VS Code:** pressione `Ctrl + Shift + V` para abrir este arquivo em modo de visualização formatada ao lado do código.

---

## Checklist Rápido

- [ ] **Passo 1:** Adicionar a dependência do Springdoc no `pom.xml`
- [ ] **Passo 2:** Configurar as rotas do Swagger no `application.properties`
- [ ] **Passo 3:** Criar a classe `OpenApiConfig.java`
- [ ] **Passo 4:** Documentar os endpoints no `ProdutoController.java`
- [ ] **Passo 5:** Documentar os DTOs com `@Schema`
- [ ] **Passo 6:** Reconstruir o container no Podman e testar no navegador

---

## Passo 1 — Adicionar a dependência no `pom.xml`

Abra o arquivo:
- `backend/cardapio-service/pom.xml`

Dentro de `<dependencies>`, logo abaixo de `spring-boot-starter-webmvc`, adicione:

```xml
<dependency>
	<groupId>org.springdoc</groupId>
	<artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
	<version>3.2.1</version>
</dependency>
```

### Por quê?
- O **Springdoc OpenAPI** inspeciona automaticamente seus `@RestController`s e DTOs e gera:
  - A especificação OpenAPI 3 em JSON (`/v3/api-docs`)
  - A interface interativa **Swagger UI** (`/swagger-ui.html`)
- Usamos **`webmvc-ui`** porque o serviço usa Spring MVC (`spring-boot-starter-webmvc`).
- Usamos a versão **`3.2.1`** porque o `cardapio-service` usa **Spring Boot `4.1.1`**:
  - **Spring Boot 4.x** (`cardapio-service`, `gestao-service`) → **Springdoc 3.x** (`3.2.1`)
  - **Spring Boot 3.x** (`pedidos-service`) → **Springdoc 2.x** (ex.: `2.8.x`)

> Só com este Passo 1 o Swagger já funcionaria de forma básica. Os próximos passos servem para personalizar cabeçalho, descrições, códigos HTTP e exemplos no *Try it out*.

---

## Passo 2 — Configurar o `application.properties`

Abra o arquivo:
- `backend/cardapio-service/src/main/resources/application.properties`

Adicione ao final do arquivo:

```properties
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operationsSorter=method
springdoc.swagger-ui.tagsSorter=alpha
```

### O que cada propriedade faz
| Propriedade | Função |
| :--- | :--- |
| `springdoc.api-docs.path` | Define a URL onde o JSON OpenAPI 3 fica disponível (`/v3/api-docs`). |
| `springdoc.swagger-ui.path` | Define a URL amigável da interface Swagger UI (`/swagger-ui.html`). |
| `springdoc.swagger-ui.operationsSorter=method` | Ordena os endpoints por método HTTP (`DELETE`, `GET`, `PATCH`, `POST`, `PUT`). |
| `springdoc.swagger-ui.tagsSorter=alpha` | Ordena os grupos (tags) em ordem alfabética. |

---

## Passo 3 — Criar a classe `OpenApiConfig.java`

Crie um novo arquivo em:
- `backend/cardapio-service/src/main/java/com/churrasqueiro/cardapio/config/OpenApiConfig.java`

Conteúdo:

```java
package com.churrasqueiro.cardapio.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8082}")
    private String serverPort;

    @Bean
    public OpenAPI cardapioOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("O Churrasqueiro — Cardápio Service API")
                        .description("API REST do microsserviço de gestão de cardápio digital, produtos, categorias e disponibilidade.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipe O Churrasqueiro")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Servidor Local")
                ));
    }
}
```

### Entendendo o código
- `@Configuration`: indica ao Spring que essa classe declara beans de configuração.
- `@Value("${server.port:8082}")`: lê a porta configurada no `application.properties` ou na variável `SERVER_PORT` do container (se não existir, assume `8082`).
- `@Bean public OpenAPI cardapioOpenAPI()`: o Springdoc encontra esse bean automaticamente e usa:
  - `Info` para preencher título, descrição, versão e contato no topo do Swagger UI.
  - `Server` para configurar a URL base usada pelo botão **Try it out**.

---

## Passo 4 — Documentar o `ProdutoController.java`

Abra o arquivo:
- `backend/cardapio-service/src/main/java/com/churrasqueiro/cardapio/controller/ProdutoController.java`

### 4.1. Imports necessários
```java
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
```

### 4.2. Resumo das anotações
| Anotação | Onde colocar | Para que serve |
| :--- | :--- | :--- |
| `@Tag` | Em cima da classe | Dá nome e descrição ao grupo de rotas no Swagger (no lugar de `produto-controller`). |
| `@Operation` | Em cima de cada método | Define o título curto (`summary`) e a explicação detalhada (`description`) da rota. |
| `@ApiResponse` / `@ApiResponses` | Em cima de cada método | Documenta os códigos HTTP possíveis (`200`, `201`, `204`, `400`, `500`, etc.). |
| `@Parameter` | Antes de `@PathVariable` / `@RequestParam` | Explica cada parâmetro da rota ou query string e pode dar um `example`. |

### 4.3. Como aplicar em cada endpoint

#### Na classe
```java
@RestController
@RequestMapping("/api/produtos")
@Tag(name = "Produtos", description = "Cadastro, consulta, estatísticas e gerenciamento de disponibilidade dos produtos do cardápio")
public class ProdutoController {
```

#### `GET /api/produtos` (`listarTodos`)
```java
@GetMapping
@Operation(
        summary = "Listar produtos",
        description = "Retorna todos os produtos do cardápio com filtros opcionais por categoria, disponibilidade e termo de busca."
)
@ApiResponse(responseCode = "200", description = "Lista de produtos retornada com sucesso")
public ResponseEntity<List<ProdutoResponseDTO>> listarTodos(
        @Parameter(description = "Filtrar por categoria do produto") @RequestParam(required = false) CategoriaProduto categoria,
        @Parameter(description = "Filtrar por disponibilidade (true = disponível, false = esgotado)") @RequestParam(required = false) Boolean disponivel,
        @Parameter(description = "Texto para buscar no nome ou descrição do produto", example = "costela") @RequestParam(required = false) String busca) {
    return ResponseEntity.ok(service.listarTodos(categoria, disponivel, busca));
}
```

#### `GET /api/produtos/estatisticas` (`obterEstatisticas`)
```java
@GetMapping("/estatisticas")
@Operation(
        summary = "Obter estatísticas do cardápio",
        description = "Retorna totais de produtos cadastrados, burgers/smashes, itens disponíveis e esgotados."
)
@ApiResponse(responseCode = "200", description = "Estatísticas retornadas com sucesso")
public ResponseEntity<CardapioEstatisticasDTO> obterEstatisticas() {
    return ResponseEntity.ok(service.obterEstatisticas());
}
```

#### `GET /api/produtos/{id}` (`buscarPorId`)
```java
@GetMapping("/{id}")
@Operation(
        summary = "Buscar produto por ID",
        description = "Retorna os detalhes de um produto específico pelo seu identificador."
)
@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Produto encontrado"),
        @ApiResponse(responseCode = "500", description = "Produto não encontrado")
})
public ResponseEntity<ProdutoResponseDTO> buscarPorId(
        @Parameter(description = "ID do produto", example = "1") @PathVariable Long id) {
    return ResponseEntity.ok(service.buscarPorId(id));
}
```
> **Observação:** hoje o `ProdutoService` lança `RuntimeException` quando o ID não existe (o que faz o Spring responder `500`). Se futuramente você criar um `@RestControllerAdvice` devolvendo `404`, basta atualizar `"500"` para `"404"`.

#### `POST /api/produtos` (`salvar`)
```java
@PostMapping
@Operation(
        summary = "Cadastrar produto",
        description = "Cria um novo produto no cardápio."
)
@ApiResponses({
        @ApiResponse(responseCode = "201", description = "Produto cadastrado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos na requisição")
})
public ResponseEntity<ProdutoResponseDTO> salvar(@Valid @RequestBody ProdutoRequestDTO dto) {
    ProdutoResponseDTO criado = service.salvar(dto);
    return ResponseEntity.status(HttpStatus.CREATED).body(criado);
}
```

#### `PUT /api/produtos/{id}` (`atualizar`)
```java
@PutMapping("/{id}")
@Operation(
        summary = "Atualizar produto",
        description = "Atualiza os dados de um produto existente no cardápio."
)
@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Produto atualizado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos na requisição"),
        @ApiResponse(responseCode = "500", description = "Produto não encontrado")
})
public ResponseEntity<ProdutoResponseDTO> atualizar(
        @Parameter(description = "ID do produto", example = "1") @PathVariable Long id,
        @Valid @RequestBody ProdutoRequestDTO dto) {
    return ResponseEntity.ok(service.atualizar(id, dto));
}
```

#### `PATCH /api/produtos/{id}/status` (`atualizarStatus`)
```java
@PatchMapping("/{id}/status")
@Operation(
        summary = "Alterar disponibilidade do produto",
        description = "Define explicitamente a disponibilidade informada no corpo ou alterna o status atual quando o corpo é omitido."
)
@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Status de disponibilidade atualizado com sucesso"),
        @ApiResponse(responseCode = "500", description = "Produto não encontrado")
})
public ResponseEntity<ProdutoResponseDTO> atualizarStatus(
        @Parameter(description = "ID do produto", example = "1") @PathVariable Long id,
        @RequestBody(required = false) ProdutoStatusDTO dto) {
    if (dto != null && dto.getDisponivel() != null) {
        return ResponseEntity.ok(service.atualizarStatus(id, dto.getDisponivel()));
    }
    return ResponseEntity.ok(service.alternarStatus(id));
}
```

#### `DELETE /api/produtos/{id}` (`deletar`)
```java
@DeleteMapping("/{id}")
@Operation(
        summary = "Remover produto",
        description = "Remove definitivamente um produto do cardápio."
)
@ApiResponses({
        @ApiResponse(responseCode = "204", description = "Produto removido com sucesso"),
        @ApiResponse(responseCode = "500", description = "Produto não encontrado")
})
public ResponseEntity<Void> deletar(
        @Parameter(description = "ID do produto", example = "1") @PathVariable Long id) {
    service.deletar(id);
    return ResponseEntity.noContent().build();
}
```

---

## Passo 5 — Documentar os DTOs com `@Schema`

A anotação `@Schema` faz duas coisas importantes no Swagger UI:
1. Documenta cada campo na seção **Schemas** (no final da página).
2. Preenche o JSON do **Try it out** com exemplos realistas (em vez de `"string"` e `0`).

> Além disso, o Springdoc lê automaticamente as anotações de validação (`@NotBlank`, `@NotNull`, `@DecimalMin`) para marcar os campos obrigatórios (`*`) e limites mínimos.

Import usado nos 4 DTOs:
```java
import io.swagger.v3.oas.annotations.media.Schema;
```

### 5.1. `ProdutoRequestDTO.java`
Caminho: `backend/cardapio-service/src/main/java/com/churrasqueiro/cardapio/dto/ProdutoRequestDTO.java`

- Na classe:
  ```java
  @Schema(description = "Dados de entrada para criação ou atualização de um produto do cardápio")
  ```
- Nos campos:
  ```java
  @NotBlank(message = "O nome do produto é obrigatório")
  @Schema(description = "Nome do produto", example = "Costela Defumada Burger")
  private String nome;

  @NotNull(message = "A categoria do produto é obrigatória")
  @Schema(description = "Categoria do produto no cardápio", example = "burgers")
  private CategoriaProduto categoria;

  @NotNull(message = "O preço é obrigatório")
  @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
  @Schema(description = "Preço unitário em reais", example = "44.90")
  private BigDecimal preco;

  @NotBlank(message = "A descrição do produto é obrigatória")
  @Schema(description = "Descrição detalhada do produto", example = "Pão brioche selado na manteiga de garrafa, blend bovino de 200g e costela desfiada.")
  private String descricao;

  @Schema(description = "URL da imagem do produto", example = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800")
  private String imagem;

  @Schema(description = "Indica se o produto está disponível para venda", example = "true")
  private Boolean disponivel;

  @Schema(description = "Indica se o produto aparece como destaque no cardápio", example = "true")
  private Boolean destaque;

  @Schema(description = "Tempo estimado de preparo em minutos", example = "15")
  private Integer tempoPreparoMinutos;
  ```

### 5.2. `ProdutoResponseDTO.java`
Caminho: `backend/cardapio-service/src/main/java/com/churrasqueiro/cardapio/dto/ProdutoResponseDTO.java`

- Na classe:
  ```java
  @Schema(description = "Representação completa de um produto do cardápio")
  ```
- Nos campos: adicione `@Schema(description = "...", example = "...")` em `id`, `nome`, `categoria`, `preco`, `descricao`, `imagem`, `disponivel`, `destaque`, `tempoPreparoMinutos`, e `@Schema(description = "...")` em `criadoEm` e `atualizadoEm`.

### 5.3. `ProdutoStatusDTO.java`
Caminho: `backend/cardapio-service/src/main/java/com/churrasqueiro/cardapio/dto/ProdutoStatusDTO.java`

- Na classe:
  ```java
  @Schema(description = "Payload para atualização do status de disponibilidade de um produto")
  ```
- No campo `disponivel`:
  ```java
  @NotNull(message = "O status de disponibilidade é obrigatório")
  @Schema(description = "Novo status de disponibilidade (true = disponível, false = esgotado)", example = "false")
  private Boolean disponivel;
  ```

### 5.4. `CardapioEstatisticasDTO.java`
Caminho: `backend/cardapio-service/src/main/java/com/churrasqueiro/cardapio/dto/CardapioEstatisticasDTO.java`

- Na classe:
  ```java
  @Schema(description = "Resumo estatístico dos produtos cadastrados no cardápio")
  ```
- Nos campos:
  ```java
  @Schema(description = "Total de produtos cadastrados", example = "10")
  private long total;

  @Schema(description = "Total de produtos nas categorias burgers e smashes", example = "4")
  private long burgers;

  @Schema(description = "Quantidade de produtos disponíveis para venda", example = "9")
  private long disponiveis;

  @Schema(description = "Quantidade de produtos temporariamente esgotados", example = "1")
  private long esgotados;
  ```

---

## Passo 6 — Reconstruir e testar no Podman

Depois de salvar todos os arquivos, abra o terminal na raiz do projeto e reconstrua **apenas** o `cardapio-service`:

```bash
podman rm -f cardapio-service-churrasqueiro
podman-compose up -d --build cardapio-service
```

> Como a camada de dependências do Maven com o Springdoc `3.2.1` já está no cache do Podman, o build agora vai ser bem rápido!

Acompanhe o log até aparecer `Started CardapioServiceApplication`:

```bash
podman logs -f cardapio-service-churrasqueiro
```

*(Pressione `Ctrl + C` para sair dos logs.)*

### Testar no navegador
- **Swagger UI:** http://localhost:8082/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8082/v3/api-docs

### O que testar no Swagger UI
1. Expandir **`GET /api/produtos`** → clicar em **Try it out** → **Execute** → ver os produtos já cadastrados pelo `DataInitializer`.
2. Expandir **`GET /api/produtos/estatisticas`** → **Try it out** → **Execute** → ver os totais.
3. Expandir **`POST /api/produtos`** → **Try it out** → conferir que o JSON já vem preenchido com o exemplo do `@Schema` → **Execute** → deve retornar **`201 Created`**.
4. Testar **`PATCH /api/produtos/{id}/status`** e **`DELETE /api/produtos/{id}`** com o ID criado.

---

> **Lembrete antes de fazer commit:** se não quiser subir este guia para o GitHub junto com o código, lembre de apagar o arquivo `TUTORIAL-SWAGGER-CARDAPIO.md` (ou deixá-lo fora do `git add`).
