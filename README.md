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

A estrutura do código está organizada por áreas funcionais:

| Módulo | Responsabilidade no domínio |
|---|---|
| `Usuario` | Cadastro, consulta e atualização de usuários. |
| `Perfil` | Representação dos perfis de acesso. |
| `Maquina` | Identificação e informações das máquinas e equipamentos. |
| `Solicitacao` | Registro do chamado, máquina relacionada, solicitante, prioridade e status. |
| `AnexoSolicitacao` | Associação de arquivos de evidência às solicitações. |
| `Atendimento` | Registro das informações do atendimento realizado. |
| `ParecerTecnico` | Registro do parecer técnico e das ações corretivas e preventivas. |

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

O `pom.xml` precisa conter o driver `org.postgresql:postgresql` para que o Spring Boot consiga abrir a conexão JDBC com PostgreSQL. Exemplo de dependência Maven (mantenha a versão gerenciada pelo Spring Boot quando aplicável):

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

## Configuração segura do banco

Não armazene usuário, senha, tokens ou strings de conexão privadas diretamente no Git. No arquivo `src/main/resources/application.properties`, utilize variáveis de ambiente, por exemplo:

```properties
spring.application.name=Passaporte.digital

spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=noneF
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

app.jwt.secret=${JWT_SECRET} 

cloudinary.cloud-name=${CLOUDINARY_CLOUD_NAME}
cloudinary.api-key=${CLOUDINARY_API_KEY}
cloudinary.api-secret=${CLOUDINARY_API_SECRET}

# CORS
app.cors.allowed-origins=${CORS_ALLOWED_ORIGINS:http://localhost:5173,http://localhost:3000}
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

No pacote de código analisado, a aplicação Spring Boot está dentro da pasta `Passaporte.digital/`:

```text
back-end/
├── src/
│   ├── main/
│   │   ├── java/br/com/passaportedigital/
│   │   │   ├── atendimento/
│   │   │   │   ├── interno/
│   │   │   │   └── publico/
│   │   │   ├── dashboard/
│   │   │   │   ├── interno/
│   │   │   │   └── publico/
│   │   │   ├── identidade/
│   │   │   │   ├── interno/
│   │   │   │   └── publico/
│   │   │   ├── maquina/
│   │   │   │   ├── interno/
│   │   │   │   └── publico/
│   │   │   ├── shared/
│   │   │   │   ├── config/
│   │   │   │   ├── exception/
│   │   │   │   ├── storage/
│   │   │   │   └── web/
│   │   │   └── solicitacao/
│   │   │       ├── interno/
│   │   │       └── publico/
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── data.sql
│   │       └── sql/
│   └── test/
├── .env.example
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── mvnw
├── mvnw.cmd
├── nginx.conf
├── pom.xml
└── README.md
```

Os pacotes são organizados por domínio. Conforme a implementação evolui, cada módulo pode conter entidades, DTOs, repositórios, serviços, mappers e controllers.

## Como executar

### Pré-requisitos

- JDK **21** instalado e configurado.
- PostgreSQL acessível e com o banco/esquema preparado.
- Git para obter o repositório.
- Acesso à internet na primeira execução do Maven Wrapper, caso ele precise baixar componentes.

### 1. Clone o repositório

Use a URL do repositório disponibilizada pela organização:

```bash
git clone https://github.com/passaporte-digital/back-end.git
cd back-end
```

Se o `pom.xml` estiver diretamente na raiz do clone da sua branch, entre apenas na pasta do repositório e ignore o `cd Passaporte.digital`.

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

## Endpoints da API

No código-fonte analisado, o controller de usuários está mapeado em `/api/usuarios` e contém as seguintes operações:

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/auth/login` | Realizar login |
| POST | `/auth/registro` | Registrar usuário |
| GET | `/users/me` | Consultar usuário autenticado |
| POST | `/maquinas` | Cadastrar máquina |
| GET | `/maquinas` | Listar máquinas |
| GET | `/maquinas/{id}` | Buscar máquina por ID |
| PUT | `/maquinas/{id}` | Atualizar máquina |
| POST | `/maquinas/upload` | Enviar imagem de máquina |
| POST | `/solicitacoes` | Registrar solicitação |
| GET | `/solicitacoes` | Listar solicitações |
| GET | `/solicitacoes/minhas` | Listar solicitações do usuário |
| PATCH | `/solicitacoes/{id}/encaminhar` | Encaminhar solicitação |
| POST | `/solicitacoes/{solicitacaoId}/anexos` | Adicionar anexo |
| GET | `/solicitacoes/{solicitacaoId}/anexos` | Listar anexos |
| POST | `/atendimentos` | Registrar atendimento |
| GET | `/atendimentos` | Listar atendimentos |
| GET | `/atendimentos/{id}` | Consultar atendimento por ID |
| PUT | `/atendimentos/{id}` | Atualizar atendimento |
| GET | `/dashboard` | Consultar dados do dashboard |

Os demais módulos e endpoints devem ser conferidos na branch atual antes de ampliar esta tabela. O front-end também possui chamadas para autenticação (`/auth/login`), usuário atual (`/users/me`), máquinas (`/maquinas`) e solicitações (`/solicitacoes`); confirme que esses contratos estão implementados e alinhados entre os dois repositórios.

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

A cópia do back-end analisada continha credenciais de acesso ao banco de dados em texto puro no arquivo `application.properties`. **Antes de publicar ou continuar usando credenciais que tenham sido versionadas, altere/rotacione a senha no provedor PostgreSQL, substitua os valores fixos por variáveis de ambiente e verifique o histórico do Git.** Apagar a senha apenas em um commit novo não remove o segredo dos commits anteriores. Se uma credencial real já foi enviada a um repositório remoto, ela deve ser considerada exposta.

Nunca inclua neste README senhas, tokens JWT, chaves privadas ou strings de conexão com credenciais.

---

**Passaporte Digital das Máquinas** — *Do problema identificado à manutenção resolvida, tudo em um só lugar.*
