# AGENTS.md

Guia para agentes que trabalham neste repositório. Aplique-o junto com as instruções da skill
`resposta-eficiente-com-qualidade`, instalada em
`.opencode/skills/resposta-eficiente-com-qualidade/SKILL.md` (método resumido na última seção).

## Visão geral

API REST de e-commerce de materiais de montanhismo (mosquetões e afins), construída com:

- Java 25 e Quarkus 3.40 (`quarkus-bom`)
- Quarkus REST + Jackson (Jakarta REST), SmallRye OpenAPI
- SmallRye JWT (autenticação) e Quarkus Mailer (recuperação de senha)
- Hibernate ORM com Panache (repository pattern)
- PostgreSQL via JDBC
- Hibernate Validator (Bean Validation)
- JUnit 5 + RestAssured (dependências de teste)

O código, mensagens de erro e nomes de domínio estão em português. Mantenha esse padrão.

## Comandos

Use o Maven Wrapper, nunca um `mvn` global.

```shell
./mvnw quarkus:dev          # dev mode com live reload (http://localhost:8080)
./mvnw test                 # testes unitários (FluxoPostgresTest é ignorado)
./mvnw test "-Dmontanhismo.test.postgres=true"  # inclui testes HTTP com PostgreSQL
./mvnw package              # gera target/quarkus-app/quarkus-run.jar
./mvnw verify               # testes + integração (ITs pulados por padrão: skipITs=true)
./mvnw package -Dnative     # executável nativo (requer GraalVM ou container)
```

No PowerShell, use `.\mvnw.cmd`.

Os testes de service/resource são unitários e não exigem Quarkus em execução, mas a aplicação
em dev/test usa PostgreSQL local:

- dev: `jdbc:postgresql://localhost:5432/montanhismobd` (usuário `montanhismo`, senha `123456`)
- test: `jdbc:postgresql://localhost:5432/montanhismobd_test`
- `quarkus.devservices.enabled=false` — não há container automático; o banco precisa existir
- Em dev/test o schema é recriado (`drop-and-create`) e populado por `src/main/resources/import.sql`

## Estrutura

```
src/main/java/org/acme/
├── model/            # entidades JPA (estendem DefaultEntity), enums e converterjpa/
├── dto/              # *DTO (entrada, records com validação) e *ResponseDTO (saída)
├── mapper/           # classes utilitárias estáticas entre entidade e DTO
├── repository/       # PanacheRepository<Entidade>
├── service/          # interface XService + XServiceImpl
├── resource/         # endpoints Jakarta REST
└── exception/        # exceções de negócio e ExceptionMappers (Problem Details)
```

Fluxo de uma requisição: `Resource` → `Service` → `Repository` → `Model`.
Mapeamento entidade↔DTO sempre em `mapper/`, nunca dentro do resource.

## Regras de negócio

Esta seção descreve o comportamento implementado em `service/` e `model/`. Ao alterar uma regra,
atualize esta seção e os testes correspondentes.

### Agregados e relacionamentos

| Agregado | Composição / referências |
|---|---|
| `Mosquetao` | produto vendido; referencia `Formato`, `TravaSeguranca`, `Gatilho`, `Marca`, `Norma`, `Fornecedor` e os enums `Material` e `Modalidade` |
| `Pedido` | pertence a um `Usuario`, usa um `Endereco` de entrega e contém `ItemPedido`s e `Pagamento`s |
| `ItemPedido` | pertence a um `Pedido` e referencia um `Mosquetao` |
| `Pagamento` | abstrato, herança `JOINED`; subtipos `Cartao`, `Boleto` e `Pix` |
| `Usuario` | possui vários `Endereco`s e uma lista de desejos (`Favorito`) |
| `Favorito` | associa `Usuario` e `Mosquetao`; restrição única por par |
| `Componente` | abstrato, herança `JOINED`; subtipos `Formato`, `TravaSeguranca` e `Gatilho` |

- `Pedido.itens` e `Pedido.pagamentos` usam `cascade = ALL` + `orphanRemoval = true`; `Usuario.enderecos`
  segue o mesmo padrão.
- Toda entidade estende `DefaultEntity` (`id`, `dataCriacao`, `dataAtualizacao`, `versao`).

### Mosquetão e componentes

- `Mosquetao` exige `nome` (até 12 caracteres) e `preco`; `material` e `modalidade` são obrigatórios.
- As referências `formato`, `travaSeguranca`, `gatilho`, `marca`, `norma` e `fornecedor` são opcionais
  no modelo (sem `nullable = false`), embora o fluxo de cadastro normalmente as informe.
- `MosquetaoMapper.toEntity` recria os objetos aninhados a partir dos DTOs e não reaproveita o `id`
  recebido; os mapeadores de referência (`MarcaMapper`, `NormaMapper` etc.) também ignoram o `id`.
  Não há `cascade` de `Mosquetao` para essas referências, portanto elas precisam existir como
  entidades persistidas.
- Componentes (`Componente`) exigem `nome`; `Formato` exige `geometria`, `TravaSeguranca` exige
  `numeroPassos` e `Gatilho` exige `espessuraGatilho`.
- Não há controle de estoque, disponibilidade ou quantidade mínima de produto.

### Usuário

- Campos obrigatórios: `login` (até 20), `senha` (8 a 72), `nome` (até 50), `cpf` (exatamente 11),
  `email` (formato válido) e ao menos um `perfil`.
- `login`, `cpf` e `email` são únicos (constraint no banco).
- `enderecos` é opcional no cadastro e é gravado em cascata.
- `update` substitui `perfis` e `enderecos` somente quando enviados; os endereços são recriados
  (`clear` + `adicionarEndereco`).
- `delete` é bloqueado com **409 Conflict** quando existe pedido vinculado ao usuário.
- A senha é armazenada com bcrypt (prefixo `{bcrypt}`); `Senhas.confere` aceita senhas legadas em
  texto puro e as migra para bcrypt no login.
- `login` e `email` são normalizados (minúsculas, sem espaços nas extremidades). O login `admin` é
  reservado ao administrador inicial, criado a partir de `MONTANHISMO_ADMIN_*`.
- Os perfis controlam autorização via JWT: `ADMIN` para os CRUDs administrativos e `BASICO`/`TECNICO`
  para as rotas de conta do cliente. `ADMIN` também pode usar as rotas de compra do cliente
  (`/conta/lista-desejos`, `/conta/enderecos` e `/conta/pedidos`).
- `POST /usuario/perfil/{perfil}` (exige `ADMIN`) cria a conta já com o perfil informado no caminho
  (`BASICO`, `TECNICO`, `ADMIN`, label ou id numérico). O corpo usa `UsuarioComPerfilDTO`, sem o campo
  `perfis`, e um perfil desconhecido retorna **400**.

### Conta e autenticação

- Rotas públicas: `POST /conta/cadastro/simples`, `POST /conta/cadastro/completo`,
  `POST /conta/login`, `POST /conta/recuperar-senha` e `POST /conta/redefinir-senha`.
- Rotas autenticadas: `GET/PUT /conta/perfil`, `PUT /conta/senha` e a lista de desejos.
- O login devolve JWT com validade de 900 segundos; não há refresh token nem logout.
- A recuperação sempre responde **202**, exista ou não o e-mail. O código tem 32 bytes aleatórios,
  é armazenado como SHA-256, expira em 30 minutos e é de uso único.
- A troca de senha exige a senha atual e invalida o código de recuperação.

### Catálogo, favoritos e checkout do cliente

- `GET /catalogo/mosquetoes` e `GET /catalogo/mosquetoes/{id}` são públicos e usam
  `MosquetaoVitrineDTO`.
- `GET/PUT/DELETE /conta/lista-desejos` exigem `BASICO`, `TECNICO` ou `ADMIN`; a tabela `favorito` tem
  restrição única por `(usuario_id, mosquetao_id)`.
- `GET/POST /conta/enderecos` operam sobre o usuário do JWT; endereço de outro usuário retorna
  **404** para não revelar sua existência.
- `POST /conta/pedidos` recebe `enderecoId` e itens (`mosquetaoId`, `quantidade`). O servidor valida
  a posse do endereço (**400** se for de outro usuário), gera `codigoPed` com UUID e usa o frete de
  `montanhismo.checkout.frete`.
- O preço unitário do checkout é sempre o preço atual do catálogo; o cliente não informa preço.
- `POST /conta/pedidos/{id}/pagamento` cria uma tentativa `PIX`, `BOLETO` ou `CARTAO` com status
  `PENDENTE`, data atual e valor igual ao total do pedido.
- Pedido de outro usuário retorna **404** na consulta e na tentativa de pagamento.

### Endereço

- Campos obrigatórios: `cep` (até 9), `logradouro` e `bairro`; `complemento` e `unidade` são opcionais.
- `create` exige `usuarioId` existente: ausência → **400**, usuário inexistente → **404**.
- `update` só troca o usuário quando `usuarioId` é informado.
- `delete` é bloqueado com **409** quando existe pedido usando o endereço.
- Busca por usuário retorna **404** se o usuário não existir.

### Pedido

- Campos obrigatórios: `codigoPed` (até 20), `usuarioId`, `enderecoId` e ao menos um item.
- `frete` não pode ser negativo; `porcentagemFrete` deve estar entre 0 e 100.
- `create` valida: usuário existente (**404** se não), endereço existente (**404** se não) e endereço
  pertencente ao usuário do pedido (**400** se não). Cada item exige `mosquetaoId` existente (**404**).
- `precoUnit` do item é sempre o preço atual do `mosquetao`, tanto no checkout quanto no CRUD
  administrativo; valores enviados pelo cliente são ignorados.
- Totais são sempre recalculados no servidor (`Pedido.recalcularTotais`):
  - `qtdTotal` = soma de `ItemPedido.quantidade`;
  - subtotal = soma de `precoUnit × quantidade`;
  - frete = `subtotal × porcentagemFrete / 100` quando `porcentagemFrete` estiver preenchido
    (sobrescreve `frete`), senão o `frete` informado, senão zero;
  - `precoTotal` = subtotal + frete.
- `update` substitui a lista de itens (limpa e adiciona novamente) e recalcula os totais.
- Não há status próprio de pedido: o ciclo de vida é inferido pelos pagamentos.
- Pedido com pagamento `APROVADO` não pode ser alterado nem removido (**409**).

### Item de pedido

- Exige `pedidoId` e `mosquetaoId` existentes (**404** se não) e `quantidade ≥ 1`.
- O preço unitário é sempre o preço atual do mosquetão; valores enviados são ignorados.
- `create`, `update` e `delete` recalculam os totais do pedido; `delete` também remove o item da
  coleção do pedido.
- Pedido com pagamento aprovado não pode ter itens alterados (**409**).
- O último item de um pedido não pode ser removido (**409**).
- `GET /itempedido/pedido/{pedidoId}` retorna **404** se o pedido não existir.

### Pagamento

- `registrarTentativa` (usada por `POST /pagamento/pedido/{pedidoId}/{boleto|pix|cartao}`):
  - exige pagamento e pedido existentes (pedido inexistente → **404**);
  - bloqueia com **409** se o pedido já possui pagamento `APROVADO`;
  - força `statusPg = PENDENTE` e `data = agora`, ignorando valores enviados;
  - gera `codigoPg` com `UUID` quando ausente/em branco;
  - bloqueia com **409** `codigoPg` já existente;
  - vincula o pagamento ao pedido.
- `PATCH /pagamento/{id}/status?statusPg=...`:
  - status é obrigatório (**400** se ausente);
  - apenas pagamentos `PENDENTE` podem ser alterados (**409**);
  - pagamento `APROVADO` é imutável (**409**);
  - aprovar exige pedido vinculado (**400**) e que não exista outro pagamento aprovado no pedido
    (**409**);
  - aprovar exige que o valor da tentativa seja igual ao `precoTotal` atual do pedido (**409**);
  - ao aprovar, os demais pagamentos `PENDENTE` do pedido passam a `VENCIDO`.
- Pagamentos `APROVADO` não podem ser excluídos (**409**) em `Cartao`, `Boleto` nem `Pix`.
- `update` de subtipo altera apenas dados específicos e, opcionalmente, `codigoPg`/`data`; não altera
  status e não revalida unicidade de `codigoPg`.
- Regras por subtipo:
  - `Cartao`: `marca` obrigatória, `qtdParcelas ≥ 1`, `valor > 0`, `codigoPg` até 40 caracteres.
  - `Boleto`: `codigoBarras` obrigatório (até 44), `valor > 0`, `codigoPg` até 40 caracteres.
  - `Pix`: `chave` obrigatória (até 77), `qrCode` obrigatório, `valor > 0`, `codigoPg` até 40.
- Só pode existir um pagamento aprovado por pedido; os demais ficam `VENCIDO` ou `NEGADO`.
- Aprovações concorrentes são serializadas por bloqueio pessimista da linha do pedido
  (`for no key update`), específico do PostgreSQL.

### Tabelas de referência

- `Marca`: `nome` obrigatório, mínimo 2 caracteres. Busca por nome.
- `Norma`: `codigo` obrigatório, mínimo 2 caracteres. Busca por código.
- `Fornecedor`: `nome`, `cnpj` (14 caracteres) e `telefone` (10 ou 11) obrigatórios no DTO de entrada.
- `Formato`, `TravaSeguranca` e `Gatilho`: CRUD próprio de componente e buscas por nome/atributos.
- Atualização de id inexistente em `Formato`, `TravaSeguranca` e `Gatilho` lança `RuntimeException`
  (tende a **500**); `Mosquetao` e os demais serviços usam `NotFoundException` (**404**).

### Enums de domínio

Serializados como objeto (`{ "id": ..., "label": ... }`) por `@JsonFormat(shape = OBJECT)` e
persistidos como inteiro pelos conversores em `model/converterjpa/`.

| Enum | Valores (`id` – `label`) |
|---|---|
| `Material` | 1 Aluminio, 2 Aco, 3 Zinco, 4 Combinado |
| `Modalidade` | 1 Alpinismo, 2 Escalada Esportiva, 3 Rapel |
| `Perfil` | 1 Basico, 2 Tecnico, 3 Administrador (`ADMIN`) |
| `StatusPagamento` | 1 Aprovado, 2 Negado, 3 Pendente, 4 Vencido |

Na desserialização, cada enum aceita `{"id": ...}`, `{"label": ...}`, o nome (`ACO`), o label
(`Aco`) ou o id numérico, por meio de `@JsonCreator`. Em todos os enums, `valueOf(int)` desconhecido
lança `BadRequestException` (**400**). Em query string (`statusPg`), use o nome do enum
(`APROVADO`).

### Erros e status HTTP

- Bean Validation → **400**, Problem Details `type = /problems/validation_error`, com `violations`
  ordenadas por campo.
- `BusinessValidationException` → status definido na exceção (`BAD_REQUEST` ou `CONFLICT`) e
  `type = /problems/validation_error`.
- `NotFoundException` → **404**, `type = /problems/resource_not_found`.
- `BadRequestException` → **400**, `type = /problems/bad_request`.
- Violações de unicidade (`login`, `cpf`, `email`, `codigoPg`) não possuem tratamento específico:
  são constraints do banco, não regras de serviço.
- Respostas de erro usam `application/problem+json` com `type`, `title`, `status`, `detail`,
  `instance` e `violations` (quando houver).

### Limitações conhecidas da implementação atual

- `FormatoDTO`, `TravaSegurancaDTO` e `GatilhoDTO` aplicam `@NotBlank`/`@Size` em campos numéricos
  (`Long`, `Double`, `BigDecimal`), anotações inadequadas para esses tipos e que podem falhar na
  validação.
- `TravaSegurancaServiceImpl`, `GatilhoServiceImpl` e `FormatoServiceImpl` não anotam `update`/`delete`
  com `@Transactional` (as demais services anotam) e lançam `RuntimeException` em id inexistente.
- Não há migrações versionadas (Flyway/Liquibase); dev/test usam `drop-and-create`.
- Não há limite de tentativas de login, revogação de JWT, refresh token nem logout.
- Corridas de unicidade (`login`, `cpf`, `email`, `codigoPg`, favorito) podem escapar da verificação
  prévia e virar **500** em vez de **409**.
- O checkout não é idempotente: repetir a requisição cria outro pedido.
- `PUT /usuario/{id}` exige e regrava a senha, redefinindo-a a cada edição administrativa.
- Não há paginação; pedidos carregam itens e pagamentos em `EAGER`.
- `MosquetaoResponseDTO` não expõe `id`.
- Pagamentos são simulados; não há integração com gateway real nem verificação de e-mail.

## Convenções

### Entidades
- Estendem `DefaultEntity` (`id`, `dataCriacao`, `dataAtualizacao`, `versao`).
- Campos privados com getters/setters; anotações JPA explícitas quando necessário
  (`@Column(nullable = false)`, `@ManyToOne` + `@JoinColumn`).
- Enums persistidos usam `@Converter` em `model/converterjpa/` quando mapeados como inteiro.
- Enums de domínio expõem `id`, `label` e `valueOf(int)` (ver `Material`).

### DTOs
- Entrada: `record XDTO(...)` com anotações de Bean Validation e mensagens em português.
- Saída: `record XResponseDTO(...)`, podendo ter `valueOf(Entidade)`.
- Não exponha entidades JPA diretamente nos endpoints.

### Mappers
- Classe `XMapper` com métodos `public static` e sem estado.
- `toEntity(XDTO dto)` e `toResponseDTO(X entidade)`, retornando `null` para entrada `null`.

### Services
- Interface `XService` + implementação `@ApplicationScoped XServiceImpl`.
- Injeção por campo (`@Inject XRepository repository;`) para permitir testes com fakes.
- `@Transactional` nos métodos de escrita (create/update/delete).
- Regras de ausência: `NotFoundException` para buscas; `BusinessValidationException` para
  violações de negócio com status HTTP e lista de `ViolationDetail`.
- `update` carrega a entidade existente e copia os campos; não substitui o objeto gerenciado.

### Resources
- `@Path("/recurso")`, `@Produces`/`@Consumes(APPLICATION_JSON)`.
- Retornam `jakarta.ws.rs.core.Response` (`ok`, `created`, `noContent`).
- `@Valid` nos DTOs de entrada; `@Transactional` nos endpoints de escrita (padrão atual do projeto).
- Segmentos de caminho usam `@PathParam`; filtros de busca usam `@QueryParam`. Exemplos:
  `GET /marca`, `GET /marca/{id}`, `GET /marca/marca/nome?nome=...`.
- Os CRUDs administrativos usam `@RolesAllowed("ADMIN")` e `@AuditarCrud`; as rotas de compra do
  cliente usam `@RolesAllowed({"BASICO", "TECNICO", "ADMIN"})`; catálogo e cadastro/login são públicos.
- Erros são serializados como Problem Details (`application/problem+json`) pelos mappers em
  `exception/`, com `type`, `title`, `status`, `detail`, `instance` e `violations`.

## Testes

- Nomeie testes com `should...` e organize em `given/when/then` implícito.
- Testes de resource: instancie o resource e injete um stub via `ResourceTestSupport.ServiceStub`
  (proxy dinâmico) — sem subir Quarkus.
- Testes de service: instancie `XServiceImpl` e injete um `FakeXRepository` em memória.
- Cubra caminhos felizes, listas vazias, `NotFound` e propagação de falhas.
- Rode `./mvnw test` antes de concluir uma alteração. Se um teste não puder ser executado,
  diga explicitamente o motivo.

## Checklist para adicionar um recurso

1. Entidade em `model/` (estendendo `DefaultEntity`).
2. `XRepository implements PanacheRepository<X>` em `repository/`.
3. `XDTO` e `XResponseDTO` em `dto/`.
4. `XMapper` em `mapper/`.
5. `XService` e `XServiceImpl` em `service/`.
6. `XResource` em `resource/` com CRUD e buscas.
7. Seeds em `src/main/resources/import.sql`, se necessário.
8. Testes em `src/test/java/org/acme/{resource,service}/`.
9. `./mvnw test`.

## Diretrizes de trabalho

Aplicar a skill de resposta eficiente com qualidade:

- Entregue o resultado pedido diretamente; sem preâmbulos, repetições ou conclusões redundantes.
- Leia apenas o contexto necessário e faça buscas específicas; pare quando houver evidência suficiente.
- Prefira alterações localizadas, coerentes com o padrão existente; não reformate áreas não relacionadas
  nem adicione dependências/abstrações sem necessidade.
- Não invente dados, caminhos ou APIs. Diferencie o que foi verificado do que é suposição.
- Execute as verificações relevantes e relate o que passou, falhou ou não foi executado.
- Ajuste o nível de detalhe à complexidade e ao formato pedido; seja breve sem perder precisão.
