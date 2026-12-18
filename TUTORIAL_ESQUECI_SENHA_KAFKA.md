# Tutorial: "Esqueci a Senha" com Apache Kafka (`gestao-service` + Login)

Este guia mostra passo a passo como implementar a recuperação de senha usando **Apache Kafka** no `gestao-service`, com explicação linha por linha de cada arquivo.

---

## Como funciona o fluxo
1. O usuário clica em **"Esqueceu a senha?"** em `login.html` e informa o e-mail.
2. O frontend chama `POST /api/auth/esqueci-senha`.
3. O `FuncionarioService` gera um **código de 6 dígitos**, salva na coluna `codigo_recuperacao` do funcionário no PostgreSQL (assim funciona em qualquer uma das 3 réplicas!) e **publica um evento no tópico `recuperacao-senha` do Kafka**.
4. O consumidor `@KafkaListener` (`RecuperacaoSenhaConsumer`) consome o evento do Kafka e registra o código no log (visível ao vivo no **Kafka UI `http://localhost:8085`**).
5. O usuário digita o **código + nova senha** no modal, chamando `POST /api/auth/redefinir-senha`, que valida o código, atualiza a senha e limpa o cache do Redis.

---

## Passo 1: Criar os 2 DTOs

### 1.1 `backend/gestao-service/src/main/java/com/churrasqueiro/gestao/dto/EsqueciSenhaRequestDTO.java`
```java
package com.churrasqueiro.gestao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Dados para solicitar recuperação de senha")
public class EsqueciSenhaRequestDTO {

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    @Schema(description = "E-mail do funcionário cadastrado", example = "admin@hamburgueria.com")
    private String email;
}
```
**Linha por linha:**
- `@Data`: gera getters, setters e `toString()` via Lombok.
- `@NotBlank`: impede valor `null`, `""` ou apenas espaços.
- `@Email`: garante que a string tenha formato válido de e-mail.
- `@Schema`: documenta o campo e o exemplo no Swagger UI.

---

### 1.2 `backend/gestao-service/src/main/java/com/churrasqueiro/gestao/dto/RedefinirSenhaRequestDTO.java`
```java
package com.churrasqueiro.gestao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Dados para confirmar o código e definir uma nova senha")
public class RedefinirSenhaRequestDTO {

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    @Schema(description = "E-mail do funcionário", example = "admin@hamburgueria.com")
    private String email;

    @NotBlank(message = "O código é obrigatório")
    @Schema(description = "Código de 6 dígitos gerado na solicitação", example = "482910")
    private String codigo;

    @NotBlank(message = "A nova senha é obrigatória")
    @Size(min = 6, message = "A nova senha deve ter pelo menos 6 caracteres")
    @Schema(description = "Nova senha de acesso", example = "novaSenha123")
    private String novaSenha;
}
```
**Linha por linha:**
- `email`: identifica o funcionário.
- `codigo`: código de 6 dígitos enviado via evento Kafka.
- `@Size(min = 6, ...)`: impede senhas menores que 6 caracteres antes mesmo de entrar no `Service`.

---

## Passo 2: Adicionar `codigoRecuperacao` na Entidade `Funcionario`

Em `backend/gestao-service/src/main/java/com/churrasqueiro/gestao/model/Funcionario.java`, adicione este campo logo abaixo de `criadoEm`:

```java
    @Column(name = "codigo_recuperacao")
    private String codigoRecuperacao;
```
**Por quê?**
- Como o `gestao-service` roda em **3 réplicas** atrás do Nginx, se o código ficasse só na memória RAM da réplica 1, a réplica 2 não saberia qual é o código na hora de redefinir. Salvando no Postgres (`gestao_db`), todas as réplicas enxergam o mesmo código!
- Como `spring.jpa.hibernate.ddl-auto=update` está ativo, a coluna `codigo_recuperacao` é criada automaticamente no banco.

---

## Passo 3: Produtor Kafka e Regras no `FuncionarioService.java`

Em `backend/gestao-service/src/main/java/com/churrasqueiro/gestao/service/FuncionarioService.java`:

1. **Adicione os imports e injete o `KafkaTemplate` no construtor:**
```java
import com.churrasqueiro.gestao.dto.EsqueciSenhaRequestDTO;
import com.churrasqueiro.gestao.dto.RedefinirSenhaRequestDTO;
import org.springframework.kafka.core.KafkaTemplate;
import java.security.SecureRandom;
import java.util.Map;
```
No topo da classe e no construtor:
```java
    private static final String TOPICO_RECUPERACAO = "recuperacao-senha";

    private final FuncionarioRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public FuncionarioService(FuncionarioRepository repository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }
```
**Por quê?**
- No `application.properties` do `gestao-service`, o `value-serializer` já está configurado como `JsonSerializer`. Por isso usamos `KafkaTemplate<String, Object>` e enviamos um `Map<String, String>`, que o Spring converte automaticamente em JSON no Kafka.

2. **Adicione os 2 métodos ao final de `FuncionarioService.java`:**
```java
    @Transactional
    public void solicitarRecuperacaoSenha(EsqueciSenhaRequestDTO dto) {
        Funcionario funcionario = repository.findByEmail(dto.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado com o e-mail informado."));

        String codigo = String.format("%06d", new SecureRandom().nextInt(1_000_000));
        funcionario.setCodigoRecuperacao(codigo);
        repository.save(funcionario);

        Map<String, String> evento = Map.of(
                "email", funcionario.getEmail(),
                "nome", funcionario.getNome(),
                "codigo", codigo
        );
        kafkaTemplate.send(TOPICO_RECUPERACAO, funcionario.getEmail(), evento);
    }

    @Caching(evict = {
            @CacheEvict(value = "funcionarios", allEntries = true),
            @CacheEvict(value = "funcionario-por-id", allEntries = true)
    })
    @Transactional
    public void redefinirSenha(RedefinirSenhaRequestDTO dto) {
        Funcionario funcionario = repository.findByEmail(dto.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado."));

        if (funcionario.getCodigoRecuperacao() == null
                || !funcionario.getCodigoRecuperacao().equals(dto.getCodigo().trim())) {
            throw new IllegalArgumentException("Código de recuperação inválido.");
        }

        funcionario.setSenha(dto.getNovaSenha());
        funcionario.setCodigoRecuperacao(null);
        repository.save(funcionario);
    }
```
**Linha por linha:**
- `new SecureRandom().nextInt(1_000_000)` + `"%06d"`: gera um número aleatório criptográfico de `000000` a `999999` sempre com 6 dígitos.
- `kafkaTemplate.send(TOPICO_RECUPERACAO, funcionario.getEmail(), evento)`: publica o JSON `{ "email": "...", "nome": "...", "codigo": "..." }` no tópico `recuperacao-senha` usando o e-mail como chave da partição.
- `@Caching(evict = ...)`: limpa os caches do Redis ao trocar a senha para ninguém ficar com dado velho em cache.
- `funcionario.setCodigoRecuperacao(null)`: invalida o código após o uso para não ser reutilizado.

---

## Passo 4: Criar o Consumidor Kafka (`RecuperacaoSenhaConsumer.java`)

Crie `backend/gestao-service/src/main/java/com/churrasqueiro/gestao/service/RecuperacaoSenhaConsumer.java`:

```java
package com.churrasqueiro.gestao.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RecuperacaoSenhaConsumer {

    private static final Logger log = LoggerFactory.getLogger(RecuperacaoSenhaConsumer.class);

    @KafkaListener(topics = "recuperacao-senha", groupId = "gestao-group")
    public void consumirSolicitacao(Map<String, Object> evento) {
        log.info(">>> [KAFKA][recuperacao-senha] Notificação para {} ({}): código de redefinição = {}",
                evento.get("nome"),
                evento.get("email"),
                evento.get("codigo"));
    }
}
```
**Linha por linha:**
- `@KafkaListener(topics = "recuperacao-senha", groupId = "gestao-group")`: registra este método para escutar continuamente o tópico `recuperacao-senha` no grupo `gestao-group`.
- `Map<String, Object> evento`: o `JsonDeserializer` (já configurado no `application.properties` com `spring.json.trusted.packages=*`) converte o JSON recebido de volta em `Map`.
- `log.info(...)`: exibe o código recebido via Kafka no console do container (e a mensagem também fica visível no **Kafka UI `http://localhost:8085`**).

---

## Passo 5: Adicionar as 2 rotas no `AuthController.java`

Em `backend/gestao-service/src/main/java/com/churrasqueiro/gestao/controller/AuthController.java`:

```java
import com.churrasqueiro.gestao.dto.EsqueciSenhaRequestDTO;
import com.churrasqueiro.gestao.dto.RedefinirSenhaRequestDTO;
import java.util.Map;
```
Adicione os 2 métodos dentro da classe `AuthController`:
```java
    @PostMapping("/esqueci-senha")
    @Operation(summary = "Solicitar recuperação de senha", description = "Gera código e publica evento no Kafka.")
    public ResponseEntity<Map<String, String>> esqueciSenha(@Valid @RequestBody EsqueciSenhaRequestDTO dto) {
        funcionarioService.solicitarRecuperacaoSenha(dto);
        return ResponseEntity.ok(Map.of("mensagem", "Solicitação enviada para processamento via Kafka."));
    }

    @PostMapping("/redefinir-senha")
    @Operation(summary = "Redefinir senha", description = "Valida o código recebido e atualiza a senha.")
    public ResponseEntity<Map<String, String>> redefinirSenha(@Valid @RequestBody RedefinirSenhaRequestDTO dto) {
        funcionarioService.redefinirSenha(dto);
        return ResponseEntity.ok(Map.of("mensagem", "Senha redefinida com sucesso."));
    }
```

---

## Passo 6: Frontend (`login.html`, `login.service.js`, `login.js`)

### 6.1 Em `frontend/login/login.service.js`
Adicione os 2 métodos dentro de `loginService`:
```javascript
  async esqueciSenha(email) {
    const response = await fetch(`${API_BASE_URL}/api/auth/esqueci-senha`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email })
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.mensagem || 'Erro ao solicitar recuperação.');
    return data;
  },

  async redefinirSenha(email, codigo, novaSenha) {
    const response = await fetch(`${API_BASE_URL}/api/auth/redefinir-senha`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, codigo, novaSenha })
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.mensagem || 'Código inválido ou erro ao redefinir.');
    return data;
  }
```

### 6.2 Em `frontend/login/login.html`
Logo abaixo do `<button type="submit" id="btnSubmit" ...>ENTRAR</button>`, adicione um link/botão:
```html
      <div style="margin-top: 10px; text-align: right;">
        <button type="button" id="btnEsqueciSenha" style="background: none; border: none; color: #f87171; cursor: pointer; font-size: 0.85rem;">
          Esqueceu a senha?
        </button>
      </div>
```
E antes das tags `<script>`, adicione o modal simples:
```html
<div id="modalRecuperarSenha" style="display: none; position: fixed; inset: 0; background: rgba(0,0,0,0.75); align-items: center; justify-content: center; z-index: 999;">
  <div style="background: #18181b; border: 1px solid #3f3f46; border-radius: 12px; padding: 24px; width: 90%; max-width: 380px; color: #fff;">
    <h3 style="margin: 0 0 12px;">Recuperar Senha</h3>
    <div id="recuperarMsg" style="font-size: 0.85rem; margin-bottom: 10px;"></div>

    <div id="etapaSolicitarCodigo">
      <input type="email" id="recuperarEmail" placeholder="E-mail cadastrado" style="width: 100%; padding: 10px; margin-bottom: 10px; border-radius: 8px; border: 1px solid #3f3f46; background: #09090b; color: #fff;" />
      <button type="button" id="btnEnviarCodigo" class="botao-enviar" style="width: 100%;">ENVIAR CÓDIGO</button>
    </div>

    <div id="etapaRedefinirSenha" style="display: none;">
      <input type="text" id="recuperarCodigo" placeholder="Código de 6 dígitos" style="width: 100%; padding: 10px; margin-bottom: 8px; border-radius: 8px; border: 1px solid #3f3f46; background: #09090b; color: #fff;" />
      <input type="password" id="recuperarNovaSenha" placeholder="Nova senha (mín. 6 caracteres)" style="width: 100%; padding: 10px; margin-bottom: 10px; border-radius: 8px; border: 1px solid #3f3f46; background: #09090b; color: #fff;" />
      <button type="button" id="btnConfirmarNovaSenha" class="botao-enviar" style="width: 100%;">REDEFINIR SENHA</button>
    </div>

    <button type="button" id="btnFecharRecuperar" style="margin-top: 10px; width: 100%; padding: 8px; background: #27272a; color: #fff; border: none; border-radius: 8px; cursor: pointer;">Fechar</button>
  </div>
</div>
```

### 6.3 Em `frontend/login/login.js`
Ao final do arquivo, conecte os eventos do modal:
```javascript
const btnEsqueciSenha = document.getElementById('btnEsqueciSenha');
const modalRecuperarSenha = document.getElementById('modalRecuperarSenha');
const btnFecharRecuperar = document.getElementById('btnFecharRecuperar');
const btnEnviarCodigo = document.getElementById('btnEnviarCodigo');
const btnConfirmarNovaSenha = document.getElementById('btnConfirmarNovaSenha');
const etapaSolicitarCodigo = document.getElementById('etapaSolicitarCodigo');
const etapaRedefinirSenha = document.getElementById('etapaRedefinirSenha');
const recuperarMsg = document.getElementById('recuperarMsg');

if (btnEsqueciSenha && modalRecuperarSenha) {
  btnEsqueciSenha.addEventListener('click', () => {
    etapaSolicitarCodigo.style.display = 'block';
    etapaRedefinirSenha.style.display = 'none';
    recuperarMsg.textContent = '';
    modalRecuperarSenha.style.display = 'flex';
  });
}

if (btnFecharRecuperar) {
  btnFecharRecuperar.addEventListener('click', () => {
    modalRecuperarSenha.style.display = 'none';
  });
}

if (btnEnviarCodigo) {
  btnEnviarCodigo.addEventListener('click', async () => {
    const email = document.getElementById('recuperarEmail').value.trim();
    try {
      const res = await loginService.esqueciSenha(email);
      recuperarMsg.style.color = '#34d399';
      recuperarMsg.textContent = res.mensagem;
      etapaSolicitarCodigo.style.display = 'none';
      etapaRedefinirSenha.style.display = 'block';
    } catch (err) {
      recuperarMsg.style.color = '#f87171';
      recuperarMsg.textContent = err.message;
    }
  });
}

if (btnConfirmarNovaSenha) {
  btnConfirmarNovaSenha.addEventListener('click', async () => {
    const email = document.getElementById('recuperarEmail').value.trim();
    const codigo = document.getElementById('recuperarCodigo').value.trim();
    const novaSenha = document.getElementById('recuperarNovaSenha').value.trim();
    try {
      const res = await loginService.redefinirSenha(email, codigo, novaSenha);
      recuperarMsg.style.color = '#34d399';
      recuperarMsg.textContent = res.mensagem;
      setTimeout(() => { modalRecuperarSenha.style.display = 'none'; }, 1500);
    } catch (err) {
      recuperarMsg.style.color = '#f87171';
      recuperarMsg.textContent = err.message;
    }
  });
}
```

---

## Como testar ao vivo
1. Suba os containers atualizados:
   ```powershell
   podman compose --profile pc1 up -d --build gestao-service frontend
   ```
2. Acesse `http://localhost:8080/login/login.html`, clique em **Esqueci a senha?** e envie `admin@hamburgueria.com`.
3. Veja o código chegando em tempo real no **Kafka UI (`http://localhost:8085`)** → Topics → `recuperacao-senha` (ou em `podman logs gestao-service-1`).
4. Digite o código e a nova senha no modal e faça login com a nova senha!
