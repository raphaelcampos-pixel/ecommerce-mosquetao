# Alterações implementadas — guia do mosquetão

**Base:** `ecommerce-mosquetao-corrigido.zip`  
**Guia aplicado:** `guia-implementacao-mosquetao.md`  
**Data:** 04/12/2026

Este documento lista todas as alterações feitas no código da versão corrigida do e-commerce de
montanhismo. O projeto foi editado em uma cópia extraída do ZIP e devolvido em um novo pacote.

## 1. Validação dos DTOs

### `dto/FormatoDTO.java`
- Removidas as anotações `@NotBlank`/`@Size` dos campos numéricos.
- `cargaDeRuptura`, `prazoDeValidade` e `peso` passaram a usar `@NotNull @Positive`.
- `preco` passou a usar `@NotNull @PositiveOrZero`.
- `nome` e `geometria` continuaram com `@NotBlank` e `@Size`.

### `dto/TravaSegurancaDTO.java`
- `numeroPassos`, `cargaDeRuptura`, `prazoDeValidade` e `peso` agora usam `@NotNull @Positive`.
- `preco` agora usa `@NotNull @PositiveOrZero`.
- `nome` continuou com `@NotBlank` e `@Size`.

### `dto/GatilhoDTO.java`
- `espessuraGatilho`, `cargaDeRuptura`, `prazoDeValidade` e `peso` agora usam `@NotNull @Positive`.
- `preco` agora usa `@NotNull @PositiveOrZero`.
- `nome` e `tipoAbertura` continuaram com `@NotBlank` e `@Size`.

### `dto/MosquetaoDTO.java`
- `preco` passou a usar `@NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2)`.
- Os objetos aninhados `formato`, `travaSeguranca`, `gatilho`, `marca`, `norma` e `fornecedor`
  passaram a usar `@Valid`.
- Foram adicionados os campos opcionais `formatoId`, `travaSegurancaId`, `gatilhoId`, `marcaId`,
  `normaId` e `fornecedorId`, todos do tipo `Long` e anotados com `@Positive`.
- A validação de `nome`, `material` e `modalidade` foi mantida.

### Recursos administrativos
Os métodos `POST` e `PUT` dos sete recursos passaram a declarar o corpo como
`@NotNull(message = "O corpo da requisicao deve ser informado.") @Valid`, garantindo `400` para corpo
ausente e para violações de Bean Validation:

- `resource/MosquetaoResource.java`
- `resource/MarcaResource.java`
- `resource/FormatoResource.java`
- `resource/FornecedorResource.java`
- `resource/NormaResource.java`
- `resource/GatilhoResource.java`
- `resource/TravaSegurancaResource.java`

## 2. Vínculo das entidades relacionadas ao mosquetão

### `mapper/MosquetaoMapper.java`
- Quando um dos campos `*Id` é informado, o mapper cria a referência correspondente apenas com o
  `id` (`Formato`, `TravaSeguranca`, `Gatilho`, `Marca`, `Norma` ou `Fornecedor`).
- Quando o id não é informado, o mapper usa o mapper existente para converter o objeto aninhado.
- Quando id e objeto aninhado são enviados juntos, o id tem precedência.
- Foram adicionados métodos auxiliares privados para montar cada referência por id.

### `repository/MosquetaoRepository.java`
- Injetado `EntityManager`.
- Adicionado `resolverReferencia(T referencia)`:
  - retorna `null` quando a associação foi omitida;
  - persiste o objeto quando ele ainda não tem id (mesma transação do mosquetão);
  - carrega a entidade gerenciada pelo id quando ele existe;
  - lança `NotFoundException` (`404`) quando o id informado não existe.

### `service/MosquetaoServiceImpl.java`
- `create` resolve os seis vínculos antes de persistir o mosquetão.
- `update` verifica primeiro se o mosquetão existe, mantém o id do registro carregado e resolve os
  seis vínculos antes de copiar os dados.
- As operações continuam `@Transactional`; uma falha de vínculo reverte a operação inteira.

## 3. CRUDs administrativos completos

### DTOs de resposta com id
Foi adicionado `Long id` como primeiro campo dos sete DTOs de resposta e o valor passou a ser
preenchido nos mappers e nos métodos estáticos `valueOf`:

- `dto/MosquetaoResponseDTO.java`
- `dto/MarcaResponseDTO.java`
- `dto/FormatoResponseDTO.java`
- `dto/FornecedorResponseDTO.java`
- `dto/NormaResponseDTO.java`
- `dto/GatilhoResponseDTO.java`
- `dto/TravaSegurancaResponseDTO.java`

`MosquetaoResponseDTO.valueOf` também foi ajustado para lidar com associações nulas sem
`NullPointerException`.

### Mappers
Os mappers dos sete recursos passaram a preencher o `id` no DTO de resposta:

- `mapper/MosquetaoMapper.java`
- `mapper/MarcaMapper.java`
- `mapper/FormatoMapper.java`
- `mapper/FornecedorMapper.java`
- `mapper/NormaMapper.java`
- `mapper/GatilhoMapper.java`
- `mapper/TravaSegurancaMapper.java`

### `POST` com `201` e `Location`
Os sete recursos passaram a responder com `Response.created(...)` e o cabeçalho
`Location: /<recurso>/{id}`:

- `POST /mosquetao`
- `POST /marca`
- `POST /formato`
- `POST /fornecedor`
- `POST /norma`
- `POST /gatilho`
- `POST /trava-seguranca`

O corpo da resposta continua sendo o DTO do registro criado, agora contendo o `id`.

### Atualização e exclusão
- `MarcaServiceImpl`, `NormaServiceImpl`, `FornecedorServiceImpl` e `GatilhoServiceImpl` deixaram de
  chamar `setId` no `update`; apenas os campos editáveis são copiados para a entidade encontrada.
- `MarcaServiceImpl`, `NormaServiceImpl`, `FornecedorServiceImpl`, `GatilhoServiceImpl` e
  `FormatoServiceImpl` passaram a lançar `NotFoundException` no `update` de id inexistente, em vez de
  `RuntimeException`.
- `TravaSegurancaServiceImpl.update` e `delete` receberam `@Transactional`.
- O `update` de trava de segurança também passou a lançar `NotFoundException` para id inexistente.
- Os métodos de escrita dos sete serviços continuam transacionais, respeitando o padrão do projeto.

## 4. Proteção contra gravações concorrentes da conta

### `model/Usuario.java`
- Restaurado o campo gerenciado pelo JPA:

```java
@Version
private Long versaoConta;
```

- Adicionados `getVersaoConta()` e `setVersaoConta(Long)`.
- O campo não foi incluído nos DTOs públicos.
- O `versao` de `DefaultEntity` foi mantido como atributo comum; o controle otimista fica
  concentrado em `Usuario`.

## 5. Testes

### Testes unitários ajustados
- `src/test/java/org/acme/resource/MosquetaoResourceTest.java`
  - Construtor de `MosquetaoDTO` atualizado para os seis novos campos de id.
  - Novo teste garante que, quando id e objeto aninhado são enviados, o mapper usa a referência por
    id.
- `src/test/java/org/acme/service/MosquetaoServiceImplTest.java`
  - O repositório falso passou a implementar `resolverReferencia`, permitindo testar `create` e
    `update` sem `EntityManager`.
- Os demais testes de recurso e serviço continuam compilando e passando com os DTOs de resposta que
  agora incluem `id`.

### `src/test/java/org/acme/resource/FluxoPostgresTest.java`
Foram adicionados dois cenários de integração:

1. `administraOsSeteCrudsAdministrativos`
   - autentica como administrador;
   - executa `POST`, `GET`, `PUT` e `DELETE` nos sete recursos;
   - usa o id retornado pelo `POST`;
   - confere o cabeçalho `Location`;
   - confere `404` ao consultar, editar ou excluir depois da exclusão;
   - cadastra mosquetão com ids de entidades existentes;
   - cadastra mosquetão com marca aninhada e confere o id gerado;
   - verifica os seis filtros de mosquetão por id;
   - verifica `400` para preço negativo e para preço com mais de duas casas decimais;
   - verifica `404` para id relacionado inexistente.

2. `protegeAGravacaoConcorrenteDaConta`
   - lê a conta em uma transação/persistence context;
   - confirma uma alteração em outra transação;
   - tenta gravar a leitura desatualizada;
   - confirma a rejeição com `OptimisticLockException` e verifica que a alteração já confirmada
     permanece salva.

## 6. Documentação

### `README.md`
Foi acrescentada a seção **Contrato dos CRUDs administrativos**, descrevendo:

- `201` e `Location` no `POST`;
- `204` no `PUT` e no `DELETE`;
- `404` para id inexistente;
- `400` para corpo/campos inválidos;
- presença do `id` nos DTOs de resposta;
- aceitação de referências do mosquetão por id ou por objeto aninhado, com precedência do id;
- persistência de objeto aninhado sem id na mesma transação;
- validação de preço com até duas casas decimais;
- versão otimista da conta.

## 7. Verificação executada

Com o PostgreSQL local descartável `montanhismobd_test`:

```powershell
.\mvnw.cmd package '-Dmontanhismo.test.postgres=true' '-D%test.quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/montanhismobd_test'
```

Resultado final: **107 testes, 0 falhas, 0 erros e 0 testes ignorados**, incluindo os testes HTTP com
PostgreSQL.
