# Relatório de alterações — pagamentos e estrutura comercial

**Data:** 27/11/2026  
**Base:** implementação do fluxo de múltiplas tentativas de pagamento e complementação da estrutura comercial descrita em `src/uml/mosquetao.puml`.

---

## 1. Objetivo

- Corrigir os relacionamentos abstratos de `Pagamento` e `Componente`.
- Implementar `Pedido 1 -> 0..* Pagamento` (múltiplas tentativas).
- Completar as entidades, serviços e recursos que faltavam para o fluxo comercial.
- Manter o padrão do projeto: `XService`/`XServiceImpl`, `XRepository`, `XMapper`, `XDTO`/`XResponseDTO`, `XResource`, nomes e mensagens em português.

---

## 2. Alterações implementadas

### 2.1 Modelo de domínio

| Arquivo | Alteração |
|---|---|
| `model/Pagamento.java` | Passou a estender `DefaultEntity`, recebeu `@Inheritance(JOINED)` e o vínculo `@ManyToOne` com `Pedido`. |
| `model/Pedido.java` | Passou a estender `DefaultEntity`; ganhou `usuario`, `endereco`, `itens`, `pagamentos`, métodos de consistência e `recalcularTotais()`. |
| `model/Usuario.java` | Passou a estender `DefaultEntity`; ganhou `perfis` (`@ElementCollection`) e `enderecos`. |
| `model/Cartao.java` | **Novo.** Subclasse de `Pagamento` com `marca` e `qtdParcelas`. |
| `model/ItemPedido.java` | **Novo.** Liga `Pedido` e `Mosquetao`, com `quantidade`, `precoUnit` e `getSubtotal()`. |
| `model/Endereco.java` | **Novo.** Endereço vinculado a `Usuario`. |
| `model/Boleto.java` / `model/Pix.java` | Ajustados ao novo `Pagamento`. |

### 2.2 Regras de negócio

- Toda tentativa nova de pagamento começa como `PENDENTE`.
- O cliente não define o status: `statusPg` foi removido dos DTOs de entrada.
- Só pode existir **um pagamento `APROVADO` por pedido**.
- Ao aprovar um pagamento, os demais `PENDENTE` do mesmo pedido viram `VENCIDO`.
- Pagamento `APROVADO` não pode ser alterado nem removido.
- Código do pagamento é único; quando não informado, é gerado com `UUID`.
- Pedido exige usuário, endereço, ao menos um item e que o endereço pertença ao usuário.
- Totais do pedido são recalculados no serviço a partir dos itens e do frete/percentual.

### 2.3 DTOs e mappers

- **Novos:** `CartaoDTO`, `CartaoResponseDTO`, `EnderecoDTO`, `EnderecoResponseDTO`, `ItemPedidoDTO`, `ItemPedidoResponseDTO`, `PagamentoResponseDTO`.
- **Novos mappers:** `CartaoMapper`, `EnderecoMapper`, `ItemPedidoMapper`, `PagamentoMapper`.
- **Atualizados:** `PedidoDTO`, `PedidoResponseDTO`, `UsuarioDTO`, `UsuarioResponseDTO`, `BoletoDTO`, `BoletoResponseDTO`, `PixDTO`, `PixResponseDTO` e seus mappers.
- `PedidoResponseDTO` agora devolve listas de itens e pagamentos, em vez de campos únicos de pagamento.

### 2.4 Repositórios

- **Novos:** `PagamentoRepository`, `CartaoRepository`, `ItemPedidoRepository`, `EnderecoRepository`.
- **Atualizados:** `PedidoRepository`, `UsuarioRepository`, `BoletoRepository`, `PixRepository`.
- `PedidoRepository` foi corrigido: as consultas antigas usavam campos inexistentes (`codigoPg`, `valor`, `data`, `statusPg`) e `upper()` em números/datas/enums.

### 2.5 Serviços

- **Novos:** `PagamentoService`/`PagamentoServiceImpl`, `CartaoService`/`CartaoServiceImpl`, `PixService`/`PixServiceImpl`, `EnderecoService`/`EnderecoServiceImpl`, `ItemPedidoService`/`ItemPedidoServiceImpl`.
- **Atualizados:** `PedidoService`/`PedidoServiceImpl`, `UsuarioService`/`UsuarioServiceImpl`, `BoletoService`/`BoletoServiceImpl`.
- `PagamentoService` expõe:
  - `registrarTentativa(Long pedidoId, T pagamento)`
  - `listarPorPedido`
  - `buscarPorId`
  - `atualizarStatus`

### 2.6 Recursos e endpoints

| Recurso | Endpoints principais |
|---|---|
| `PagamentoResource` | `GET /pagamento`, `/{id}`, `/pedido/{pedidoId}`, `/status`, `/codigo`, `/valor`, `/data`; `POST /pedido/{pedidoId}/boleto\|pix\|cartao`; `PATCH /{id}/status?statusPg=...` |
| `PedidoResource` | CRUD em `/pedido` e buscas por código, totais, frete, usuário e endereço |
| `UsuarioResource` | CRUD em `/usuario` e buscas por login, nome, CPF, e-mail e perfil |
| `EnderecoResource` | CRUD em `/endereco` e busca por usuário |
| `ItemPedidoResource` | CRUD em `/itempedido` e busca por pedido |
| `BoletoResource` | CRUD em `/boleto` e buscas por código, código de barras, valor, data, status e pedido |
| `PixResource` | CRUD em `/pix` e buscas por chave, status e pedido |
| `CartaoResource` | CRUD em `/cartao` e buscas por marca, parcelas, status e pedido |

### 2.7 UML

`src/uml/mosquetao.puml` foi atualizado:

- `Pedido "1" *--> "0..*" Pagamento`
- `Pagamento` agora tem `statusPg : StatusPagamento` (o campo `motivoReecuso`, que não existia no código, foi removido)
- Cardinalidades de `Marca`, `Norma`, `Material`, `Modalidade` e `Fornecedor` corrigidas para `* -> 1`

### 2.8 Testes adicionados

- `src/test/java/org/acme/service/PagamentoServiceImplTest.java` — 9 testes.
- `src/test/java/org/acme/resource/PagamentoResourceTest.java` — 5 testes.

Cobrem: tentativa pendente, geração de código, pedido inexistente, pedido já aprovado, código duplicado, aprovação com vencimento dos demais, imutabilidade de aprovado, listagem por pedido, mapeamento dos endpoints e propagação de falhas.

---

## 3. Arquivos criados

**Modelo**
- `src/main/java/org/acme/model/Cartao.java`
- `src/main/java/org/acme/model/ItemPedido.java`
- `src/main/java/org/acme/model/Endereco.java`

**DTOs**
- `CartaoDTO.java`, `CartaoResponseDTO.java`
- `EnderecoDTO.java`, `EnderecoResponseDTO.java`
- `ItemPedidoDTO.java`, `ItemPedidoResponseDTO.java`
- `PagamentoResponseDTO.java`

**Mappers**
- `CartaoMapper.java`, `EnderecoMapper.java`, `ItemPedidoMapper.java`, `PagamentoMapper.java`

**Repositórios**
- `PagamentoRepository.java`, `CartaoRepository.java`, `ItemPedidoRepository.java`, `EnderecoRepository.java`

**Serviços**
- `PagamentoService.java`, `PagamentoServiceImpl.java`
- `CartaoService.java`, `CartaoServiceImpl.java`
- `PixService.java`, `PixServiceImpl.java`
- `EnderecoService.java`, `EnderecoServiceImpl.java`
- `ItemPedidoService.java`, `ItemPedidoServiceImpl.java`

**Recursos**
- `PagamentoResource.java`, `CartaoResource.java`, `PixResource.java`, `EnderecoResource.java`, `ItemPedidoResource.java`

**Testes**
- `PagamentoServiceImplTest.java`, `PagamentoResourceTest.java`

---

## 4. Arquivos alterados

- **Modelo:** `Pagamento.java`, `Pedido.java`, `Usuario.java`, `Boleto.java`, `Pix.java`
- **DTOs:** `PedidoDTO.java`, `PedidoResponseDTO.java`, `UsuarioDTO.java`, `UsuarioResponseDTO.java`, `BoletoDTO.java`, `BoletoResponseDTO.java`, `PixDTO.java`, `PixResponseDTO.java`
- **Mappers:** `PedidoMapper.java`, `UsuarioMapper.java`, `BoletoMapper.java`, `PixMapper.java`
- **Repositórios:** `PedidoRepository.java`, `UsuarioRepository.java`, `BoletoRepository.java`, `PixRepository.java`
- **Serviços:** `PedidoService.java`, `PedidoServiceImpl.java`, `UsuarioService.java`, `UsuarioServiceImpl.java`, `BoletoService.java`, `BoletoServiceImpl.java`
- **Recursos:** `PedidoResource.java`, `UsuarioResource.java`, `BoletoResource.java`
- **UML:** `src/uml/mosquetao.puml`

---

## 5. Verificação executada

| Comando | Resultado |
|---|---|
| `./mvnw -DskipTests package` | **Passou.** A fase de augment do Quarkus validou o mapeamento das entidades e a injeção dos beans. |
| `./mvnw test` | **99 testes: 97 passaram, 2 falharam.** |

### Falhas encontradas

As duas falhas estão em `MosquetaoServiceImplTest` e são **pré-existentes**, não relacionadas às alterações de pagamento:

- `shouldDelegateQueriesToRepository`
- `shouldThrowNotFoundWhenFilteringByNullRelatedEntityId`

**Causa:** o `FakeMosquetaoRepository` estende `MosquetaoRepository` e sobrescreve apenas `list(...)`. Os métodos de produção usam `find(...).list()`, e `find(...)` é um método default do Panache que exige o bytecode gerado pelo Quarkus. Em teste unitário puro, ele lança `IllegalStateException: This method is normally automatically overridden in subclasses`.

**Confirmação:** as mesmas falhas foram reproduzidas em uma worktree limpa no `HEAD` (`c99d640`), sem nenhuma das alterações deste trabalho.

---

## 6. Próximas alterações pendentes

### Prioridade alta

1. **Corrigir os testes pré-existentes de `MosquetaoServiceImplTest`**
   - Opção A: trocar o fake por uma interface pura de repositório.
   - Opção B: sobrescrever os métodos de consulta usados no fake, sem depender de `find(...)`.
   - Ajustar também as asserções antigas (`lastQuery == "formato"`, `lastParams[0] == 1`), que não correspondem às consultas atuais do repositório.
   - Adicionar validação de `null` nos métodos de busca por ID do `MosquetaoServiceImpl`, caso a regra desejada seja `NotFoundException`.

2. **Completar os testes dos novos serviços e recursos**
   - `PedidoServiceImpl`: criação, atualização, exclusão, endereço de outro usuário, item inexistente.
   - `ItemPedidoServiceImpl`: criação, atualização, exclusão e recálculo dos totais.
   - `EnderecoServiceImpl`: vínculo com usuário e bloqueio de exclusão com pedidos.
   - `CartaoService`, `PixService` e `BoletoService`: atualização, exclusão e bloqueio de pagamento aprovado.
   - Testes de recurso para `Pedido`, `Usuario`, `Endereco`, `ItemPedido`, `Cartao`, `Pix` e `Boleto`.

3. **Validar unicidade antes de chegar ao banco**
   - `Usuario`: `login`, `cpf` e `email`.
   - `Pedido`: `codigoPed`.
   - `Pagamento`: `codigoPg` (já validado no fluxo de tentativa).
   - Retornar `BusinessValidationException` com `409` e `ViolationDetail`, em vez de deixar estourar uma `PersistenceException` genérica.

### Prioridade média

4. **Definir a matriz de transições de status do pagamento**
   - Hoje qualquer status pode ir para qualquer outro, exceto a partir de `APROVADO`.
   - Definir explicitamente, por exemplo: `PENDENTE -> APROVADO|NEGADO|VENCIDO`, `NEGADO -> PENDENTE`, etc.

5. **Tratar concorrência na aprovação**
   - Duas requisições simultâneas podem aprovar pagamentos diferentes do mesmo pedido.
   - Avaliar `@Version` em `Pagamento`/`Pedido`, lock pessimista ou constraint no banco.

6. **Revisar o carregamento `EAGER`**
   - `Pedido.itens`, `Pedido.pagamentos` e `Usuario.enderecos` estão `EAGER` para evitar `LazyInitializationException` no mapeamento fora da transação.
   - Para produção, preferir `fetch join`, projeções ou mapeamento dentro do serviço transacional.

7. **Adicionar dados de exemplo em `import.sql`**
   - Usuário, endereço e pedido de exemplo para facilitar o teste manual em dev.
   - Cuidado com as constraints `unique` e com a ordem de inserção.

8. **Teste de integração com PostgreSQL**
   - Um `@QuarkusTest` cobrindo criação de pedido, tentativa de pagamento e aprovação, validando o schema real e o `import.sql`.

### Prioridade baixa / qualidade

9. **Revisar segurança**
   - Senha está armazenada em texto puro.
   - `UsuarioResponseDTO` não devolve a senha, mas o fluxo de autenticação ainda não existe.
   - Avaliar hash de senha e endpoints de login.

10. **Padronizar rotas legadas**
    - Os recursos novos usam rotas simples (`/boleto/codigo`).
    - Recursos antigos ainda usam prefixo duplicado (`/marca/marca/nome`).
    - Padronizar é desejável, mas é uma mudança quebra-compatibilidade.

11. **Documentação OpenAPI**
    - Adicionar anotações descritivas nos endpoints de pagamento e nos novos CRUDs.

---

## 7. Observações finais

- O fluxo de pagamento foi implementado conforme a decisão de múltiplas tentativas: `Pedido 1 -> 0..* Pagamento`.
- As regras de negócio ficaram nos serviços; no modelo ficaram apenas os helpers de consistência bidirecional.
- O build de empacotamento passou; a única pendência de build são os dois testes antigos de `Mosquetao`, documentados acima.
- Nenhuma migração de banco foi criada porque o projeto usa `drop-and-create` em dev/test.
