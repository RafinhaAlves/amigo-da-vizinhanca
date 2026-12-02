# Amigo da Vizinhança — visão geral do projeto

## Identificação

- **Nome:** Amigo da Vizinhança
- **Contexto:** projeto acadêmico de desenvolvimento de software, com uma API REST em Java, um módulo de triagem em C e materiais de apoio ao projeto.

## Integrantes

Nomes conforme aparecem no README do repositório:

- Arthur Souza da Silva
- Cleverson Rafael
- Giovanni Victor
- Huallyson Felipe Francisco de Souza Assis
- João Paulo Roberto Barbosa de Lima
- Mateus Rafael Padilha
- Rafael Alves de Santana

## Descrição do projeto

O Amigo da Vizinhança organiza o registro, a triagem e o acompanhamento de problemas urbanos relatados por moradores, como iluminação pública, pavimentação e descarte irregular de resíduos. A API permite cadastrar moradores e categorias, registrar ocorrências, atribuir equipes de manutenção e consultar atendimentos.

O fluxo principal é: o morador registra uma ocorrência com título, descrição, endereço e categoria; a ocorrência pode ser acompanhada por status e receber atribuições de equipes; após o atendimento, é possível registrar a solução e a conclusão.

O repositório também contém um programa de terminal em C que demonstra uma fila de triagem FIFO, operações de busca e ordenação e persistência local em arquivo de texto.

## Problemática

Relatos de problemas no bairro podem ficar dispersos, sem protocolo consistente, encaminhamento claro ou histórico de andamento. Isso dificulta priorizar demandas, identificar a equipe responsável e informar se o problema foi resolvido.

O projeto propõe centralizar os registros e estruturar o ciclo de vida das ocorrências, do cadastro à conclusão, com dados consultáveis e regras de negócio explícitas.

## Público-alvo

- Moradores que desejam registrar e acompanhar problemas da vizinhança.
- Associação de moradores ou pessoas responsáveis pela triagem das solicitações.
- Equipes de manutenção que recebem atribuições e registram atendimentos.
- Pessoas responsáveis por administrar e consultar as categorias, equipes e ocorrências do sistema.

## Conceitos de microserviços e arquitetura atual

**Microserviços** são uma forma de organizar um sistema como um conjunto de serviços pequenos e implantáveis independentemente. Cada serviço costuma representar uma capacidade de negócio, expõe contratos de comunicação e pode ser escalado ou atualizado sem publicar todo o sistema.

Essa abordagem pode facilitar evolução e escalabilidade independentes, mas também traz custos: comunicação por rede, falhas distribuídas, observabilidade, segurança entre serviços, consistência de dados e automação de implantação.

**O código atual não constitui uma arquitetura de microserviços.** A API é uma aplicação Spring Boot única, organizada internamente em controllers, services, repositories, DTOs e entidades — uma estrutura modular dentro de um backend único. O `docker-compose.yml` define o serviço da API; o SQL Server é uma dependência externa acessada pela aplicação.

O módulo em C também não é um microserviço neste estado: é um programa de terminal independente, sem endpoint HTTP nem integração de rede com a API. Ele persiste seus dados localmente em `ocorrencias.txt`, enquanto a API utiliza SQL Server. A separação em pastas ou em contêineres, por si só, não transforma componentes em microserviços.

## Conceitos e tipos de API

Uma **API (Application Programming Interface)** define como um software oferece operações e dados para outros consumidores, sem exigir que conheçam sua implementação interna.

Alguns estilos comuns:

- **REST:** organiza a interface em recursos HTTP, geralmente com JSON e métodos como `GET`, `POST`, `PUT`, `PATCH` e `DELETE`.
- **SOAP:** utiliza mensagens XML e contratos formais de serviço.
- **GraphQL:** permite ao consumidor solicitar campos específicos por meio de um schema e de operações de consulta.
- **RPC/gRPC:** modela chamadas remotas como operações ou métodos; gRPC normalmente utiliza Protocol Buffers.

APIs também podem ser classificadas pelo público de acesso: públicas, privadas/internas ou destinadas a parceiros. Essa classificação é diferente do estilo técnico utilizado.

**A API deste projeto é REST sobre HTTP e JSON.** Seus recursos incluem moradores, categorias, ocorrências, equipes, atribuições e atendimentos. Exemplos de operações:

| Recurso       | Exemplos de rotas                                                                        |
| ------------- | ---------------------------------------------------------------------------------------- |
| Moradores     | `POST /v1/moradores`, `POST /v1/moradores/login`, `GET /v1/moradores/{id}`         |
| Categorias    | `GET /v1/categorias`, `POST /v1/categorias`, `PUT /v1/categorias/{id}`             |
| Ocorrências  | `GET /v1/ocorrencias`, `POST /v1/ocorrencias`, `PATCH /v1/ocorrencias/{id}/status` |
| Equipes       | `GET /v1/equipes`, `POST /v1/equipes`, `PATCH /v1/equipes/{id}/ativar`             |
| Atribuições | `POST /v1/ocorrencias/{idOcorrencia}/equipes`                                          |
| Atendimentos  | `GET /v1/atendimentos`, `POST /v1/atendimentos`                                      |

O projeto não implementa SOAP, GraphQL ou gRPC.

## Funcionalidades e regras de negócio

- Cadastro, login e consulta/gestão de moradores.
- Cadastro e consulta de categorias de ocorrências.
- Registro, listagem paginada, consulta e filtragem de ocorrências.
- Atribuição de equipes e acompanhamento dos atendimentos.
- Controle de status de equipe e prioridade de atribuição.
- Registro da solução e data de conclusão da ocorrência.
- Regras que impedem alterações indevidas em ocorrências concluídas ou canceladas e exigem descrição da solução para concluir.
- No módulo C: inclusão e remoção FIFO, busca binária por protocolo, filtros e ordenação por protocolo, título ou data.

## Tecnologias utilizadas

### API e persistência

- **Java 25** e **Spring Boot 4.2**.
- **Spring Web MVC** para endpoints HTTP REST.
- **Spring Data JPA** e Hibernate para persistência e mapeamento objeto-relacional.
- **Microsoft SQL Server** e driver JDBC da Microsoft para o banco usado pela API.
- **H2** para testes automatizados isolados; esse banco de testes não substitui a validação contra SQL Server.
- **Spring Security**, JWT stateless e **BCrypt** para autenticação e armazenamento de senhas.
- **Springdoc OpenAPI/Swagger UI** para documentação e exploração das rotas.
- **Maven** para dependências, compilação e testes.
- **Docker e Docker Compose** para empacotar e executar a API.
- **Postman** para chamadas e validação manual da API.

### Módulo de triagem

- **C11** e **GCC**, com `Makefile`.
- Fila dinâmica FIFO alocada na heap.
- Bubble sort, selection sort e busca binária.
- Persistência local em arquivo `.txt`.

### Materiais de apoio

- Protótipo de interface e documentação complementar do projeto, conforme os materiais descritos no README.

## Segurança e tratamento de erros

- Cadastro e login são públicos; o login retorna um token JWT.
- As consultas de moradores exigem autenticação; as leituras dos outros recursos são públicas.
- Operações de escrita exigem um token válido. No modelo atual, não há papéis de usuário nem verificação de propriedade do recurso: um morador autenticado não fica limitado aos próprios registros.
- Senhas novas ou atualizadas são armazenadas com BCrypt. Contas antigas com senha em texto puro precisam de atualização manual de hash; a aplicação não altera esses registros automaticamente.
- Há respostas padronizadas para erros de validação e JSON malformado (400), falta ou falha de autenticação (401), acesso negado (403), recurso não encontrado (404), conflito de dados (409) e método HTTP não permitido (405). Falhas inesperadas são registradas no log e retornam uma resposta genérica (500).
- Alguns erros de conversão de parâmetros ou valores de enum inválidos ainda podem cair no handler genérico e responder como erro 500; são pontos possíveis de melhoria.

## Dificuldades encontradas

- Ajustar o mapeamento JPA às tabelas, colunas e valores armazenados no SQL Server, inclusive a conversão de status textuais para enums Java.
- Adaptar consultas e paginação ao dialeto do SQL Server e evitar incompatibilidades entre SQL nativo, ordenação e mapeamento de entidades.
- Configurar a comunicação entre a API em Docker e o SQL Server no host, incluindo endereço, porta, credenciais e variáveis de ambiente.
- Manter separados os testes com H2 e a configuração de execução real com SQL Server, verificando que os testes não representam por si só a validação do ambiente Docker.
- Adicionar autenticação sem expor segredos JWT e tratar a transição de senhas antigas em texto puro para BCrypt sem uma migração automática dos dados.
- Implementar e manter regras de ciclo de vida da ocorrência tanto na API quanto no módulo de triagem, que são componentes separados e não sincronizados atualmente.

## Resumo arquitetural

```text
Postman / consumidor HTTP
          |
          v
API REST Spring Boot
  Controllers -> Services -> Repositories/JPA
                              |
                              v
                       SQL Server

Módulo C de triagem (programa de terminal separado)
          |
          v
     ocorrencias.txt
```

O diagrama representa os componentes existentes no repositório: o módulo C não se comunica com a API nem com o SQL Server.
