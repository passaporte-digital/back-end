# SECURITY_AUDIT.md - Auditoria de Segurança (Somente Leitura)

Data: 2026-10-28  
Escopo: Backend Spring Boot (Java 21) com autenticação JWT + Spring Security. Frontend Next.js em localhost:3000 / API em localhost:8080.  
Metodologia: Leitura direta do código-fonte (arquivo:linha). Achados separados entre **Confirmado** e **A verificar**. Sem alterações realizadas.

## 1) Resumo executivo

O fluxo de autenticação (login/registro com JWT HS256) está majoritariamente bem estruturado: uso de BCrypt, mensagens genéricas no login, validação da chave JWT no `JwtProperties`, tratamento centralizado de exceções via `ProblemDetail` e proteção por roles com `@PreAuthorize`. 

Principais riscos identificados: **escalonamento de privilégios via `perfilId` no cadastro público (`/auth/registro`)** (crítico), **validação insuficiente no upload de imagens (`/maquinas/upload`)** (alto/médio conforme contexto), **falta de validação de `aud` e mecanismos de revogação/logout para tokens stateless** (médio), **CORS/headers de segurança não explicitamente configurados em nível global** (médio) e **exposição pública de `/uploads/**`** (médio a avaliar).

**Nota geral de risco: ALTO** (devido ao cadastro público permitir escolha de perfil).

## 2) Tabela de achados

| ID | Severidade | Categoria (OWASP) | Arquivo:linha | Status | Título |
|---|---|---|---|---|---|
| SA-001 | Crítica | A01:2021 – Broken Access Control | `src/main/java/br/com/passaportedigital/identidade/interno/auth/RegistroRequest.java:6-11` / `AuthService.java:53-73` | Confirmado | Cadastro público permite escolher `perfilId` (escalonamento de privilégio) |
| SA-002 | Alta | A01:2021 – Broken Access Control | `src/main/java/br/com/passaportedigital/maquina/interno/Service/MaquinaService.java:111-128` / `MaquinaController.java:90-104` | Confirmado | Upload de imagem sem validação de tipo/MIME/magic-bytes, nome tratado parcialmente, URL hardcoded e diretório relativo |
| SA-003 | Alta | A05:2021 – Security Misconfiguration | `src/main/java/br/com/passaportedigital/shared/config/WebConfig.java:10-15` / `SecurityConfig.java:42-49` | Confirmado | `/uploads/**` público e servido de `file:uploads/` sem restrições de execução/tipo |
| SA-004 | Média | A07:2021 – Identification and Authentication Failures | `src/main/java/br/com/passaportedigital/identidade/interno/security/JwtProperties.java:8-21` / `JwtTokenService.java:23-39` / `SecurityConfig.java:65-89` | Confirmado | JWT HS256 sem `aud`, sem revogação/logout, sem refresh token; apenas `iss`, `exp`, assinatura validados |
| SA-005 | Média | A05:2021 – Security Misconfiguration | `src/main/java/br/com/passaportedigital/identidade/interno/security/SecurityConfig.java:14-49` | Confirmado | CSRF desabilitado (stateless JWT) sem configuração explícita de headers de segurança (HSTS, CSP, X-Content-Type-Options, X-Frame-Options) |
| SA-006 | Média | A05:2021 – Security Misconfiguration | `src/main/java/br/com/passaportedigital/identidade/interno/auth/AuthController.java:13` | Confirmado | CORS apenas com `@CrossOrigin(origins = "http://localhost:3000")` no `AuthController`; outros controllers sem configuração global - inconsistência |
| SA-007 | Média | A09:2021 – Security Logging and Monitoring Failures / A05 | `src/main/java/br/com/passaportedigital/shared/web/GlobalHandlerException.java:19-55` | Confirmado | Sem handler customizado para exceções de segurança Spring (`AccessDeniedException`, `AuthenticationException`) - comportamento padrão pode vazar detalhes |
| SA-008 | Média | A04:2021 – Insecure Design | `src/main/java/br/com/passaportedigital/identidade/interno/auth/AuthService.java:53-73` | Confirmado | Política de senha não visível; não há proteção contra brute-force/rate-limit no código analisado |
| SA-009 | Baixa/Média | A01:2021 – Broken Access Control | `src/main/java/br/com/passaportedigital/identidade/interno/usuario/UserController.java:25-31` | Confirmado | `/users/me` confia no `sub` do JWT; sem verificação extra além de existência (aceitável se token validado) |
| SA-010 | Info/Média | A05:2021 – Security Misconfiguration | `src/main/java/br/com/passaportedigital/src/main/resources/application.properties:4-23` | Confirmado | Segredos via env (bom), mas `spring.sql.init.mode=always` + `data.sql` com seed; `ddl-auto=none`. `app.jwt.secret` obrigatório via env (bom com validação) |
| SA-011 | Info | A06:2021 – Vulnerable and Outdated Components | `pom.xml:9,53,39-60` | A verificar | Spring Boot 4.1.1 e `springdoc-openapi-starter-webmvc-ui:3.1.0` - verificar CVEs compatibilidade/atualizações |

## 3) Detalhamento dos achados

### SA-001 – Cadastro público permite escolher `perfilId` (Crítica) - Confirmado
**Arquivo:linha**
- `src/main/java/br/com/passaportedigital/identidade/interno/auth/RegistroRequest.java:6-11`
- `src/main/java/br/com/passaportedigital/identidade/interno/auth/AuthService.java:53-73`
- `src/main/java/br/com/passaportedigital/identidade/interno/auth/AuthController.java:25-29`

**Descrição:** `RegistroRequest` aceita `Long perfilId` (linha 10). `AuthService.registro` (linhas 60-63) faz: se `request.perfilId()` não for nulo usa-o, senão usa `PERFIL_ALUNO_PADRAO`. Qualquer usuário não autenticado pode enviar `{"perfilId": 1, ...}` e cadastrar-se como `PROFESSOR`.

**Impacto real:** Escalonamento vertical de privilégios. Atacante pode obter perfil administrativo sem autorização.

**Como explorar (conceitual):** Enviar `POST /auth/registro` com `perfilId` igual ao ID do perfil `PROFESSOR` (conforme `data.sql` id 1 = PROFESSOR). Sem necessidade de autenticação.

**Correção recomendada (Spring):**
```java
// Opção 1: Remover perfilId do request público
public record RegistroRequest(
  @NotBlank @Email String email,
  @NotBlank String password,
  @NotBlank String nome
) {}

// Opção 2: Ignorar/validar apenas perfis permitidos e nunca aceitar perfilId de cliente
@Transactional
public UserDto registro(RegistroRequest request) {
  String email = request.email().trim().toLowerCase(Locale.ROOT);
  if (users.existsByEmail(email)) throw new ConflictException("E-mail ja esta em uso");
  Perfil perfil = perfis.findById(PERFIL_ALUNO_PADRAO).orElseThrow();
  // ...
}
```
Também considerar endpoint admin separado para criação com perfil arbitrário (protegido por `@PreAuthorize("hasRole('PROFESSOR')")`).

### SA-002 – Upload sem validação adequada (Alta) - Confirmado
**Arquivo:linha**
- `src/main/java/br/com/passaportedigital/maquina/interno/controller/MaquinaController.java:90-104`
- `src/main/java/br/com/passaportedigital/maquina/interno/Service/MaquinaService.java:111-128`

**Descrição:** 
- Só verifica `arquivo.isEmpty()` (112-114)
- Usa `StringUtils.cleanPath` no nome original mas concatena `UUID + "_" + nomeOriginal` sem whitelist de extensão/MIME
- Salva em `Paths.get("uploads")` relativo ao diretório de trabalho (119-126)
- Gera URL hardcoded `http://localhost:8080/uploads/` (127)
- Sem verificação de `contentType`, sem leitura de magic bytes
- Limites globais existem em `application.properties:22-23` mas não há validação por tipo/conteúdo

**Impacto real:** Upload de arquivos não esperados (HTML/JS/PHP-like), possível path traversal se nome malicioso, exposição de estrutura, dificuldade em ambientes não-local.

**Como explorar (conceitual):** Enviar arquivo com extensão enganosa ou conteúdo malicioso; dependendo do servidor/static handler pode haver interpretação incorreta.

**Correção recomendada:**
```java
private static final Set<String> ALLOWED_EXT = Set.of("jpg","jpeg","png","webp");
private static final Set<String> ALLOWED_MIME = Set.of("image/jpeg","image/png","image/webp");

public String uploadImagem(MultipartFile arquivo) throws IOException {
  if (arquivo.isEmpty()) throw new IllegalArgumentException("Arquivo não pode ser vazio");
  String contentType = arquivo.getContentType();
  if (contentType == null || !ALLOWED_MIME.contains(contentType)) throw new IllegalArgumentException("Tipo não permitido");
  String original = StringUtils.cleanPath(Objects.requireNonNull(arquivo.getOriginalFilename()));
  String ext = StringUtils.getFilenameExtension(original);
  if (ext == null || !ALLOWED_EXT.contains(ext.toLowerCase())) throw new IllegalArgumentException("Extensão não permitida");
  // validar magic bytes (Files.probeContentType ou ler primeiros bytes)
  // gerar nome seguro sem usar nome original ou sanitizar fortemente
  String nomeArquivo = UUID.randomUUID() + "." + ext.toLowerCase();
  // usar caminho absoluto/configurável via properties
  // ...
  return baseUrl + "/uploads/" + nomeArquivo;
}
```
Também considerar armazenamento fora de webroot, não servir uploads com execução, e remover URL hardcoded.

### SA-003 – Recursos estáticos públicos (Alta) - Confirmado
**Arquivo:linha**
- `src/main/java/br/com/passaportedigital/shared/config/WebConfig.java:10-15`
- `src/main/java/br/com/passaportedigital/identidade/interno/security/SecurityConfig.java:42`

**Descrição:** `WebConfig` mapeia `/uploads/**` para `file:uploads/`. `SecurityConfig` permite `.requestMatchers("/uploads/**").permitAll()`. Qualquer um pode acessar arquivos enviados.

**Impacto real:** Vazamento de imagens enviadas; se arquivo malicioso for enviado (com falhas acima) fica publicamente acessível.

**Como explorar (conceitual):** Acessar `http://localhost:8080/uploads/<nome_arquivo>` sem autenticação.

**Correção recomendada:** Se fotos forem sensíveis, exigir autenticação; caso sejam públicas por design, manter mas com validação estrita de tipo/armazenamento + cabeçalhos apropriados. Também considerar servir via controlador com checagem de autorização.

### SA-004 – JWT sem aud/revogação (Média) - Confirmado
**Arquivo:linha**
- `src/main/java/br/com/passaportedigital/identidade/interno/security/JwtProperties.java:8-21`
- `src/main/java/br/com/passaportedigital/identidade/interno/auth/JwtTokenService.java:23-39`
- `src/main/java/br/com/passaportedigital/identidade/interno/security/SecurityConfig.java:65-89`

**Descrição:**
- HS256 com chave simétrica (Nimbus). Chave validada >=32 bytes (bom). Origem via `app.jwt.secret` env.
- Claims: `iss`, `iat`, `exp`, `sub`, `email`, `roles` (sem `aud`).
- Decoder valida issuer (75-77) mas não há validação de audiência.
- Sem refresh token, sem blacklist/revogação, sem mecanismo de logout (stateless).
- Tempo de expiração `30m` (configurável).

**Impacto real:** Em caso de vazamento do token, não pode ser revogado até expirar. Falta de `aud` reduz proteção em cenários multi-audiência.

**Correção recomendada:** Adicionar `aud` se houver múltiplos consumidores, implementar lista de revogação (ex. Redis) com `jti` se precisar logout imediato, considerar refresh tokens com rotação, avaliar migração para RS256 em ambientes distribuídos.

### SA-005 – CSRF desabilitado / Headers de segurança (Média) - Confirmado
**Arquivo:linha:** `src/main/java/br/com/passaportedigital/identidade/interno/security/SecurityConfig.java:38-49`

**Descrição:** `csrf(AbstractHttpConfigurer::disable)` justificado por API stateless REST com JWT em header Authorization. Não há configuração de `headers()` (HSTS, Content-Security-Policy, X-Content-Type-Options, X-Frame-Options, Referrer-Policy).

**Impacto real:** Ausência de headers defensivos; CSRF não é risco direto com Bearer tokens mas bom ter headers de segurança.

**Correção recomendada:**
```java
http.headers(headers -> headers
  .frameOptions(frame -> frame.deny())
  .contentTypeOptions(Customizer.withDefaults())
  .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).preload(true))
);
```

### SA-006 – CORS inconsistente (Média) - Confirmado
**Arquivo:linha:** `src/main/java/br/com/passaportedigital/identidade/interno/auth/AuthController.java:13`

**Descrição:** Apenas `@CrossOrigin(origins = "http://localhost:3000")` em `AuthController`. Demais controllers sem anotação; `SecurityConfig` não define `CorsConfigurationSource` global.

**Impacto real:** Requisições CORS de outros endpoints podem falhar ou configuração pode ficar inconsistente entre ambientes.

**Correção recomendada:** Configurar `CorsConfigurationSource` bean global em `SecurityConfig` com origens/métodos/headers/allowCredentials restritos por ambiente.

### SA-007 – Tratamento de exceções de segurança (Média) - Confirmado
**Arquivo:linha:** `src/main/java/br/com/passaportedigital/shared/web/GlobalHandlerException.java:19-55`

**Descrição:** `@RestControllerAdvice` trata `BusinessException`, `DataIntegrityViolationException`, `MethodArgumentNotValidException`. Não trata `AccessDeniedException`, `AuthenticationException`/erros do resource server. Spring Security gerencia 401/403 por padrão.

**Impacto real:** Respostas de acesso negado/autenticação podem não seguir o formato `ProblemDetail` unificado ou expor mensagens indesejadas dependendo da configuração.

**Correção recomendada:** Adicionar handlers para `AccessDeniedException` (403) e customizar `AuthenticationEntryPoint`/`AccessDeniedHandler` para retornar `ProblemDetail` consistente.

### SA-008 – Proteção contra brute-force (Média) - Confirmado
**Arquivo:linha:** `src/main/java/br/com/passaportedigital/identidade/interno/auth/AuthService.java:35-50`

**Descrição:** Login usa `AuthenticationManager` mas não há rate limiting, captcha, bloqueio por tentativas ou delays no código analisado.

**Impacto real:** Vulnerável a força bruta em `/auth/login`.

**Correção recomendada:** Implementar rate limiting (Bucket4j/Redis), bloquear por IP/email após N tentativas, considerar account lockout com cuidado para evitar DoS/enumeration.

### SA-009 – /users/me (Baixa/Média) - Confirmado
**Arquivo:linha:** `src/main/java/br/com/passaportedigital/identidade/interno/usuario/UserController.java:25-31`

**Descrição:** Obtém ID do `sub` do JWT e busca via `IdentityContract`. Depende da validação do token. Se token válido, retorna dados do usuário.

**Impacto real:** Baixo se autenticação/JWT corretos.

### SA-010 – Configuração e segredos (Info/Média) - Confirmado
**Arquivo:linha:** `src/main/resources/application.properties:1-23`

**Descrição:**
- Segredos via variáveis de ambiente (`DB_PASSWORD`, `JWT_SECRET`) - bom
- URL/usuário com valores default (pode vazar contexto) mas senha só vem de env
- `spring.sql.init.mode=always` executa `data.sql` toda inicialização
- `spring.jpa.hibernate.ddl-auto=none`
- Limites de multipart definidos

**Impacto real:** `data.sql` sempre executado - aceitável para seed, mas deve ser controlado por perfil. Defaults no properties não devem ser usados em produção.

### SA-011 – Dependências (Info) - A verificar
**Arquivo:linha:** `pom.xml:9,53,39-60`

**Descrição:** Spring Boot 4.1.1, Spring Security, OAuth2 Resource Server, springdoc 3.1.0. Versões podem ter CVEs; precisa verificação.

**Como testar:** `mvn versions:display-dependency-updates` e/ou `mvn org.owasp:dependency-check-maven:check` (se plugin disponível).

## 4) O que está BEM feito

- **Senhas**: `BCryptPasswordEncoder` (`SecurityConfig:52-55`), hash em `senha_hash` (`UserAccount:28`), `IdentityUserDetailsService` só expõe hash para autenticação.
- **Login seguro**: Mensagem genérica "Credenciais inválidas" tanto em falha de autenticação quanto quando usuário não encontrado (`AuthService:39-50`). `LoginRequest.toString()` não expõe senha (`LoginRequest:11-14`).
- **JWT**: Validação de tamanho mínimo da chave (`JwtProperties:12-14`), issuer validado no decoder (`SecurityConfig:75`), claims com `roles` e conversor para `ROLE_*` (`SecurityConfig:81-89`), stateless session (`SecurityConfig:39`).
- **Autorização**: Uso de `@PreAuthorize("hasRole('PROFESSOR')")` em operações sensíveis (criar/atualizar/upload máquina) (`MaquinaController:36,75,91`).
- **Tratamento de erros**: `GlobalHandlerException` com `ProblemDetail` RFC 9457, mapeamento de validação com campo->mensagem (`GlobalHandlerException:41-54`), proteção contra vazamento em caso de violação de constraint única.
- **Configuração**: Segredos via variáveis de ambiente, `ddl-auto=none`, DTOs usados ao invés de expor entidades diretamente em muitos endpoints.
- **Validação**: Bean Validation em requests (`@Valid` em controllers/records).

## 5) Plano de correção priorizado

| Prioridade | ID | Ação | Esforço |
|---|---|---|---|
| 1 | SA-001 | Remover `perfilId` do `RegistroRequest` público OU forçar perfil ALUNO ignorando valor do cliente. Criar endpoint admin protegido para atribuir perfis. | Baixo |
| 2 | SA-002/SA-003 | Endurecer upload: whitelist MIME/extensão/magic-bytes, nome seguro, configurar diretório via properties, evitar URL hardcoded, considerar não expor `/uploads/**` publicamente ou servir com validação. | Médio |
| 3 | SA-005/SA-006/SA-007 | Configurar CORS global, headers de segurança e handlers para `AccessDeniedException`/`AuthenticationEntryPoint` retornando `ProblemDetail`. | Médio |
| 4 | SA-004/SA-008 | Avaliar `aud`, implementar proteção contra brute-force (rate limiting), planejar revogação se logout necessário. | Médio/Alto |
| 5 | SA-011 | Verificar dependências com `mvn versions:display-dependency-updates` / `dependency-check`. | Baixo |

## 6) Checklist final

- [x] SecurityFilterChain revisado (rotas públicas/protegidas)
- [x] JWT analisado (algoritmo, claims, validação)
- [x] Fluxo de autenticação/cadastro revisado
- [x] Autorização por roles verificada
- [x] Upload analisado
- [x] Tratamento de erros e exposição revisados
- [x] Configurações/segredos revisados
- [x] Dependências listadas (a verificar CVEs)
- [x] Integração frontend/CORS avaliada
- [x] Relatório gerado em português com arquivo:linha

---

**Pergunta:** Qual achado você deseja corrigir primeiro? (responda com o ID, ex. SA-001, ou descreva a correção desejada)
