# ChamaAqui API

API REST do **ChamaAqui**, plataforma que conecta clientes a prestadores de serviços locais (eletricistas, diaristas, encanadores, etc.). O cliente busca prestadores por categoria, cidade, nota, preço e disponibilidade, consulta o perfil e as avaliações, e envia uma solicitação que chega ao prestador pelo WhatsApp. Depois do serviço concluído, o cliente avalia o prestador.

> Requisitos completos em [`docs/requisitos.pdf`](docs/requisitos.pdf) e modelo de dados em [`docs/ChamaAqui_bd_diagrama.png`](docs/ChamaAqui_bd_diagrama.png). As migrations são a fonte de verdade do banco.

---

## Sumário

1. [Tecnologias](#tecnologias)
2. [Pré-requisitos](#pré-requisitos)
3. [Como rodar](#como-rodar)
4. [Variáveis de ambiente](#variáveis-de-ambiente)
5. [Documentação da API (Swagger)](#documentação-da-api-swagger)
6. [Arquitetura](#arquitetura)
7. [Estrutura de pastas](#estrutura-de-pastas)
8. [Autenticação e autorização](#autenticação-e-autorização)
9. [Endpoints](#endpoints)
10. [Funcionalidades em detalhe](#funcionalidades-em-detalhe)
11. [Padrões da API](#padrões-da-api)
12. [Banco de dados e migrations](#banco-de-dados-e-migrations)
13. [Armazenamento de imagens](#armazenamento-de-imagens)
14. [Testes](#testes)
15. [Escopo do MVP](#escopo-do-mvp)
16. [Convenções de código](#convenções-de-código)
17. [Problemas comuns](#problemas-comuns)

---

## Tecnologias

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.2 (Web MVC, Data JPA, Security, Validation, DevTools) |
| Banco de dados | PostgreSQL 17 (Docker Compose) |
| Migrations | Flyway 12 (`flyway-database-postgresql`) |
| Autenticação | JWT (`com.auth0:java-jwt`) + BCrypt |
| Documentação | Springdoc OpenAPI 3 (Swagger UI) |
| Imagens | Vercel Blob (REST) ou Cloudflare R2 (AWS SDK S3), por adapter |
| Utilitários | Lombok |
| Build | Maven (wrapper `mvnw` / `mvnw.cmd`) |
| Testes | JUnit 5, Mockito, AssertJ, `@WebMvcTest`, `@DataJpaTest` |

## Pré-requisitos

- **JDK 21**
- **Docker** e **Docker Compose** (para o PostgreSQL)
- Maven não é necessário: o projeto usa o wrapper (`./mvnw`).

## Como rodar

```bash
# 1. Suba o PostgreSQL (container chameaqui-postgres, porta 5432)
docker compose up -d

# 2. (Opcional) crie o .env com as variáveis locais
cp .env.example .env

# 3. Rode a API (Linux/macOS)
./mvnw spring-boot:run

# 3. Rode a API (Windows)
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. Na primeira execução, o Flyway cria todas as tabelas e carrega os dados iniciais (perfis, tipos de contato, estados e cidades do IBGE).

Outros comandos úteis:

```bash
./mvnw clean compile                             # compila
./mvnw test                                      # roda os testes (o Postgres precisa estar de pé)
docker compose down -v && docker compose up -d   # recria o banco do zero (APAGA os dados locais)
```

## Variáveis de ambiente

Todas têm valor padrão para desenvolvimento, então a API sobe sem nenhuma configuração. Em desenvolvimento, elas podem ficar num arquivo `.env` na raiz do projeto. Esse arquivo é importado pelo `spring.config.import` e fica fora do git. Variáveis de ambiente do sistema têm prioridade sobre o `.env`.

> Uma variável declarada vazia no `.env` (ex.: `DB_PASSWORD=`) **substitui** o valor padrão. Comente as linhas que não for usar.

### Banco de dados

| Variável | Padrão | Descrição |
|---|---|---|
| `DB_HOST` | `localhost` | Host do PostgreSQL |
| `DB_PORT` | `5432` | Porta |
| `DB_NAME` | `chameaqui` | Nome do banco |
| `DB_USERNAME` | `chameaqui` | Usuário |
| `DB_PASSWORD` | `chameaqui` | Senha |

Os padrões batem com o `docker-compose.yml`.

### JWT

| Variável | Padrão | Descrição |
|---|---|---|
| `JWT_SECRET` | segredo de dev | Chave HMAC dos tokens. **Obrigatório trocar em produção.** |
| `JWT_ACCESS_EXPIRACAO_MINUTOS` | `15` | Validade do access token |
| `JWT_REFRESH_EXPIRACAO_DIAS` | `7` | Validade do refresh token |

### Administrador inicial

| Variável | Padrão | Descrição |
|---|---|---|
| `ADMIN_EMAIL` | vazio | E-mail do administrador |
| `ADMIN_SENHA` | vazio | Senha do administrador |
| `ADMIN_NOME` | `Administrador` | Nome exibido |

Se `ADMIN_EMAIL` e `ADMIN_SENHA` estiverem definidos, o `AdministradorInicialRunner` cria o administrador quando a API sobe, caso o e-mail ainda não exista. Se estiverem vazios, a API só registra um aviso no log. Esse é o único jeito de criar um administrador: o cadastro público aceita apenas CLIENTE e PRESTADOR.

### Imagens

| Variável | Descrição |
|---|---|
| `ARMAZENAMENTO_PROVEDOR` | `vercel-blob` (padrão) ou `r2` |
| `BLOB_READ_WRITE_TOKEN` | Token de leitura e escrita do store Vercel Blob (provedor `vercel-blob`) |
| `R2_ACCOUNT_ID` | ID da conta Cloudflare (provedor `r2`) |
| `R2_ACCESS_KEY` | Access key do token R2 |
| `R2_SECRET_KEY` | Secret key do token R2 |
| `R2_BUCKET` | Nome do bucket |
| `R2_URL_PUBLICA` | URL pública do bucket (ex.: `https://pub-xxxx.r2.dev`) |

Só as variáveis do provedor escolhido são usadas. Sem elas a API sobe normalmente, e só os endpoints de upload respondem **503**.

## Documentação da API (Swagger)

Com a aplicação rodando:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

Todos os endpoints estão documentados com `@Operation`, `@ApiResponses` e `@Schema`, incluindo exemplos, campos obrigatórios e códigos de erro. Para testar rotas protegidas no Swagger:

1. faça login em `POST /auth/login`;
2. copie o `accessToken` da resposta;
3. clique em **Authorize** e cole o token.

## Arquitetura

Monolito Spring Boot em camadas, com o fluxo:

```
Controller  →  UseCase  →  Service  →  Repository
   (HTTP)     (orquestra)   (regras)    (Spring Data JPA)
                  │
                  └── Mapper (model ↔ DTO)
```

| Camada | Pacote | Responsabilidade |
|---|---|---|
| **Controller** | `controller/<dominio>` | Recebe a requisição, valida o corpo (`@Valid`), pega o usuário logado (`@AuthenticationPrincipal`) e chama o usecase. Também concentra a documentação OpenAPI. |
| **UseCase** | `application/<dominio>` | Orquestra o fluxo de um caso de uso: chama services e mappers e controla a transação. Implementa `IUseCase<I, O>`. |
| **Mapper** | `application/<dominio>/mapper` | Converte model ↔ DTO (`paraResponse`, `paraModel`, `atualizarModel`). Só copia e formata campos: trim e texto vazio → `null`. |
| **Service** | `service/<dominio>` | Regras de negócio e validações: unicidade, permissões de dono, transições de status, hash de senha, normalização de contatos. |
| **Repository** | `repository/<dominio>` | Acesso ao banco com Spring Data JPA. Buscas com filtros opcionais usam fragmentos `XxxBuscaRepository` + `XxxBuscaRepositoryImpl` com HQL dinâmico e parâmetros nomeados. |
| **Model** | `model/<dominio>` | Entidades JPA (`XxxModel`), DTOs (`dto/`, sempre `record`) e enums (`enums/`). |
| **Config** | `config/` | Segurança, CORS, OpenAPI, tratamento de erros, armazenamento e inicialização. |

Decisões importantes:

- **Schema só pelo Flyway.** O Hibernate roda com `ddl-auto=validate`: se uma entidade divergir da tabela, a aplicação não sobe.
- **`open-in-view=false`.** Relações LAZY precisam ser carregadas dentro da transação (no usecase ou no service), nunca no controller.
- **`default_batch_fetch_size=50`.** Evita N+1 ao carregar coleções LAZY de várias entidades.

## Estrutura de pastas

```
src/main/java/com/chamaaqui/api/
├── ChamaaquiApiApplication.java
├── common/
│   ├── mapper/          # MapperUtils (textoOpcional, etc.)
│   └── usecase/         # IUseCase<I, O>
├── config/
│   ├── armazenamento/   # configuração do Vercel Blob e do R2
│   ├── cors/
│   ├── exception/       # exceções de negócio + handler/ (GlobalExceptionHandler)
│   ├── inicializacao/   # AdministradorInicialRunner
│   ├── openapi/
│   ├── security/        # SecurityConfig, filtro JWT, TokenService
│   └── user/            # UsuarioAutenticado, UsuarioDetailsService
├── controller/          # auth, avaliacao, categoria, favorito, localizacao,
│                        # moderacao, prestador, solicitacao, tipocontato, usuario
├── application/         # usecases + mappers por domínio
├── service/             # regras de negócio por domínio (+ armazenamento e seus adapters)
├── repository/          # Spring Data JPA por domínio
└── model/               # entidades, dto/ e enums/ por domínio

src/main/resources/
├── application.properties
└── db/migration/        # V1..V28, uma tabela por arquivo

src/test/java/com/chamaaqui/api/   # espelha os pacotes de main
docs/                              # requisitos, diagrama do banco, mapa de permissões
docker-compose.yml                 # PostgreSQL local
```

## Autenticação e autorização

### Fluxo de tokens

```
POST /auth/login  { email, senha }
        │
        ▼
{ accessToken (15 min), refreshToken (7 dias) }
        │
        ├─► Authorization: Bearer <accessToken>  em toda rota protegida
        │
        └─► POST /auth/refresh { refreshToken }  → novo par de tokens
            POST /auth/logout                   → encerra a sessão
```

- **Stateless:** não há sessão no servidor. O `JwtAuthenticationFilter` valida o access token e monta o usuário autenticado a partir dos *claims*, sem consultar o banco.
- **Senhas:** BCrypt.
- **Status da conta:** login e refresh recusam contas `SUSPENSA` ou `EXCLUIDA` com **403**. Um access token já emitido continua válido até expirar (no máximo 15 minutos).

### Perfis

| Perfil | Como é atribuído | O que faz |
|---|---|---|
| `CLIENTE` | Cadastro público | Busca prestadores, envia solicitações, avalia, favorita |
| `PRESTADOR` | Cadastro público | Mantém o perfil profissional, recebe e conclui solicitações |
| `ADMINISTRADOR` | Somente pelo `AdministradorInicialRunner` | Gerencia usuários, categorias e moderação |

As *authorities* do token são compostas assim, no `UsuarioDetailsService`: `ROLE_<perfil>` + ações do perfil + ações `PERMITIR` do usuário, menos as ações `NEGAR`. No MVP, o controle de acesso usa **apenas os perfis (roles)**. As tabelas de ações (`TB_ACAO`, `RL_PERFIL_ACAO`, `RL_USUARIO_ACAO`) já existem para permissões finas no futuro.

### Como o acesso é verificado

O acesso passa por três camadas:

1. **Regras de rota no `SecurityConfig`.** São avaliadas na ordem e a primeira que combinar vale. As rotas exclusivas de um perfil (`/prestadores/me/**`, `/favoritos/**`, `/admin/...`) vêm antes das rotas públicas. Assim, `GET /prestadores/me` não cai na regra pública `/prestadores/*`.
2. **`@PreAuthorize("hasRole('ADMINISTRADOR')")`** nos métodos do `CategoriaController`. Ali, as rotas de escrita usam o mesmo caminho da listagem pública.
3. **Verificação de dono nos services.** O perfil diz *o que* o usuário pode fazer, e o service confere *em qual* recurso. Uma solicitação de outra pessoa responde **404**, para não revelar que existe. Rotas `/me` sempre usam o id que vem do token.

Respostas de segurança:

- **401:** sem token, token inválido ou token expirado.
- **403:** token válido, mas sem o perfil exigido.

Atenção: o filtro JWT valida qualquer token enviado, inclusive em rotas públicas. Um token expirado mandado em `GET /prestadores` gera **401**. O front-end não deve enviar o token nas rotas públicas, ou deve renová-lo antes.

## Endpoints

O mapa completo de permissões está em [`docs/permissoes.md`](docs/permissoes.md). Resumo por domínio:

### Autenticação — `/auth`
| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/auth/cadastro` | Público | Cadastra um CLIENTE ou PRESTADOR (exige aceite dos termos) |
| POST | `/auth/login` | Público | Autentica e devolve access + refresh token |
| POST | `/auth/refresh` | Público | Troca o refresh token por um novo par |
| POST | `/auth/logout` | Autenticado | Encerra a sessão |

### Minha conta — `/usuarios/me`
| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/usuarios/me` | Autenticado | Dados do usuário logado |
| PUT | `/usuarios/me` | Autenticado | Atualiza nome, e-mail e telefone |
| PATCH | `/usuarios/me/senha` | Autenticado | Troca a senha (exige a senha atual) |
| PUT | `/usuarios/me/foto` | Autenticado | Envia ou substitui a foto (multipart) |
| DELETE | `/usuarios/me/foto` | Autenticado | Remove a foto |
| DELETE | `/usuarios/me` | Autenticado | Exclui a conta (status `EXCLUIDA`) |

### Catálogos públicos
| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/categorias` | Público | Lista as categorias ativas |
| GET | `/categorias/{id}` | Público | Consulta uma categoria |
| GET | `/estados` | Público | Lista os estados (IBGE) |
| GET | `/estados/{sigla}/cidades` | Público | Lista as cidades de um estado |
| GET | `/tipos-contato` | Público | Lista os tipos de contato (WhatsApp, telefone, etc.) |

### Prestadores — `/prestadores`
| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/prestadores` | Público | Busca com filtros e ordenação (paginada) |
| GET | `/prestadores/{id}` | Público | Perfil público do prestador |
| GET | `/prestadores/{id}/avaliacoes` | Público | Avaliações do prestador (paginada) |
| GET | `/prestadores/me` | PRESTADOR | O próprio perfil profissional |
| PUT | `/prestadores/me` | PRESTADOR | Cria ou atualiza o perfil: descrição, categorias, serviços, região de atuação, contatos e disponibilidade |
| POST | `/prestadores/me/fotos` | PRESTADOR | Adiciona uma foto ao portfólio (multipart) |
| DELETE | `/prestadores/me/fotos/{fotoId}` | PRESTADOR | Remove uma foto do portfólio |

### Solicitações — `/solicitacoes`
| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/solicitacoes` | CLIENTE | Cria uma solicitação e devolve o link do WhatsApp do prestador |
| GET | `/solicitacoes/enviadas` | CLIENTE | Solicitações enviadas pelo cliente |
| PATCH | `/solicitacoes/{id}/cancelar` | CLIENTE | Cancela uma solicitação própria |
| GET | `/solicitacoes/recebidas` | PRESTADOR | Solicitações recebidas pelo prestador |
| PATCH | `/solicitacoes/{id}/concluir` | PRESTADOR | Marca uma solicitação recebida como concluída |
| GET | `/solicitacoes/{id}` | Autenticado (participante) | Detalhe; apenas o cliente ou o prestador da solicitação |

### Avaliações e favoritos
| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/avaliacoes` | CLIENTE | Avalia uma solicitação concluída |
| GET | `/favoritos` | CLIENTE | Lista os prestadores favoritos |
| GET | `/favoritos/ids` | CLIENTE | Ids dos prestadores favoritos (para marcar na busca e no perfil) |
| PUT | `/favoritos/{prestadorId}` | CLIENTE | Favorita um prestador (idempotente) |
| DELETE | `/favoritos/{prestadorId}` | CLIENTE | Remove dos favoritos |

### Administração
| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/admin/usuarios` | ADMINISTRADOR | Busca usuários (paginada, com filtros) |
| GET | `/admin/usuarios/{id}` | ADMINISTRADOR | Detalhe de um usuário |
| PATCH | `/admin/usuarios/{id}/suspender` | ADMINISTRADOR | Suspende a conta |
| PATCH | `/admin/usuarios/{id}/reativar` | ADMINISTRADOR | Reativa a conta |
| GET | `/admin/categorias` | ADMINISTRADOR | Lista todas as categorias, inclusive inativas |
| POST | `/categorias` | ADMINISTRADOR | Cria uma categoria |
| PUT | `/categorias/{id}` | ADMINISTRADOR | Edita uma categoria |
| PATCH | `/categorias/{id}/desativar` | ADMINISTRADOR | Desativa uma categoria |
| PATCH | `/categorias/{id}/ativar` | ADMINISTRADOR | Reativa uma categoria |
| PATCH | `/admin/avaliacoes/{id}/remover` | ADMINISTRADOR | Oculta uma avaliação (com motivo) |
| PATCH | `/admin/avaliacoes/{id}/restaurar` | ADMINISTRADOR | Restaura uma avaliação |
| PATCH | `/admin/prestadores/{id}/remover` | ADMINISTRADOR | Oculta o perfil de um prestador (com motivo) |
| PATCH | `/admin/prestadores/{id}/restaurar` | ADMINISTRADOR | Restaura o perfil |
| GET | `/admin/moderacoes` | ADMINISTRADOR | Histórico de moderações (paginado) |

## Funcionalidades em detalhe

### Cadastro
O cadastro recebe `nome`, `email`, `senha` (8 a 72 caracteres), `telefone` (opcional), `tipoPerfil` (`CLIENTE` ou `PRESTADOR`) e `aceiteTermos` (precisa ser `true`). Um e-mail repetido responde **409**.

### Perfil do prestador
O `PUT /prestadores/me` substitui o perfil inteiro de uma vez:

- **Descrição** e dados profissionais
- **Categorias** (somente categorias ativas)
- **Serviços** com preço
- **Região de atuação:** lista de cidades (não há bairro)
- **Contatos:** tipo + valor, normalizados no service (ex.: telefone/WhatsApp só com dígitos)
- **Disponibilidade:** lista de `{ dia, horaInicio, horaFim }` (`dia` de `SEGUNDA` a `DOMINGO`, horários `HH:mm`)

### Busca de prestadores (`GET /prestadores`)
Todos os filtros são opcionais e podem ser combinados:

| Parâmetro | Descrição |
|---|---|
| `termo` | Texto livre: nome profissional, título dos serviços ou nome da categoria |
| `categoriaId` | Categoria |
| `cidadeId` | Cidade da região de atuação |
| `latitude`, `longitude`, `distanciaMaximaKm` | Raio a partir de um ponto |
| `notaMinima` | Nota média mínima |
| `precoMaximo` | Preço máximo de serviço |
| `dia`, `horario` | Disponível naquele dia (e horário) |
| `ordenacao` | `AVALIACAO`, `PRECO`, `DISTANCIA` ou `NOME` |
| `page`, `size` | Paginação (máximo 100 por página) |

Prestadores removidos pela moderação ou com conta inativa não aparecem.

### Solicitações e WhatsApp
1. O cliente faz `POST /solicitacoes` com o prestador e a descrição do serviço.
2. A solicitação é salva com status `SOLICITADA`.
3. A resposta traz `linkWhatsapp`: um link `https://wa.me/55<número>?text=...` com uma mensagem padrão mais a descrição escrita pelo cliente. O front abre esse link para enviar a mensagem. Se o prestador não tiver WhatsApp cadastrado, o campo vem `null`.
4. O prestador marca a solicitação como `CONCLUIDA`, ou o cliente a marca como `CANCELADA`.

```
SOLICITADA ──(prestador conclui)──► CONCLUIDA ──► pode ser avaliada
     │
     └──────(cliente cancela)─────► CANCELADA
```

### Avaliações
Só o cliente da solicitação pode avaliar, só uma vez, e só depois de `CONCLUIDA`. A nota média do prestador é usada na busca e na ordenação. Avaliações removidas pela moderação deixam de aparecer e de contar na média.

### Moderação
O administrador pode remover e restaurar **avaliações** e **perfis de prestador** informando um motivo, e suspender ou reativar **usuários**. Toda ação fica registrada em `TB_MODERACAO`: alvo, ação, motivo, administrador e data. O histórico pode ser consultado em `GET /admin/moderacoes`.

### Favoritos
O cliente pode favoritar e desfavoritar prestadores. O `PUT` é idempotente: favoritar duas vezes não gera erro.

## Padrões da API

### Paginação
As listagens recebem `page`, `size` e `sort`. O tamanho máximo de página é **100**. A resposta tem este formato:

```json
{
  "content": [ ... ],
  "page": { "size": 20, "number": 0, "totalElements": 42, "totalPages": 3 }
}
```

### Formato de erro
Todos os erros, inclusive os de segurança, saem pelo `GlobalExceptionHandler` com o mesmo formato:

```json
{
  "code": 400,
  "status": "Bad Request",
  "message": "Campo(s) inválido(s).",
  "details": [
    { "field": "email", "message": "E-mail inválido." }
  ]
}
```

| Código | Quando |
|---|---|
| 400 | Corpo inválido (`details` lista os campos) ou regra de negócio violada |
| 401 | Não autenticado, credenciais inválidas, token inválido ou expirado |
| 403 | Sem o perfil exigido ou conta suspensa/excluída |
| 404 | Recurso inexistente ou de outro usuário |
| 409 | Recurso já existente (ex.: e-mail cadastrado) |
| 503 | Armazenamento de imagens não configurado |

### CORS
Configurado em `config/cors`.

## Banco de dados e migrations

O schema é criado e versionado **somente pelo Flyway**, em `src/main/resources/db/migration`, com uma tabela por arquivo:

| Versão | Conteúdo |
|---|---|
| V1–V3 | Tipos de contato, estados, cidades |
| V4–V5 | Usuário e token de recuperação de senha |
| V6–V10 | Perfis, ações e seus relacionamentos |
| V11–V18 | Prestador, categorias, serviços, região de atuação, contatos, fotos, disponibilidade |
| V19–V24 | Favoritos, solicitações, notificações, mensagens, avaliações, moderação |
| V25–V28 | Dados iniciais: perfis, categorias, estados e cidades (IBGE) |

Convenções:

- **Nome do arquivo:** `V<n>__<tabela>_<create|update|delete>.sql`, com dois underscores.
- **Nunca edite uma migration já aplicada.** Toda mudança vira uma nova versão.
- **Prefixos:** `TB_` (tabela), `RL_` (relacionamento), `PK_`, `FK_`, `UK_`, `CK_`, `IDX_`, com identificadores em MAIÚSCULAS.
- **Chaves:** PK `UUID DEFAULT gen_random_uuid()` e um índice para cada FK.
- **Enums:** sem `CREATE TYPE ... AS ENUM`. Usa-se `VARCHAR(20)` + `CHECK` e um enum Java correspondente.

## Armazenamento de imagens

Fotos de usuário e de portfólio vão para um provedor de armazenamento externo. O `ArmazenamentoImagemService` valida a imagem e gera o caminho do arquivo. O envio e a remoção ficam com um adapter (`service/armazenamento/adapter`) que implementa `ArmazenamentoAdapter`:

| Provedor | `ARMAZENAMENTO_PROVEDOR` | Adapter | Acesso |
|---|---|---|---|
| Vercel Blob | `vercel-blob` (padrão) | `VercelBlobArmazenamentoAdapter` | API REST do Vercel Blob via `RestClient` |
| Cloudflare R2 | `r2` | `R2ArmazenamentoAdapter` | API compatível com S3 (AWS SDK v2) |

Só o adapter do provedor escolhido é criado (`@ConditionalOnProperty`). Para trocar de provedor, mude a variável e reinicie a API. Para adicionar outro provedor, crie uma nova implementação de `ArmazenamentoAdapter` com o seu valor de `api.armazenamento.provedor`.

- **Formatos aceitos:** JPEG, PNG e WebP. O tipo é detectado pelo **conteúdo** do arquivo, não pela extensão.
- **Tamanho máximo:** 5 MB por arquivo.
- **No banco:** a URL pública fica salva; ao remover ou substituir uma foto, o arquivo antigo é apagado do provedor. URLs de outro provedor (ex.: fotos enviadas antes de uma troca) são ignoradas na remoção.

Para configurar o **Vercel Blob**:

1. no painel da Vercel, crie um store em **Storage → Create → Blob**;
2. copie o `BLOB_READ_WRITE_TOKEN` do store (aba **.env.local** ou **Settings**);
3. preencha `BLOB_READ_WRITE_TOKEN` no `.env`.

Para configurar o **Cloudflare R2**:

1. crie um bucket no R2 e habilite o acesso público (domínio `r2.dev` ou domínio próprio);
2. gere um token de API R2 com permissão de leitura e escrita no bucket;
3. preencha `ARMAZENAMENTO_PROVEDOR=r2` e as variáveis `R2_*` no `.env`.

## Testes

```bash
docker compose up -d   # os testes de repositório e o contextLoads usam o Postgres
./mvnw test
```

| Tipo | Ferramenta | O que cobre |
|---|---|---|
| Controller | `@WebMvcTest` + `MockMvc` | Status HTTP, validação, segurança (401/403) e JSON |
| UseCase | JUnit + Mockito | Orquestração entre services e mappers |
| Service | JUnit + Mockito | Regras de negócio e validações |
| Mapper | JUnit | Conversões model ↔ DTO |
| Repository | `@DataJpaTest` (`replace = NONE`) | Consultas reais no Postgres, com rollback por teste |

Os testes ficam em `src/test/java`, espelhando os pacotes de `main`.

## Escopo do MVP

**Implementado:** cadastro e login com JWT; gestão da conta e da foto; perfil completo do prestador (categorias, serviços, região, contatos, fotos e disponibilidade); busca com filtros; solicitações com envio pelo WhatsApp; avaliações; favoritos; gestão de categorias; gestão de usuários; moderação com histórico.

**Fora do MVP (próxima versão):**

- Recuperação de senha por e-mail (RF03). A tabela `TB_TOKEN_RECUPERACAO_SENHA` já existe.
- Chat interno e notificações. As tabelas `TB_MENSAGEM` e `TB_NOTIFICACAO` já existem.
- Dashboard e relatórios, destaques e mapa.
- Permissões finas por ação. Hoje o controle de acesso usa só os perfis.

## Convenções de código

- **Nomes:** em português e descritivos. Indentação de 4 espaços.
- **Entidades:** `XxxModel` com `@Getter @Setter @NoArgsConstructor` (nunca `@Data`). `@Table` e `@Column` ficam explícitos e em MAIÚSCULAS, e todas as relações são `LAZY`.
- **DTOs:** são `record`s sem lógica, documentados com `@Schema`.
- **Usecases:** implementam `IUseCase<I, O>`. O usecase orquestra, o service decide.
- **Mappers:** a conversão model ↔ DTO fica só nos mappers.
- **Documentação:** todo endpoint novo precisa de documentação Springdoc (`@Tag`, `@Operation`, `@ApiResponses`).
- **Testes:** toda funcionalidade nova tem testes de controller, usecase e service.
- **Compilação:** depois de qualquer alteração, rode `./mvnw clean compile`.

## Problemas comuns

| Sintoma | Causa / solução |
|---|---|
| `Connection refused` ao subir ou testar | O Postgres não está rodando. Execute `docker compose up -d`. |
| `more than one migration with version X` | Sobrou uma migration antiga em `target/`. Rode `./mvnw clean`. |
| `Schema-validation: missing column ...` | A entidade diverge da migration. Crie uma nova migration; nunca edite uma aplicada. |
| `LazyInitializationException` | Uma relação LAZY foi acessada fora da transação. Carregue os dados no usecase ou no service. |
| Upload responde 503 | Faltam as variáveis do provedor escolhido (`BLOB_READ_WRITE_TOKEN` ou `R2_*`). |
| 401 em rota pública | O cliente enviou um token expirado. Não envie o token ou renove-o antes. |
| Variável ignorada mesmo definida no `.env` | Existe uma variável de ambiente do sistema com o mesmo nome, e ela tem prioridade. |
