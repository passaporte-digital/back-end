# AGENTS.md — Passaporte Digital das Máquinas

## 1. Contexto do projeto

O Passaporte Digital das Máquinas é uma aplicação para centralizar e padronizar solicitações e atendimentos de manutenção de máquinas do Centro WEG/SENAI.

O sistema deve permitir que usuários acessem a plataforma por um QR Code, façam login e utilizem as funcionalidades autorizadas para seu perfil. O fluxo principal é:

1. O aluno identifica um problema e registra uma solicitação vinculada a uma máquina.
2. O professor analisa a solicitação e define o encaminhamento e, quando aplicável, o responsável.
3. O atendimento registra o serviço, o parecer técnico e as ações corretivas e preventivas.
4. Os status da solicitação e da máquina são atualizados de acordo com o processo.
5. Os registros ficam disponíveis para consulta e rastreabilidade.

O objetivo é reduzir a dependência de comunicação informal, evitar informações incompletas e facilitar o acompanhamento das solicitações.

## 2. Tecnologias definidas na documentação

- **Back-end:** Java 21 e Spring Boot.
- **Front-end:** React e TypeScript.
- **Persistência:** Spring Data JPA / Hibernate.
- **API:** REST, com comunicação em JSON.
- **Autenticação e autorização:** Spring Security e JWT.
- **Documentação da API:** Swagger / OpenAPI.
- **Testes de back-end:** JUnit e Mockito, usando `spring-boot-starter-test`.
- **Build do back-end:** Maven.
- **Arquitetura:** monólito modular, organizado com separação de responsabilidades inspirada em MVC.
- **Versionamento e colaboração:** Git e GitHub.
- **Banco de dados descrito na seção de tecnologias:** PostgreSQL, com hospedagem prevista no Neon.

**Importante:** antes de alterar dependências, configuração ou scripts de banco, confira os arquivos reais do repositório (`pom.xml`, `package.json`, configurações e migrations). A documentação apresenta PostgreSQL/Neon, mas, se o código atual estiver configurado para outro banco, não troque a tecnologia sem autorização explícita.

## 3. Princípios de desenvolvimento

- Antes de implementar, inspecione a estrutura existente e siga os padrões já adotados no repositório.
- Faça mudanças pequenas, focadas na tarefa solicitada e consistentes com a arquitetura atual.
- Não introduza frameworks, bibliotecas, serviços externos ou complexidade desnecessária.
- Não migre o sistema para microsserviços: a arquitetura definida é um monólito modular.
- Preserve compatibilidade com as funcionalidades existentes.
- Não invente requisitos. Quando uma regra de negócio estiver indefinida ou houver contradição entre documentação e código, sinalize a dúvida em vez de assumir silenciosamente.
- Não afirme que testes, builds ou verificações passaram sem executá-los.
- Atualize a documentação pertinente quando uma mudança alterar comportamento, endpoints, configuração ou instruções de execução.

## 4. Arquitetura e separação de responsabilidades

Organize o sistema por módulos funcionais, como autenticação, usuários, máquinas, solicitações e atendimentos, respeitando a estrutura real do repositório.

No back-end, mantenha responsabilidades separadas:

- **Controller:** recebe requisições HTTP, valida a entrada no limite da API e delega o processamento aos serviços.
- **Service:** concentra regras de negócio, validações de domínio, coordenação de operações e transações.
- **Repository:** encapsula a persistência com Spring Data JPA/Hibernate.
- **Entity/Model:** representa os dados persistidos e o domínio.
- **DTOs:** definem os dados de entrada e saída da API; evite expor entidades JPA diretamente nos endpoints.
- **Contratos públicos entre módulos:** quando módulos precisarem se comunicar, prefira interfaces/contratos e DTOs explícitos. Não acesse diretamente detalhes internos de outro módulo nem dependa de suas entidades privadas.

Não coloque regras de negócio em controllers ou componentes de interface. Evite duplicar a mesma regra em diferentes camadas.

No front-end, use React e TypeScript, componentes reutilizáveis e tipos explícitos para os dados trocados com a API. Mantenha chamadas HTTP e lógica de apresentação organizadas conforme os padrões já existentes.

## 5. Perfis e autorização

Na primeira versão, os perfis previstos são:

- `ALUNO`
- `PROFESSOR`

A documentação também menciona professores/coordenadores; o modelo de perfis definido para a primeira versão agrupa as permissões administrativas no perfil `PROFESSOR`. Não crie um perfil `COORDENADOR` sem uma decisão explícita da equipe.

### ALUNO

Pode:

- Acessar a plataforma e consultar o status das máquinas.
- Criar solicitações e descrever o problema.
- Anexar evidências quando a funcionalidade estiver disponível.
- Consultar o status e as informações de suas próprias solicitações.

Não pode:

- Alterar o status de uma solicitação.
- Encerrar solicitações.
- Alterar dados de máquinas.
- Gerenciar usuários, permissões ou configurações administrativas.
- Acessar funcionalidades administrativas.

### PROFESSOR

Pode, conforme as regras implementadas:

- Visualizar e analisar solicitações.
- Alterar o status e editar informações autorizadas.
- Definir responsáveis e encaminhar atendimentos.
- Registrar informações do atendimento e encerrar solicitações.
- Consultar histórico e dados das máquinas.
- Cadastrar e editar máquinas.
- Cadastrar usuários e administrar permissões.

**Segurança obrigatória:** valide autorização no back-end em todas as operações protegidas. Ocultar botões ou páginas no front-end não substitui a autorização na API. Um aluno não pode consultar ou alterar solicitações de terceiros quando a regra permitir acesso apenas às próprias solicitações.

## 6. Domínio e dados

A documentação descreve as seguintes entidades/tabelas. Use os nomes e mapeamentos efetivamente existentes no código e no banco; não faça renomeações em massa sem autorização.

### Usuários (`usuario` na documentação)

Campos documentados: `id`, `nome`, `email`, `senha_hash`, `perfil_id`, `matricula`, `criado_em`, `url_foto` e `cadastro`.

- `id`: identificador primário.
- `email`: obrigatório e único.
- `senha_hash`: guardar somente hash de senha, nunca senha em texto puro.
- `perfil_id`: associação obrigatória com o perfil.
- `matricula`, `url_foto` e `cadastro`: respeitar nulabilidade e unicidade conforme o schema real.

### Máquinas (`maquinas`)

Campos documentados: `id`, `codigo`, `nome`, `descricao`, `status` e `url_foto`.

- `codigo` deve ser único.
- Status de máquina usados pela API: `OPERANDO`, `EM_MANUTENCAO`, `PARADA`. O front-end pode apresentar `OPERANDO` como “Ativa” ou “Operacional”.
- A situação atual da máquina deve permanecer registrada na entidade/tabela de máquinas.
- A URL da imagem pode ser armazenada no banco; o arquivo pode ficar em armazenamento apropriado.

### Solicitações (`solicitacoes`)

Campos documentados: `id`, `numero`, `solicitante_id`, `maquina_id`, `tipo`, `descricao`, `prioridade`, `status` e `criado_em`.

- `numero` deve ser único.
- Cada solicitação pertence a um solicitante e está relacionada a uma máquina.
- Campos obrigatórios devem ser validados no servidor.
- Status documentados: `EM_ANALISE`, `EM_MANUTENCAO`, `CONCLUIDO`, `CANCELADO`.
- O aluno abre e acompanha; o professor analisa e gerencia.

### Anexos (`anexos_solicitacao`)

Campos documentados: `id`, `solicitacao_id`, `url_arquivo` e `tamanho_bytes`.

- Um chamado pode possuir vários anexos.
- Validar tamanho e tipo de arquivo no servidor conforme os limites definidos pela aplicação.
- Não confiar em nomes, extensões ou metadados enviados pelo cliente.

### Atendimentos (`atendimento` na seção de schema)

Campos documentados: `id`, `solicitacao_id`, `professor_id`, `data_inicio`, `data_fim`, `nome_responsavel`, `prioridade`, `categoria_tecnica`, `status`, `parecer_tecnico`, `acoes_preventivas`, `acoes_corretivas` e `status_maquina`.

- `data_fim` pode ser nulo enquanto o atendimento estiver em andamento.
- O status do atendimento, o status da solicitação e o status da máquina têm significados diferentes. Não os trate como um único campo.
- O registro deve identificar a solicitação e o professor associado ao atendimento.

### Perfis (`perfil`)

Os usuários estão associados a um perfil por meio de `perfil_id`. Os perfis previstos para a primeira versão são `ALUNO` e `PROFESSOR`.

**Observação sobre divergências:** a documentação contém variações de nomenclatura e estrutura, incluindo `usuario`/`usuarios`, `atendimento`/`atendimentos`, além de menção a `pareceres_tecnicos` em uma visão geral. Também há referências a `responsavel_id` que não aparecem em todas as tabelas descritas. Antes de criar ou alterar entidades, confirme o schema vigente e as migrations; não crie tabelas ou campos presumindo que essas variações já foram resolvidas.

## 7. Regras de negócio essenciais

- Toda solicitação deve estar associada a um solicitante e a uma máquina válida.
- A abertura de solicitação deve gerar um número de identificação único, conforme o padrão existente no projeto.
- Respeite os status documentados e as transições permitidas pela implementação ou por uma regra de negócio aprovada.
- Somente usuários autorizados podem analisar, encaminhar, atualizar status ou encerrar solicitações.
- O encerramento deve registrar as informações de atendimento exigidas pelo modelo atual.
- Atualizações relacionadas da solicitação, do atendimento e da máquina devem preservar a consistência dos dados; use transações quando necessário.
- Não marque uma máquina como disponível ou parada por inferência arbitrária. A atualização deve seguir as regras de negócio estabelecidas.
- Preserve a rastreabilidade das solicitações e dos atendimentos. Não exclua registros históricos silenciosamente.
- Se não houver regra definida para prioridade, cancelamento, transição de status ou atribuição de responsável, não invente uma política; identifique a lacuna.

## 8. API REST

- Siga os padrões de rotas, códigos HTTP, tratamento de erros e serialização já usados no projeto.
- Utilize DTOs para contratos de entrada e saída.
- Valide dados recebidos e retorne erros claros, sem expor stack traces ou informações internas.
- Documente endpoints com Swagger/OpenAPI conforme a configuração existente.
- Não exponha hashes de senha, tokens, segredos ou dados pessoais desnecessários nas respostas.
- Mantenha autenticação e autorização consistentes com Spring Security/JWT.
- Ao alterar um endpoint, verifique os consumidores no front-end e atualize os testes e a documentação relacionados.

## 9. Segurança e configuração

- Nunca coloque senhas, tokens JWT, chaves, credenciais ou URLs de conexão com segredos diretamente no código ou em commits.
- Utilize variáveis de ambiente e a configuração já adotada pelo projeto.
- Não registre senhas, tokens ou conteúdo sensível em logs.
- Armazene senhas apenas com mecanismo de hash seguro já configurado no projeto.
- Valide autorização no servidor, inclusive para acesso a recursos por identificador.
- Valide arquivos anexados e evite caminhos de arquivo controlados diretamente pelo usuário.
- Não desative filtros de segurança ou validações apenas para fazer um teste passar.
- Não altere configurações de produção sem solicitação explícita.

## 10. Testes e qualidade

Para o back-end, utilize JUnit e Mockito conforme as dependências existentes.

Priorize testes para:

- Validação de campos obrigatórios e valores inválidos.
- Cadastro e consulta de máquinas.
- Criação de solicitações e geração de número único.
- Autorização por perfil e acesso às próprias solicitações.
- Transições de status.
- Atribuição de responsável e registro de atendimento.
- Atualização consistente do status da máquina.
- Cenários de erro e recursos inexistentes.

Use mocks para isolar dependências em testes unitários e testes de integração quando forem necessários para validar a interação com persistência ou segurança. Não dependa de serviços externos reais em testes unitários.

Para o front-end, siga as ferramentas de teste que já existirem no repositório. Não introduza uma nova ferramenta de testes sem necessidade.

Antes de concluir uma tarefa:

1. Execute os testes relevantes disponíveis.
2. Execute o build ou a verificação de tipos pertinente, se disponível.
3. Revise o diff e remova alterações incidentais.
4. Informe o que foi executado e qualquer limitação encontrada.

## 11. Git e colaboração

A documentação da equipe define este fluxo:

- `main`: versão estável.
- `develop`: integração das funcionalidades em desenvolvimento.
- `feature/nome`: trabalho isolado em uma funcionalidade.

Fluxo esperado:

`develop → feature/nome → pull request para develop → revisão/aprovação → merge`

- Não desenvolva funcionalidades diretamente em `main` ou `develop`.
- Antes de começar, confira a branch atual e o estado do diretório de trabalho.
- Não sobrescreva nem descarte mudanças locais de outras pessoas.
- Use commits com mensagens claras e descritivas, por exemplo `feat: adiciona cadastro de máquinas` ou `fix: valida acesso às solicitações`.
- Prefira uma branch por funcionalidade ou correção.
- Abra pull request para revisão antes do merge, conforme o fluxo da equipe.
- Não faça push, merge, reset destrutivo ou rebase de branches compartilhadas sem autorização.
- Nunca envie segredos, arquivos de ambiente local ou artefatos gerados desnecessários ao repositório.

## 12. Processo recomendado para cada tarefa

1. Entenda o pedido e identifique o módulo afetado.
2. Inspecione a estrutura, os padrões e as implementações relacionadas.
3. Confirme contratos entre front-end e back-end, schema e regras envolvidas.
4. Faça a menor alteração coerente que resolva o problema.
5. Adicione ou ajuste testes.
6. Execute as verificações pertinentes.
7. Revise segurança, permissões, consistência e compatibilidade.
8. Resuma arquivos alterados, decisões tomadas, testes executados e pendências.

## 13. Limites de escopo

O objetivo é entregar a primeira versão funcional do Passaporte Digital das Máquinas, com autenticação, permissões por perfil, gerenciamento de máquinas, solicitações, atendimentos, anexos, histórico e visão geral/dashboard conforme a implementação planejada.

Não implemente automaticamente funcionalidades extras, novos perfis, novas tabelas de histórico, integrações externas ou mudanças de arquitetura sem confirmar que fazem parte do escopo aprovado.

Quando houver conflito entre este arquivo, a documentação do projeto e o código atual:

1. Use o código e as configurações reais para entender o estado atual.
2. Identifique a divergência.
3. Não faça migrações ou alterações estruturais silenciosas.
4. Peça esclarecimento quando a decisão afetar arquitetura, dados ou regras de negócio.
