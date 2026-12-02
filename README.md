# AmigoDaVizinhança

Plataforma comunitária para registro, triagem e acompanhamento da resolução de problemas urbanos na vizinhança (iluminação pública, pavimentação e descarte irregular de resíduos) junto à Associação de Moradores.

## Arquitetura do Repositório

- `backend-api/` — API RESTful desenvolvida em Java com Spring Boot e integração com SQL Server.
- `database/` — Modelagem conceitual/lógica, dicionário de dados e scripts DDL, DML e rotinas de automação (SQL Server).
- `triage-queue-c/` — Módulo de processamento de fila de atendimento (FIFO), ordenação e busca binária implementado em C.
- `prototype-ihm/` — Protótipo navegável (Figma), análise de heurísticas de Nielsen e relatórios de testes com usuários.
- `docs/` — Documento de Arquitetura de Software, levantamento de requisitos e entregáveis consolidados.

## Equipe de Desenvolvimento

- Arthur Souza da Silva
- Cleverson Rafael
- Giovanni Victor
- Huallyson Felipe Francisco de Souza Assis
- João Paulo Roberto Barbosa de Lima
- Mateus Rafael Padilha
- Rafael Alves de Santana

## Segurança da API

- Cadastro e login de moradores são públicos. O login retorna um token JWT.
- As consultas de moradores exigem autenticação; leituras dos outros recursos são públicas.
- Operações de escrita exigem `Authorization: Bearer <token>`.
- Senhas cadastradas/atualizadas são armazenadas com BCrypt.

Para executar pelo Docker, gere uma chave local de pelo menos 32 bytes e adicione o resultado ao `.env` da raiz como `JWT_SECRET=<chave>`. No PowerShell:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Não publique nem versione o valor gerado. O `docker-compose.yml` exige essa variável e a aplicação não inicia com uma chave ausente ou curta. A validade padrão dos tokens é de 3600 segundos; pode ser configurada com `JWT_EXPIRATION_SECONDS`.

Contas antigas cuja coluna `senha` ainda contém texto puro não autenticam com BCrypt. Redefina essas senhas manualmente no SQL Server usando hashes BCrypt gerados localmente; a aplicação não migra nem altera os registros existentes automaticamente.