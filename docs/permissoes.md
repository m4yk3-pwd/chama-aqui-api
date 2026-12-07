# Mapa dos Endpoints

Este documento apresenta os endpoints disponíveis na API, organizados de acordo com o nível de acesso e as permissões necessárias.

## 1. Público

Endpoints acessíveis sem autenticação.

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/auth/cadastro` | Cadastro de usuário |
| POST | `/auth/login` | Autenticação |
| POST | `/auth/refresh` | Renovação do token |
| GET | `/categorias` | Listar categorias |
| GET | `/categorias/{id}` | Consultar categoria |
| GET | `/estados` | Listar estados |
| GET | `/estados/{sigla}/cidades` | Listar cidades de um estado |
| GET | `/tipos-contato` | Listar tipos de contato |
| GET | `/prestadores` | Buscar prestadores |
| GET | `/prestadores/{id}` | Consultar prestador |
| GET | `/prestadores/{id}/avaliacoes` | Consultar avaliações de um prestador |
| GET | `/v3/api-docs` | Documentação OpenAPI |

**Observação:** A interface Swagger também está disponível para consulta da documentação da API.

## 2. Qualquer usuário autenticado

Endpoints acessíveis a qualquer usuário com sessão autenticada.

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/auth/logout` | Encerrar sessão |
| GET | `/usuarios/me` | Consultar os próprios dados |
| PUT/PATCH | `/usuarios/me` | Editar os próprios dados |
| PATCH | `/usuarios/me/senha` | Trocar senha |
| POST | `/usuarios/me/foto` | Enviar foto de perfil |
| DELETE | `/usuarios/me/foto` | Remover foto de perfil |
| DELETE | `/usuarios/me` | Excluir a própria conta |
| GET | `/solicitacoes/{id}` | Consultar uma solicitação |

**Regra de autorização:** Para consultar uma solicitação, o usuário autenticado precisa ser o cliente ou o prestador vinculado a ela. Essa validação é realizada pelo service.

## 3. Cliente (`CLIENTE`)

Endpoints exclusivos de usuários com perfil de cliente.

### Solicitações

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/solicitacoes` | Criar solicitação |
| GET | `/solicitacoes/enviadas` | Listar solicitações enviadas |
| PATCH | `/solicitacoes/{id}/cancelar` | Cancelar solicitação |

### Avaliações

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/avaliacoes` | Criar avaliação |

### Favoritos

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/favoritos` | Listar prestadores favoritos |
| GET | `/favoritos/ids` | Listar ids dos prestadores favoritos |
| PUT | `/favoritos/{prestadorId}` | Adicionar prestador aos favoritos |
| DELETE | `/favoritos/{prestadorId}` | Remover prestador dos favoritos |

## 4. Prestador (`PRESTADOR`)

Endpoints exclusivos de usuários com perfil de prestador.

### Perfil do prestador

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/prestadores/me` | Consultar próprio perfil |
| PUT | `/prestadores/me` | Atualizar próprio perfil |

### Fotos

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/prestadores/me/fotos` | Adicionar foto ao perfil |
| DELETE | `/prestadores/me/fotos/{fotoId}` | Remover foto do perfil |

### Solicitações recebidas

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/solicitacoes/recebidas` | Listar solicitações recebidas |
| PATCH | `/solicitacoes/{id}/concluir` | Concluir solicitação |

## 5. Administrador (`ADMINISTRADOR`)

Endpoints exclusivos de usuários com perfil de administrador.

### Gerenciamento de usuários

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/admin/usuarios/**` | Buscar e consultar usuários |
| PATCH | `/admin/usuarios/{id}/suspender` | Suspender conta |
| PATCH | `/admin/usuarios/{id}/reativar` | Reativar conta |

### Moderação de avaliações

| Método | Endpoint | Descrição |
|---|---|---|
| PATCH | `/admin/avaliacoes/{id}/remover` | Remover avaliação |
| PATCH | `/admin/avaliacoes/{id}/restaurar` | Restaurar avaliação |

### Moderação de prestadores

| Método | Endpoint | Descrição |
|---|---|---|
| PATCH | `/admin/prestadores/{id}/remover` | Remover prestador |
| PATCH | `/admin/prestadores/{id}/restaurar` | Restaurar prestador |
| GET | `/admin/moderacoes` | Consultar moderações |

### Gerenciamento de categorias

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/admin/categorias` | Listar categorias |
| POST | `/categorias` | Criar categoria |
| PUT | `/categorias/{id}` | Atualizar categoria |
| PATCH | `/categorias/{id}/ativar` | Ativar categoria |
| PATCH | `/categorias/{id}/desativar` | Desativar categoria |

**Observação:** O controle de acesso administrativo é realizado por meio de `@PreAuthorize`.

---

## Resumo dos níveis de acesso

| Perfil | Permissões |
|---|---|
| Público | Cadastro, autenticação, consultas públicas e documentação |
| Autenticado | Gerenciamento da própria conta e consulta autorizada de solicitações |
| CLIENTE | Criação e gerenciamento de solicitações, avaliações e favoritos |
| PRESTADOR | Gerenciamento do perfil, fotos e solicitações recebidas |
| ADMINISTRADOR | Gerenciamento de usuários, moderação e categorias |