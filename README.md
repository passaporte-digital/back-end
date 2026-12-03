<img width="340" height="320" alt="Logo do Passaporte Digital" src="https://github.com/user-attachments/assets/507ccd53-9391-4f0e-a6e5-d1aef037d305" />

# PASSAPORTE DIGITAL --- BACK-END

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![SpringBoot](https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-4169E1?logo=postgresql)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven)
![Status](https://img.shields.io/badge/Status-Em_desenvolvimento-orange)

API REST do **Passaporte Digital das Máquinas**, sistema de apoio à
manutenção dos equipamentos do Centro WEG/SENAI. O back-end concentra
regras de negócio, autenticação, autorização, persistência e integração
com armazenamento de imagens.

## 1. Objetivo

Fornecer ao front-end os serviços necessários para gerenciar usuários,
máquinas, solicitações de manutenção e atendimentos. A API registra o
ciclo de vida de uma solicitação, desde sua abertura pelo aluno até o
encaminhamento e a conclusão do atendimento, mantendo os dados e o
histórico no banco de dados.

O front-end não deve acessar o PostgreSQL diretamente: todas as
operações de leitura e escrita passam pela API.

## 2. Perfis de usuário e permissões

O código utiliza os perfis `ALUNO` e `PROFESSOR`, aplicados por meio do
Spring Security e de tokens JWT.

### Aluno (`ALUNO`)

-   Autentica-se na aplicação.
-   Registra solicitações de manutenção para máquinas.
-   Consulta somente as próprias solicitações pelo endpoint
    `/solicitacoes/minhas`.
-   Envia e consulta anexos de suas solicitações, respeitando a
    validação de propriedade.
-   Cancela solicitações conforme as regras de negócio do serviço.

### Professor (`PROFESSOR`)

-   Autentica-se na aplicação.
-   Cadastra e atualiza máquinas e envia imagens.
-   Consulta máquinas.
-   Consulta todas as solicitações.
-   Encaminha solicitações para atendimento.
-   Registra, consulta e atualiza atendimentos.
-   Consulta dados consolidados do dashboard.
-   Consulta anexos de solicitações conforme as regras de acesso.

**Cadastro:** `POST /auth/registro` cria uma conta com perfil `ALUNO`. O
cadastro de contas `PROFESSOR` não é disponibilizado por esse endpoint;
depende do processo administrativo definido para o ambiente.

## 3. Módulos e responsabilidades

  -----------------------------------------------------------------------
  Módulo                              Responsabilidade
  ----------------------------------- -----------------------------------
  `identidade`                        Login, registro de aluno, usuários,
                                      perfis, emissão/validação de JWT e
                                      segurança.

  `maquina`                           Cadastro, consulta, atualização e
                                      upload de imagem de máquinas.

  `solicitacao`                       Registro, listagem, encaminhamento,
                                      cancelamento e anexos de
                                      solicitações.

  `atendimento`                       Encaminhamento, criação, consulta e
                                      atualização de atendimentos e dados
                                      técnicos.

  `dashboard`                         Indicadores consolidados de
                                      máquinas, solicitações e
                                      atendimentos.

  `shared`                            Configurações transversais,
                                      armazenamento, exceções e
                                      tratamento de erros.
                                      
  -----------------------------------------------------------------------

A organização separa detalhes internos (controllers, entidades,
repositórios, serviços e mappers) dos contratos públicos (DTOs, enums e
interfaces de integração).

## 4. Tecnologias

Dependências identificadas no `pom.xml`:

-   **Java 21** --- linguagem.
-   **Spring Boot 4.1.1** --- framework da aplicação.
-   **Spring Web MVC** --- endpoints HTTP/REST.
-   **Spring Data JPA / Hibernate** --- persistência relacional.
-   **Spring Security** --- autenticação e autorização.
-   **OAuth2 Resource Server / JWT** --- validação de tokens Bearer.
-   **Bean Validation** --- validação de entrada.
-   **PostgreSQL** --- banco de dados principal.
-   **Cloudinary** --- armazenamento de imagens e anexos.
-   **Lombok** --- redução de código repetitivo.
-   **Springdoc OpenAPI 3.1.0** --- documentação interativa da API.
-   **Maven Wrapper** --- execução padronizada do Maven.
-   **JUnit/Spring Boot Test, H2 e JaCoCo** --- testes e relatório de
    cobertura.

## 5. Modelo de estados

### Estado da máquina

Enum `StatusMaquina`:

  Valor na API      Significado na interface
  ----------------- --------------------------
  `OPERANDO`        Operacional
  `EM_MANUTENCAO`   Em manutenção
  `PARADA`          Parada

### Estado da solicitação

Enum `StatusSolicitacao`:

  Valor na API      Significado
  ----------------- ---------------------------
  `EM_ANALISE`      Em análise
  `EM_MANUTENCAO`   Em manutenção/atendimento
  `CONCLUIDA`       Concluída
  `CANCELADO`       Cancelada

### Prioridade

A solicitação utiliza os níveis definidos pelo enum `Prioridade`
(`BAIXA`, `MEDIA`, `ALTA`). O front-end pode apresentar rótulos com
acentuação, mas deve enviar os valores aceitos pela API.

O módulo de atendimento também possui o enum `StatusAtendimento`.
Consulte o código do módulo e a documentação OpenAPI para os valores e
transições aplicáveis.

## 6. Endpoints REST

Os caminhos abaixo são relativos à URL base do back-end (por exemplo,
`http://localhost:8080`). Os endpoints protegidos exigem
`Authorization: Bearer <token>`, além do perfil indicado.

### Autenticação e usuário

  ------------------------------------------------------------------------
  Método            Endpoint           Acesso            Descrição
  ----------------- ------------------ ----------------- -----------------
  `POST`            `/auth/login`      Público           Autentica e
                                                         retorna token
                                                         JWT.

  `POST`            `/auth/registro`   Público           Registra novo
                                                         usuário com
                                                         perfil `ALUNO`.

  `GET`             `/users/me`        Autenticado       Retorna os dados
                                                         do usuário
                                                         autenticado.
                                                         
  ------------------------------------------------------------------------

### Máquinas

  ----------------------------------------------------------------------------------
  Método            Endpoint             Acesso            Descrição
  ----------------- -------------------- ----------------- -------------------------
  `GET`             `/maquinas`          Autenticado       Lista máquinas
                                                           cadastradas.

  `GET`             `/maquinas/{id}`     Autenticado       Consulta uma máquina pelo
                                                           ID.

  `POST`            `/maquinas`          Professor         Cadastra uma máquina.

  `PUT`             `/maquinas/{id}`     Professor         Atualiza uma máquina.

  `POST`            `/maquinas/upload`   Professor         Envia imagem
                                                           (`multipart/form-data`,
                                                           campo `arquivo`).
                                                           
  ----------------------------------------------------------------------------------

### Solicitações

  ------------------------------------------------------------------------------------------------------------
  Método            Endpoint                                             Acesso            Descrição
  ----------------- ---------------------------------------------------- ----------------- -------------------
  `POST`            `/solicitacoes`                                      Aluno             Registra uma
                                                                                           solicitação.

  `GET`             `/solicitacoes/minhas`                               Aluno             Lista as
                                                                                           solicitações do
                                                                                           aluno autenticado.

  `GET`             `/solicitacoes`                                      Professor         Lista todas as
                                                                                           solicitações.

  `PATCH`           `/solicitacoes/{id}/encaminhar?prioridade={valor}`   Professor         Encaminha
                                                                                           solicitação e
                                                                                           atualiza a
                                                                                           prioridade/status
                                                                                           conforme a regra do
                                                                                           serviço.

  `PATCH`           `/solicitacoes/{id}/cancelar`                        Aluno ou          Cancela solicitação
                                                                         professor         conforme as regras
                                                                                           de autorização e
                                                                                           negócio.
                                                                                           
  ------------------------------------------------------------------------------------------------------------

O serviço valida, entre outras condições, se o aluno é o proprietário da
solicitação e se o estado atual permite cancelamento.

### Anexos de solicitação

  -----------------------------------------------------------------------------------------------------
  Método            Endpoint                                 Acesso            Descrição
  ----------------- ---------------------------------------- ----------------- ------------------------
  `POST`            `/solicitacoes/{solicitacaoId}/anexos`   Aluno             Envia anexo em
                                                                               `multipart/form-data`,
                                                                               campo `arquivo`.

  `GET`             `/solicitacoes/{solicitacaoId}/anexos`   Aluno ou          Lista anexos,
                                                             professor         respeitando as regras de
                                                                               acesso.
                                                                               
  -----------------------------------------------------------------------------------------------------

### Atendimentos

  ------------------------------------------------------------------------------------
  Método            Endpoint                     Acesso            Descrição
  ----------------- ---------------------------- ----------------- -------------------
  `POST`            `/atendimentos/encaminhar`   Professor         Registra/atualiza
                                                                   encaminhamento,
                                                                   prioridade,
                                                                   categoria técnica e
                                                                   responsável.

  `POST`            `/atendimentos`              Professor         Cria atendimento.

  `GET`             `/atendimentos`              Professor         Lista atendimentos.

  `GET`             `/atendimentos/{id}`         Professor         Consulta
                                                                   atendimento pelo
                                                                   ID.

  `PUT`             `/atendimentos/{id}`         Professor         Atualiza
                                                                   atendimento.
                                                                   
  ------------------------------------------------------------------------------------

As transições entre solicitação, atendimento e estado da máquina são
controladas pelos serviços de negócio. O atendimento é concluído quando
a máquina retorna ao estado operacional, conforme a descrição do
controller.

### Dashboard

  -----------------------------------------------------------------------
  Método            Endpoint          Acesso            Descrição
  ----------------- ----------------- ----------------- -----------------
  `GET`             `/dashboard`      Professor         Retorna
                                                        indicadores
                                                        consolidados de
                                                        máquinas,
                                                        solicitações,
                                                        categorias e
                                                        séries mensais.

  -----------------------------------------------------------------------

> Esta tabela reflete os mappings encontrados nos controllers da versão
> analisada. Consulte o Swagger/OpenAPI em execução para detalhes dos
> parâmetros, DTOs, respostas e códigos HTTP.

## 7. Banco de dados e persistência

O banco principal é **PostgreSQL**. A aplicação utiliza Spring Data
JPA/Hibernate e o driver JDBC do PostgreSQL.

A configuração de `src/main/resources/application.properties` é feita
por variáveis de ambiente:

``` properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=${JPA_DDL_AUTO:none}
```

Por padrão, `JPA_DDL_AUTO` é `none`, pois o ambiente compartilhado já
possui schema criado. Não altere essa configuração em banco
compartilhado sem combinar com a equipe.

### Docker Compose e cópia do banco

O `docker-compose.yml` define: - PostgreSQL 18 local; - serviço de
importação inicial que copia os dados do Neon para o PostgreSQL local
quando o volume ainda não foi inicializado; - back-end Spring Boot; -
front-end Next.js.

A importação lê o banco remoto e restaura uma cópia no banco local.
Depois da inicialização, o back-end do Compose usa o PostgreSQL local. O
volume `postgres-data-v18` preserva os dados entre reinicializações.

Para usar o Compose, configure as variáveis do `.env.example` em um
arquivo local `.env`. A importação inicial exige as credenciais de
leitura do banco remoto (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) e as
credenciais do banco local (`LOCAL_DB_USERNAME`, `LOCAL_DB_PASSWORD`).
Não compartilhe nem versione o `.env`.

## 8. Variáveis de ambiente

Copie o modelo e preencha os valores no arquivo local:

``` bash
cp .env.example .env
```

No Windows PowerShell, também é possível copiar manualmente:

``` powershell
Copy-Item .env.example .env
```

Variáveis utilizadas:

  -----------------------------------------------------------------------
  Variável                            Finalidade
  ----------------------------------- -----------------------------------
  `DB_URL`                            URL JDBC do banco remoto usado pelo
                                      importador do Compose ou pela
                                      execução local.

  `DB_USERNAME`                       Usuário do banco remoto.

  `DB_PASSWORD`                       Senha do banco remoto.

  `POSTGRES_DB`                       Nome do banco PostgreSQL local do
                                      Compose.

  `LOCAL_DB_USERNAME`                 Usuário do PostgreSQL local do
                                      Compose.

  `LOCAL_DB_PASSWORD`                 Senha do PostgreSQL local do
                                      Compose.

  `JPA_DDL_AUTO`                      Estratégia de DDL do Hibernate;
                                      padrão `none`.

  `JWT_SECRET`                        Segredo HMAC-SHA256 usado para
                                      assinar/validar JWT (mínimo de 256
                                      bits).

  `CLOUDINARY_CLOUD_NAME`             Nome da conta Cloudinary.

  `CLOUDINARY_API_KEY`                Chave da API Cloudinary.

  `CLOUDINARY_API_SECRET`             Segredo da API Cloudinary.

  `CORS_ALLOWED_ORIGINS`              Origens de front-end autorizadas
                                      por CORS.
                                      
  `HTTP_PORT`                         Porta publicada pelo front-end no
                                      Compose; padrão `3000`.
                                      
  -----------------------------------------------------------------------

Não coloque credenciais reais neste README, em commits ou em mensagens
públicas. Se uma credencial real tiver sido versionada,
revogue/rotacione-a no serviço correspondente.

## 9. Como executar localmente (sem Docker)

### Pré-requisitos

-   JDK 21 instalado.
-   PostgreSQL acessível e banco/schema preparados.
-   Maven Wrapper incluído no repositório.
-   Variáveis de ambiente configuradas.
-   Credenciais Cloudinary e segredo JWT válidos para os fluxos que
    dependem desses recursos.

### 9.1. Configurar variáveis no PowerShell

Exemplo para banco PostgreSQL local:

``` powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/passaporte_digital"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="SUA_SENHA"
$env:JWT_SECRET="COLOQUE_UM_SEGREDO_FORTE_COM_PELO_MENOS_32_BYTES"
$env:CLOUDINARY_CLOUD_NAME="SEU_CLOUD_NAME"
$env:CLOUDINARY_API_KEY="SUA_API_KEY"
$env:CLOUDINARY_API_SECRET="SEU_API_SECRET"
```

Ajuste os valores ao ambiente disponibilizado pela equipe. Essas
variáveis valem para a sessão atual do PowerShell.

### 9.2. Iniciar a API

Na raiz do repositório, onde está o `pom.xml`:

**Windows:**

``` powershell
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

``` bash
./mvnw spring-boot:run
```

A porta padrão do Spring Boot é `8080`, salvo configuração diferente. A
URL base local será:

``` text
http://localhost:8080
```

## 10. Como executar com Docker Compose

1.  Certifique-se de que Docker Desktop/Docker Engine esteja em
    execução.
2.  Crie e preencha o arquivo `.env` com base em `.env.example`.
3.  Execute o comando na pasta que contém `docker-compose.yml`:

``` bash
docker compose up --build
```

O Compose inicia o PostgreSQL local, executa a importação inicial quando
necessária, inicia a API e o front-end. A aplicação web fica disponível
em `http://localhost:3000`, ou na porta definida por `HTTP_PORT`.

Para encerrar:

``` bash
docker compose down
```

O comando acima preserva o volume de dados. Para remover também os dados
locais persistidos, seria necessário remover o volume explicitamente;
faça isso somente se tiver certeza de que não precisa dos dados.

## 11. Testes

Os testes estão em `src/test/java` e utilizam Spring Boot Test, JUnit,
H2 e bibliotecas de teste do Spring.

Execute:

**Windows:**

``` powershell
.\mvnw.cmd test
```

**Linux/macOS:**

``` bash
./mvnw test
```

O perfil de teste usa H2 em memória
(`src/test/resources/application-test.properties`), portanto a suíte
automatizada não depende do PostgreSQL de desenvolvimento.

O JaCoCo está configurado no Maven para gerar relatório de cobertura
durante a execução dos testes. Consulte `target/site/jacoco/index.html`
após a execução, caso o relatório tenha sido gerado.

## 12. Documentação interativa da API

Com o back-end em execução:

-   Swagger UI: `http://localhost:8080/swagger-ui/index.html`
-   OpenAPI JSON: `http://localhost:8080/v3/api-docs`

A documentação permite consultar os endpoints, DTOs, parâmetros e
respostas. Endpoints protegidos exigem token Bearer. A disponibilidade
do Swagger depende da configuração de segurança e da inicialização da
aplicação.

## 13. Estrutura do projeto

``` text
back-end/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── docs/
│   └── relatorios/
└── src/
    ├── main/
    │   ├── java/br/com/passaportedigital/
    │   │   ├── identidade/
    │   │   │   ├── interno/       # Auth, usuários, segurança e JWT
    │   │   │   └── publico/       # DTOs, enums e contratos
    │   │   ├── maquina/
    │   │   │   ├── interno/       # Controller, entity, repository e service
    │   │   │   └── publico/       # DTOs, enum e contrato
    │   │   ├── solicitacao/
    │   │   │   ├── interno/       # Solicitações e anexos
    │   │   │   └── publico/       # DTOs, enums e contrato
    │   │   ├── atendimento/
    │   │   │   ├── interno/       # Atendimentos
    │   │   │   └── publico/       # DTOs e enum
    │   │   ├── dashboard/
    │   │   │   ├── interno/
    │   │   │   └── publico/
    │   │   ├── shared/            # Configurações, storage e exceções
    │   │   └── PassaporteDigitalApplication.java
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/
        └── resources/
```

## 14. Integração com o front-end

O front-end Next.js utiliza o rewrite `/api/backend/:path*`, configurado
em `next.config.ts`, para encaminhar chamadas ao back-end. Em
desenvolvimento local, o destino padrão é `http://localhost:8080`.

Mantenha os dois repositórios alinhados quanto a: - caminhos e métodos
HTTP; - nomes e formatos dos campos JSON; - DTOs de requisição e
resposta; - valores dos enums de status, prioridade e categoria; -
autenticação Bearer JWT; - permissões dos perfis `ALUNO` e `PROFESSOR`.

------------------------------------------------------------------------

**Passaporte Digital das Máquinas** — *Do problema identificado à manutenção resolvida, tudo em um só lugar.*
