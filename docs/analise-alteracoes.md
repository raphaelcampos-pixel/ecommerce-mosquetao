# Análise das alterações e correções — ecommerce-mosquetao

**Data:** 03/12/2026  
**Base original:** `ecommerce-mosquetao.zip` (commit `7211171 modelo_comercial_v1`)  
**Pacote de alterações:** `ecommerce-mosquetao-alteracoes-44cf210.zip`  
**Projeto corrigido:** cópia completa reconstruída a partir da base original com a sobreposição das alterações.

---

## 1. Material recebido e método de trabalho

O pacote de alterações não é um projeto completo: ele contém apenas arquivos novos e modificados, sem `.git`, `target`, documentação ou os arquivos que não sofreram mudanças. Por isso, a análise foi feita em três etapas:

1. extração dos dois pacotes e comparação por hash e diff;
2. reconstrução de um projeto executável, copiando a base original e sobrepondo o pacote de alterações;
3. compilação, execução da suíte de testes e revisão dirigida das novas regras de negócio.

A ausência de um arquivo no pacote de alterações **não** foi interpretada como exclusão. Nenhum arquivo original foi removido na reconstrução.

### Ambiente usado na verificação

| Item | Versão/configuração |
|---|---|
| Java | 25.0.5.1 |
| Maven Wrapper | 3.9.16 |
| Quarkus | 3.40.1.2 |
| Banco | PostgreSQL local, banco `montanhismobd_test` |
| Codificação | UTF-8 |

---

## 2. Visão geral das alterações

A alteração transforma uma API de CRUD comercial em um fluxo de marketplace com conta de cliente, autenticação JWT, catálogo público, lista de desejos, checkout, tentativas de pagamento e aprovação administrativa. Também introduz auditoria de operações CRUD e ajusta a documentação e os testes.

Resumo quantitativo em relação à base original:

| Situação | Quantidade |
|---|---|
| Arquivos novos no pacote | 27 |
| Arquivos existentes modificados | 48 |
| Arquivos removidos | 0 |

### 2.1 Novos arquivos por área

| Área | Arquivos |
|---|---|
| DTOs de conta e checkout | `AlterarSenhaDTO`, `CadastroCompletoDTO`, `CadastroDTO`, `CompraDTO`, `CredenciaisDTO`, `LoginResponseDTO`, `PerfilClienteDTO`, `RecuperarSenhaDTO`, `RedefinirSenhaDTO`, `TentativaPagamentoDTO` |
| Catálogo | `MosquetaoVitrineDTO` |
| Favoritos | `Favorito`, `FavoritoRepository`, `ListaDesejosResource`, `ListaDesejosService` |
| Conta e autenticação | `ContaResource`, `ContaService`, `Senhas`, `RecuperacaoSenhaService`, `IdentidadeJwt` |
| Compras do cliente | `PedidoClienteResource`, `ComprasClienteService`, `EnderecoClienteResource`, `CatalogoResource` |
| Auditoria | `AuditarCrud`, `AuditoriaCrudFilter` |
| Teste | `FluxoPostgresTest` |

### 2.2 Principais arquivos modificados

| Área | Arquivos e intenção |
|---|---|
| Build | `pom.xml`: JWT, JWT Build, Elytron Security Common e Mailer |
| Configuração | `application.properties`: emissor/validade do JWT, Mailer de desenvolvimento, banco de teste |
| Modelo | `Pedido`: pagamentos, totais, imutabilidade; `Usuario`: recuperação de senha e versão de conta |
| DTOs | `UsuarioDTO`: validação; `PedidoDTO`/`PedidoResponseDTO`: itens e pagamentos; `BoletoDTO`, `CartaoDTO`, `PixDTO`: valores e códigos |
| Mappers | `MosquetaoMapper`: DTO de vitrine; `PedidoMapper`/`UsuarioMapper`: novos campos e normalização |
| Repositórios | Consultas por usuário/e-mail/login, bloqueio pessimista de pedido e pagamento, busca de item |
| Serviços | Hash de senha, normalização de login/e-mail, checkout com preço do catálogo, aprovação de pagamento, bloqueio de pedido pago |
| Recursos | `@RolesAllowed("ADMIN")` nos CRUDs administrativos, `@AuditarCrud`, novas rotas de conta/catálogo/favoritos/compras |
| Erros | `ProblemDetailFactory`: tipo de mídia e chamada recursiva |
| Seed/testes | `import.sql`: preço dos mosquetões; testes de serviço atualizados |
| Documentação | `README.md`: rotas, fluxo de checkout e testes |

---

## 3. Detalhamento funcional

### 3.1 Dependências e configuração

- Foram adicionadas as extensões `quarkus-smallrye-jwt`, `quarkus-smallrye-jwt-build`, `quarkus-elytron-security-common` e `quarkus-mailer`.
- `quarkus-junit5` foi substituído por `quarkus-junit`, alinhado ao BOM 3.40.
- O JWT usa o emissor `urn:unitins:tp1:mosquetao` e validade de 900 segundos.
- Em desenvolvimento/teste o Quarkus gera um par de chaves em memória; fora desses perfis é necessário configurar chave de assinatura, chave pública e SMTP.
- O banco de teste continua sendo recriado com `drop-and-create` e populado por `import.sql`.

### 3.2 Conta, autenticação e recuperação de senha

| Rota | Acesso | Comportamento |
|---|---|---|
| `POST /conta/cadastro/simples` | Público | Cria conta `BASICO` |
| `POST /conta/cadastro/completo` | Público | Cria conta `BASICO` com ao menos um endereço |
| `POST /conta/login` | Público | Valida credenciais e devolve JWT |
| `GET/PUT /conta/perfil` | JWT | Consulta/edita login, nome e e-mail |
| `PUT /conta/senha` | JWT | Troca a senha mediante senha atual |
| `POST /conta/recuperar-senha` | Público | Gera código de uso único e envia por e-mail |
| `POST /conta/redefinir-senha` | Público | Redefine a senha com o código |

Regras implementadas:

- Senhas são armazenadas com bcrypt e prefixo `{bcrypt}`; o login migra senhas legadas em texto puro para bcrypt.
- Login e e-mail são normalizados para minúsculas e sem espaços nas extremidades.
- O login `admin` é reservado ao administrador inicial.
- O hash de verificação usado quando o login não existe evita distinguir contas inexistentes pelo tempo de resposta.
- A recuperação sempre responde `202`, exista ou não o e-mail, evitando enumeração de contas.
- O código de recuperação tem 32 bytes aleatórios, é armazenado como SHA-256, expira em 30 minutos, é de uso único e é invalidado ao trocar senha ou e-mail.
- O administrador inicial só é criado quando e-mail, senha e CPF são informados em conjunto. Configuração parcial aborta a inicialização com mensagem explícita.

### 3.3 Catálogo e lista de desejos

- `GET /catalogo/mosquetoes` e `GET /catalogo/mosquetoes/{id}` são públicos e usam `MosquetaoVitrineDTO`.
- A vitrine expõe id, nome, preço, marca, norma, formato, trava, gatilho, material e modalidade.
- `GET /conta/lista-desejos`, `PUT /conta/lista-desejos/{id}` e `DELETE /conta/lista-desejos/{id}` exigem perfil `BASICO` ou `TECNICO`.
- A tabela `favorito` tem restrição única por `(usuario_id, mosquetao_id)`, impedindo duplicidade.
- Produto inexistente na inclusão de favorito retorna `404`.

### 3.4 Endereços e compras do cliente

- `GET /conta/enderecos`, `GET /conta/enderecos/{id}` e `POST /conta/enderecos` usam o usuário do JWT.
- Endereço de outro usuário retorna `404`, não `403`, para não revelar a existência do recurso.
- O corpo do checkout é `{"enderecoId":..., "itens":[{"mosquetaoId":..., "quantidade":...}]}`.
- O servidor valida se o endereço pertence ao usuário autenticado; caso contrário, retorna `400`.
- O código do pedido é gerado no servidor com UUID.
- O frete vem da configuração `montanhismo.checkout.frete` (padrão `0.00`).
- O preço unitário é sempre o preço atual do catálogo; o cliente não informa preço.
- O histórico é ordenado do pedido mais recente para o mais antigo.
- Consulta ou tentativa de pagamento em pedido de outro usuário retorna `404`.

### 3.5 Pagamentos e consistência

- `POST /conta/pedidos/{id}/pagamento` cria uma tentativa `PIX`, `BOLETO` ou `CARTAO`.
- A tentativa sempre nasce `PENDENTE`, com data atual e valor igual ao total do pedido.
- `codigoPg` é gerado com UUID quando não informado; duplicidade retorna `409`.
- `PATCH /pagamento/{id}/status?statusPg=...` é administrativo.
- Somente pagamentos `PENDENTE` podem ser alterados.
- A aprovação exige que o valor da tentativa seja igual ao total atual do pedido; se o total mudou, retorna `409` e exige nova tentativa.
- Só pode existir um pagamento `APROVADO` por pedido. Os demais `PENDENTE` passam a `VENCIDO`.
- Pagamentos `APROVADO` não podem ser editados nem removidos.
- Pedido com pagamento aprovado não pode ser alterado nem removido (`409`).
- O último item de um pedido não pode ser removido (`409`).
- As operações usam bloqueio pessimista da linha do pedido (`for no key update`), o que serializa aprovações concorrentes. O teste HTTP cobre duas aprovações simultâneas: uma vence com `200` e a outra recebe `409`.

### 3.6 CRUDs administrativos e auditoria

- Os recursos `/mosquetao`, `/marca`, `/formato`, `/fornecedor`, `/norma`, `/trava-seguranca`, `/gatilho`, `/usuario`, `/endereco`, `/pedido`, `/itempedido`, `/pagamento`, `/boleto`, `/cartao` e `/pix` exigem `ADMIN`.
- O filtro `AuditoriaCrudFilter` registra recurso, operação, método HTTP, id, usuário e status. Ele não registra corpo, senha nem token.
- A anotação `@AuditarCrud` é usada como name binding; o filtro não audita o catálogo público nem as rotas de conta que não a possuem.

### 3.7 Modelo, DTOs, mappers e repositórios

- `Pedido` ganhou `usuario`, `endereco`, `itens`, `pagamentos`, métodos de composição e `recalcularTotais`.
- `Usuario` ganhou `recuperacaoSenhaHash` e `recuperacaoSenhaExpiraEm`; o campo extra `versaoConta`
  com `@Version` foi removido para manter o versionamento único e não funcional de `DefaultEntity`.
- `Perfil` foi renomeado de `ADMINISTRADOR` para `ADMIN`, mantendo id 3.
- `Pagamento` é abstrato com herança `JOINED`; `Cartao`, `Boleto` e `Pix` são subtipos.
- `Favorito` usa chave estrangeira com `ON DELETE CASCADE`.
- Os DTOs de saída não expõem senha, hash de recuperação nem entidades JPA.
- Consultas de pedido usam bloqueio pessimista para evitar duas aprovações simultâneas.

### 3.8 Erros HTTP

- Erros de validação continuam no formato Problem Details.
- O tipo de mídia foi corrigido de `application/problem_json` (inválido) para `application/problem+json`.
- A chamada recursiva sem condição de parada de `ProblemDetailFactory.build` foi corrigida, eliminando `StackOverflowError` na construção de erros sem violações.
- `NotFoundException` retorna `404` com `/problems/resource_not_found`.
- `BusinessValidationException` retorna `400` ou `409` com `/problems/validation_error`.
- `BadRequestException` retorna `400` com `/problems/bad_request`.

### 3.9 Testes

- `FluxoPostgresTest` cobre, de ponta a ponta: bloqueio de rota administrativa sem token, catálogo público, cadastro, login, perfil, troca de senha, recuperação por e-mail, lista de desejos, endereço próprio/alheio, checkout, histórico, tentativa de pagamento, concorrência de aprovação, imutabilidade do pedido pago e remoção do último item.
- O teste é habilitado somente com `-Dmontanhismo.test.postgres=true` para não exigir PostgreSQL na suíte unitária.
- Os testes unitários de `MosquetaoServiceImpl` e `PagamentoServiceImpl` foram ajustados às novas regras.

---

## 4. Defeitos encontrados e correções aplicadas

### 4.1 Correções já presentes no pacote de alterações

| ID | Arquivo | Sintoma | Correção | Evidência |
|---|---|---|---|---|
| D1 | `ProblemDetailFactory` | Tipo de mídia `application/problem_json` não é um media type válido | Alterado para `application/problem+json` | Respostas de erro passam a ser reconhecidas como Problem Details |
| D2 | `ProblemDetailFactory` | O overload sem violações chamava a si mesmo indefinidamente | A chamada passou a delegar para o overload com `null` | `StackOverflowError` eliminado |

### 4.2 Correções aplicadas nesta revisão

| ID | Arquivo | Sintoma | Correção | Evidência |
|---|---|---|---|---|
| D3 | `MosquetaoResource` | Seis rotas com `{formatoId}`, `{travaSegurancaId}`, `{gatilhoId}`, `{marcaId}`, `{normaId}` e `{fornecedorId}` usavam `@QueryParam`; o valor do caminho era ignorado e o filtro recebia `null` | Anotações trocadas para `@PathParam` | As rotas de busca por id passam a receber o identificador da URL |
| D4 | `UsuarioDTO` | Senha limitada a 6–20 caracteres, enquanto cadastro, login, troca e redefinição aceitam 8–72 (limite do bcrypt) | Faixa alinhada para 8–72 na criação/edição administrativa | Um administrador consegue criar/editar contas com as mesmas senhas aceitas pelo fluxo de conta |
| D5 | `MosquetaoServiceImpl` | `update` de id inexistente lançava `RuntimeException` e tendia a responder `500` | Passou a lançar `NotFoundException` | Atualização de id inexistente responde `404`, como os demais serviços |
| D6 | `Material`, `Modalidade`, `Perfil`, `StatusPagamento` | Os enums são serializados como `{id,label}` por `@JsonFormat(shape = OBJECT)`, mas a desserialização de um objeto falhava com `400`; número era interpretado como ordinal, não como id | Adicionado `@JsonCreator` que aceita objeto (`id`/`label`), nome, label ou id numérico | Teste `EnumsJsonTest` cobre as quatro formas de entrada |
| D7 | `Usuario` | `versaoConta` com `@Version` duplicava o campo `versao` herdado e ativava otimismo apenas nessa entidade | Campo removido | Versionamento uniforme com as demais entidades |

A correção D6 é uma falha preexistente da base, não introduzida pelo pacote de alterações, mas afetava diretamente os novos fluxos administrativos de conta e catálogo, que recebem `Perfil`, `Material` e `Modalidade` no corpo JSON.

### 4.3 Arquivos alterados nesta revisão

- `src/main/java/org/acme/resource/MosquetaoResource.java`
- `src/main/java/org/acme/dto/UsuarioDTO.java`
- `src/main/java/org/acme/service/MosquetaoServiceImpl.java`
- `src/main/java/org/acme/model/Material.java`
- `src/main/java/org/acme/model/Modalidade.java`
- `src/main/java/org/acme/model/Perfil.java`
- `src/main/java/org/acme/model/StatusPagamento.java`
- `src/main/java/org/acme/model/Usuario.java`
- `src/test/java/org/acme/service/MosquetaoServiceImplTest.java`
- `src/test/java/org/acme/model/EnumsJsonTest.java` (novo)
- `AGENTS.md` (regras de negócio e limitações atualizadas)
- `docs/analise-alteracoes.md` (este documento)

---

## 5. Mudanças de comportamento intencionais

Estas mudanças não são regressões; estão documentadas no `README.md` e cobertas por testes:

- O preço do item é sempre o preço atual do catálogo, tanto no checkout do cliente quanto no CRUD administrativo.
- O valor da tentativa de pagamento é sempre o total do pedido, independentemente do valor enviado.
- O frete do checkout é definido pelo servidor.
- Pedido pago é imutável.
- Pagamento aprovado é imutável.
- Só existe um pagamento aprovado por pedido.
- O último item do pedido não pode ser removido.
- Senhas são bcrypt; não há mais armazenamento em texto puro para contas novas.
- Os CRUDs administrativos exigem JWT com perfil `ADMIN`.
- O catálogo é público; as rotas de conta exigem `BASICO` ou `TECNICO`.
- A recuperação de senha responde sempre `202` e usa código de uso único.

---

## 6. Limitações e riscos remanescentes

| Severidade | Tema | Situação atual | Recomendação |
|---|---|---|---|
| Alta | Migrações de banco | `drop-and-create` é usado em dev/teste; não há Flyway/Liquibase | Introduzir migração versionada antes de produção |
| Alta | Força bruta | Não há limite de tentativas, bloqueio temporário ou CAPTCHA no login/recuperação | Adicionar rate limit por IP/conta e alerta de falhas |
| Média | Revogação de JWT | Token de 15 minutos, sem refresh, logout ou lista de revogação | Implementar refresh token e revogação quando necessário |
| Média | Corridas de unicidade | `codigoPg` e favorito têm verificação prévia + restrição única; uma corrida pode virar `500` | Mapear `DataIntegrityViolationException`/SQLState 23505 para `409` |
| Média | Idempotência do checkout | Repetir a requisição cria outro pedido | Aceitar chave de idempotência no checkout |
| Média | DTOs de componente | `FormatoDTO`, `TravaSegurancaDTO` e `GatilhoDTO` usam `@NotBlank`/`@Size` em campos numéricos | Trocar por `@NotNull`/`@Positive` conforme o tipo |
| Média | Transações legadas | `FormatoServiceImpl`, `TravaSegurancaServiceImpl` e `GatilhoServiceImpl` não anotam `update`/`delete` com `@Transactional` | Padronizar com os demais serviços |
| Média | Atualização administrativa de usuário | `PUT /usuario/{id}` exige e regrava a senha, redefinindo-a a cada edição | Separar atualização de perfil e de senha |
| Média | Paginação | Listagens retornam todos os registros; pedidos carregam itens e pagamentos em `EAGER` | Adicionar paginação e revisar estratégias de fetch |
| Baixa | DTO administrativo de mosquetão | `MosquetaoResponseDTO` não expõe `id` | Incluir `id` para facilitar operações administrativas |
| Baixa | Portabilidade | Bloqueios usam SQL nativo PostgreSQL (`for no key update`) | Documentar a dependência ou usar `LockModeType` |
| Baixa | Enum em query string | `statusPg` aceita o nome do enum, não o objeto `{id,label}` | Documentar; ou aceitar id/label também |
| Baixa | Endereço do cliente | Não há `PUT`/`DELETE` em `/conta/enderecos` | Implementar se o fluxo exigir edição/exclusão pelo cliente |
| Baixa | Auditoria | Logs não são persistidos e incluem GETs | Persistir eventos relevantes e excluir leituras, se necessário |
| Baixa | Verificação de e-mail | O e-mail é único, mas não é verificado | Adicionar confirmação de e-mail |
| Baixa | Política de senha | Apenas comprimento (8–72) | Avaliar complexidade e lista de senhas vazadas |
| Baixa | Gateway de pagamento | Pagamentos são simulados | Integrar provedor real antes de produção |

---

## 7. Verificação executada

### 7.1 Suíte unitária

```powershell
.\mvnw.cmd test
```

Resultado:

- 104 testes executados;
- 0 falhas;
- 0 erros;
- 2 testes ignorados (`FluxoPostgresTest`, por exigir PostgreSQL e a propriedade de habilitação);
- `BUILD SUCCESS`.

### 7.2 Suíte com PostgreSQL e testes HTTP

```powershell
.\mvnw.cmd test "-Dmontanhismo.test.postgres=true"
```

Resultado:

- 104 testes executados;
- 0 falhas;
- 0 erros;
- 0 ignorados;
- os 2 cenários de `FluxoPostgresTest` passaram;
- `BUILD SUCCESS`.

O teste recria o schema de `montanhismobd_test`, portanto o banco precisa ser descartável e vazio.

### 7.3 Compilação

- 164 arquivos-fonte principais compilados;
- 19 arquivos-fonte de teste compilados;
- sem erros de compilação.

### 7.4 Verificações não executadas

- build nativo (`.\mvnw.cmd package -Dnative`), por exigir GraalVM/container;
- execução no perfil de produção com chaves JWT e SMTP reais;
- envio real de e-mail (o teste usa `MockMailbox`);
- testes de carga, concorrência ampla e segurança ofensiva;
- validação manual no Swagger UI e em clientes externos.

---

## 8. Conclusão

O pacote de alterações está funcional e a reconstrução completa compila e passa na suíte unitária e nos testes HTTP com PostgreSQL. As correções aplicadas eliminam os defeitos confirmados que ainda restavam: rotas de filtro com parâmetro de caminho incorreto, inconsistência de tamanho de senha no CRUD administrativo, resposta `500` em atualização de mosquetão inexistente e rejeição de enums no formato em que a própria API os serializa.

Os riscos mais relevantes para evolução do projeto não são de compilação, mas de operação: migrações de banco, limitação de tentativas de login, revogação de token, idempotência do checkout e tratamento explícito de corridas de unicidade. Esses pontos estão listados na seção 6 para priorização.
