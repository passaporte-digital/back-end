<img width="340" height="320" alt="Logo do Passaporte Digital" src="https://github.com/user-attachments/assets/507ccd53-9391-4f0e-a6e5-d1aef037d305" />

# PASSAPORTE DIGITAL — BACK-END

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white)
![Status](https://img.shields.io/badge/Status-Em_desenvolvimento-orange)

API do **Passaporte Digital das Máquinas**, solução desenvolvida para centralizar e padronizar o registro e o acompanhamento de solicitações de manutenção no Centro WEG/SENAI.

Este repositório contém a aplicação Java responsável pela camada de serviços, persistência de dados e exposição de recursos HTTP para integração com o front-end.

## Objetivo

Disponibilizar os recursos necessários para registrar usuários, máquinas, solicitações e informações de atendimento. A API deve apoiar o fluxo que começa com a identificação de um problema e termina com a conclusão da solicitação e o registro de seu histórico.


## Domínios do sistema

A estrutura do código está organizada nestes módulos:

| Módulo | Responsabilidade |
|---|---|
| `identidade` | Autenticação, usuários, perfis e segurança. |
| `maquina` | Cadastro, consulta e atualização de máquinas. |
| `solicitacao` | Solicitações e seus anexos. |
| `atendimento` | Encaminhamento e registro do serviço, incluindo parecer técnico e ações corretivas e preventivas. |
| `dashboard` | Indicadores consolidados para consulta. |
| `shared` | Configurações e componentes usados por mais de um módulo. |

A documentação funcional prevê os perfis `ALUNO` e `PROFESSOR`, além de fluxos de análise, encaminhamento, atendimento e encerramento de solicitações. A disponibilidade de cada operação depende dos controllers e serviços implementados na branch atual.

## Tecnologias

As dependências abaixo foram identificadas no `pom.xml` do projeto enviado:

- **Java 21** — linguagem da aplicação.
- **Spring Boot 4.1.1** — configuração e execução da aplicação.
- **Spring Data JPA / Hibernate** — persistência e mapeamento objeto-relacional.
- **Spring Web MVC** — exposição de endpoints HTTP.
- **Spring Security** — dependência para recursos de segurança da aplicação.
- **Bean Validation** — validação de dados recebidos pela API.
- **PostgreSQL JDBC Driver** — driver JDBC para conexão com PostgreSQL.
- **Lombok** — redução de código repetitivo em classes Java.
- **Springdoc OpenAPI 3.1.0** — documentação dos endpoints.
- **Maven Wrapper** — execução do Maven com a versão configurada pelo projeto.

O `pom.xml` já inclui o driver `org.postgresql:postgresql` em escopo de execução, necessário para a conexão JDBC com PostgreSQL.

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

> A presença de uma dependência no `pom.xml` não significa que todos os fluxos correspondentes estejam finalizados. Por exemplo, a configuração de autenticação, autorização e JWT deve ser conferida na implementação da branch que será publicada.

## Banco de dados

O projeto utiliza **PostgreSQL** como banco de dados relacional. A documentação do Passaporte Digital prevê o uso do PostgreSQL hospedado no **Neon**, permitindo que os integrantes da equipe acessem o mesmo banco de desenvolvimento por meio de uma conexão configurada.

O acesso ao banco é realizado pelo back-end utilizando Spring Data JPA/Hibernate e o driver JDBC do PostgreSQL. O front-end não deve se conectar diretamente ao banco: toda leitura e gravação de dados deve ocorrer por meio da API.

A configuração de persistência deve respeitar o esquema e as tabelas definidos pela equipe. Antes de alterar `spring.jpa.hibernate.ddl-auto`, confirme a estratégia adotada no ambiente compartilhado para evitar modificações indesejadas na estrutura do banco.

### Docker Compose

O Compose inicia o PostgreSQL 18 local, o back-end e o front-end. O Next.js encaminha `/api/backend/...` para o back-end pela rede interna do Compose. Na primeira inicialização de um volume vazio, um serviço de importação copia schema e dados do Neon para o banco local. A importação é somente leitura no Neon e não se repete quando o volume local já contém a tabela `perfil`. O back-end usa apenas o PostgreSQL local; o Hibernate fica com `ddl-auto=none`.

Configure `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` com os dados do Neon, e `LOCAL_DB_USERNAME` e `LOCAL_DB_PASSWORD` para o PostgreSQL local em `.env`. Em seguida, execute `docker compose up --build` e acesse `http://localhost:3000` (ou a porta definida por `HTTP_PORT`). O volume `postgres-data-v18` preserva os dados locais entre reinicializações. O banco e o back-end não publicam portas no host.

## Configuração segura do banco

Não armazene usuário, senha, tokens ou strings de conexão privadas diretamente no Git. No arquivo `src/main/resources/application.properties`, utilize variáveis de ambiente, por exemplo:

```properties
spring.application.name=Passaporte.digital

spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Configure as variáveis no ambiente em que a aplicação será executada.

### Exemplo no PowerShell (Windows)

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/passaporte_digital"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="SUA_SENHA_LOCAL"
```

### Exemplo no Linux/macOS

```bash
export DB_URL="jdbc:postgresql://localhost:5432/passaporte_digital"
export DB_USERNAME="postgres"
export DB_PASSWORD="SUA_SENHA_LOCAL"
```

Os valores acima são exemplos para um banco local. Para utilizar o banco compartilhado da equipe, configure os dados de conexão fornecidos pelos responsáveis pelo ambiente, sem publicá-los no repositório.

## Estrutura do projeto

O `pom.xml` fica na raiz do repositório. O código é organizado por domínio, com detalhes internos separados dos contratos públicos de cada módulo:

```text
back-end/
├── pom.xml
├── README.md
├── docs/
│   └── relatorios/              # relatórios e documentos permanentes do projeto
└── src/
    ├── main/
    │   ├── java/br/com/passaportedigital/
    │   │   ├── atendimento/
    │   │   │   ├── interno/       # controllers, entidades, repositórios, serviços e mappers
    │   │   │   └── publico/
    │   │   │       ├── enums/
    │   │   │       └── dto/
    │   │   │           ├── request/
    │   │   │           └── response/
    │   │   ├── dashboard/
    │   │   │   ├── interno/
    │   │   │   └── publico/dto/response
    │   │   ├── identidade/
    │   │   │   ├── interno/       # autenticação, segurança e usuários
    │   │   │   └── publico/       # contratos, enums e DTOs
    │   │   ├── maquina/
    │   │   │   ├── interno/
    │   │   │   └── publico/       # contratos, enums e DTOs
    │   │   ├── solicitacao/
    │   │   │   ├── interno/
    │   │   │   └── publico/       # contratos, enums e DTOs
    │   │   ├── shared/            # configurações e componentes transversais
    │   │   └── PassaporteDigitalApplication.java
    │   └── resources/
    └── test/
```

Em cada módulo, os contratos ficam em `publico`. DTOs de entrada e saída ficam, respectivamente, em `publico/dto/request` e `publico/dto/response`; enums ficam em `publico/enums`. Módulos sem determinado tipo de contrato não precisam criar a pasta correspondente.

## Relatórios do projeto

Os relatórios permanentes estão versionados em [`docs/relatorios`](docs/relatorios/):

- [Plano de execução dos testes da API](docs/relatorios/Plano_Execucao_Testes_API.xlsx)
- [Relatório de não conformidades da análise técnica](docs/relatorios/Relatorio_Nao_Conformidades_Analise_Tecnica.docx)

## Como executar

### Pré-requisitos

- JDK **21** instalado e configurado.
- PostgreSQL acessível e com o banco/esquema preparado.
- Git para obter o repositório.
- Acesso à internet na primeira execução do Maven Wrapper, caso ele precise baixar componentes.

### 1. Clone o repositório

Use a URL do repositório disponibilizada pela organização:

```bash
git clone <URL_DO_REPOSITORIO_BACK_END> back-end
cd back-end
```

O `pom.xml` está na raiz do repositório clonado.

### 2. Configure o banco de dados

Prepare o PostgreSQL, configure as variáveis `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` e confirme que o `application.properties` utiliza essas variáveis. Para uma instância local, use o formato `jdbc:postgresql://localhost:5432/passaporte_digital`. Para o Neon ou outro serviço hospedado, use a URL JDBC fornecida pelo provedor e os parâmetros SSL exigidos por ele. Não reutilize credenciais publicadas em arquivos versionados.

### 3. Inicie a aplicação

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

A porta padrão do Spring Boot é `8080`, a menos que outra porta seja definida na configuração.

### 4. Execute os testes

**Windows:**

```powershell
.\mvnw.cmd test
```

**Linux/macOS:**

```bash
./mvnw test
```

Os testes usam o perfil `test` e o banco H2 em memória configurados em `src/test/resources/application-test.properties`. A execução da suíte não precisa de PostgreSQL, Cloudinary ou credenciais locais; a base temporária é recriada para o contexto de teste.

## Endpoints

Consulte os endpoints disponíveis na especificação OpenAPI em `/v3/api-docs` ou na interface Swagger em `/swagger-ui/index.html`. As operações implementadas variam por módulo; a API ainda não oferece CRUD completo para todas as entidades.

## Documentação da API

O projeto inclui Springdoc OpenAPI. Com a aplicação em execução, os endereços usuais são:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Especificação OpenAPI: `http://localhost:8080/v3/api-docs`

A disponibilidade dessas páginas depende da configuração de segurança e da inicialização correta da aplicação.

## Integração com o front-end

O front-end Next.js utiliza a URL da API configurada por `NEXT_PUBLIC_API_URL`. Em desenvolvimento local, o valor padrão do front-end é `http://localhost:8080`.

Os dois repositórios precisam manter alinhados:

- caminhos e métodos HTTP;
- nomes e formatos dos campos JSON;
- formato de resposta do login e do token;
- regras de autenticação e autorização;
- valores de status de solicitações e máquinas.

## Segurança — importante antes de publicar

Configure as credenciais de banco e serviços somente no arquivo local `.env`, que não deve ser versionado. Se credenciais reais já foram enviadas ao repositório remoto, rotacione-as no provedor e revise o histórico do Git.

Nunca inclua neste README senhas, tokens JWT, chaves privadas ou strings de conexão com credenciais.

---

**Passaporte Digital das Máquinas** — *Do problema identificado à manutenção resolvida, tudo em um só lugar.*
