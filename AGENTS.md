# AGENTS.md

Guia para agentes que trabalham neste repositório. Aplique-o junto com as instruções da skill
`resposta-eficiente-com-qualidade`, instalada em
`.opencode/skills/resposta-eficiente-com-qualidade/SKILL.md` (método resumido na última seção).

## Visão geral

API REST de e-commerce de materiais de montanhismo (mosquetões e afins), construída com:

- Java 25 e Quarkus 3.40 (`quarkus-bom`)
- Quarkus REST + Jackson (Jakarta REST), SmallRye OpenAPI
- Hibernate ORM com Panache (repository pattern)
- PostgreSQL via JDBC
- Hibernate Validator (Bean Validation)
- JUnit 5 + RestAssured (dependências de teste)

O código, mensagens de erro e nomes de domínio estão em português. Mantenha esse padrão.

## Comandos

Use o Maven Wrapper, nunca um `mvn` global.

```shell
./mvnw quarkus:dev          # dev mode com live reload (http://localhost:8080)
./mvnw test                 # testes unitários
./mvnw package              # gera target/quarkus-app/quarkus-run.jar
./mvnw verify               # testes + integração (ITs pulados por padrão: skipITs=true)
./mvnw package -Dnative     # executável nativo (requer GraalVM ou container)
```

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
- Rotas de busca usam `@QueryParam`; exemplos: `GET /marca`, `GET /marca/{id}`,
  `GET /marca/marca/nome?nome=...`.
- Erros são serializados como Problem Details (`application/problem_json`) pelos mappers em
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
