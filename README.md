# Loja de materiais de montanhismo

API REST em Quarkus com PostgreSQL. A interface do Swagger em desenvolvimento fica em `http://localhost:8080/q/swagger-ui`.

## Rodar em desenvolvimento

Use Java 25. Em um PostgreSQL local, crie o banco `montanhismobd` e configure a conexão com `QUARKUS_DATASOURCE_JDBC_URL`, `QUARKUS_DATASOURCE_USERNAME` e `QUARKUS_DATASOURCE_PASSWORD`. Em desenvolvimento, o Quarkus recria as tabelas ao iniciar e carrega o catálogo de exemplo. Use um banco separado para essa finalidade.

Para criar a conta inicial de login `admin`, defina em conjunto `MONTANHISMO_ADMIN_EMAIL`, `MONTANHISMO_ADMIN_SENHA` e `MONTANHISMO_ADMIN_CPF` (11 dígitos) antes de iniciar. A criação ocorre apenas se a conta ainda não existir. Para testar a recuperação de senha, rode um SMTP de desenvolvimento como Mailpit junto da API.

```powershell
docker run --rm -p 127.0.0.1:1025:1025 -p 127.0.0.1:8025:8025 axllent/mailpit
```

Em outro terminal, inicie a API na pasta do projeto.

```powershell
.\mvnw.cmd quarkus:dev
```

O Mailpit mostra as mensagens em `http://localhost:8025`. Em Linux ou macOS, use `./mvnw`. O Quarkus gera chaves JWT automaticamente em desenvolvimento e teste. Para rodar o pacote fora desses perfis, configure `SMALLRYE_JWT_SIGN_KEY_LOCATION`, `MP_JWT_VERIFY_PUBLICKEY_LOCATION` e o servidor SMTP.

## Rotas para demonstrar

| Recurso | Rotas | Acesso |
|---|---|---|
| Vitrine | `GET /catalogo/mosquetoes?nome=Petzl`, `GET /catalogo/mosquetoes/{id}` | Público |
| Cadastros | `POST /conta/cadastro/simples`, `POST /conta/cadastro/completo` | Público |
| Login | `POST /conta/login` | Público |
| Perfil e senha | `GET /conta/perfil`, `PUT /conta/perfil`, `PUT /conta/senha` | JWT da conta |
| Recuperação | `POST /conta/recuperar-senha`, `POST /conta/redefinir-senha` | Público, com código de uso único no e-mail |
| Lista de desejos | `GET /conta/lista-desejos`, `PUT /conta/lista-desejos/{id}`, `DELETE /conta/lista-desejos/{id}` | Cliente ou administrador |
| Endereços | `GET /conta/enderecos`, `GET /conta/enderecos/{id}`, `POST /conta/enderecos` | Cliente ou administrador |
| Compras e histórico | `POST /conta/pedidos`, `GET /conta/pedidos`, `GET /conta/pedidos/{id}` | Cliente ou administrador |
| Tentativa de pagamento | `POST /conta/pedidos/{id}/pagamento` | Cliente ou administrador |
| Criação de usuário com perfil | `POST /usuario/perfil/{perfil}` (`BASICO`, `TECNICO` ou `ADMIN`) | Administrador |
| CRUDs administrativos e aprovação | `/mosquetao`, `/marca`, `/formato`, `/fornecedor`, `/norma` e demais recursos administrativos. `PATCH /pagamento/{id}/status?statusPg=APROVADO` aprova uma tentativa. | Administrador |

O cadastro simples usa `login`, `senha`, `nome`, `cpf` e `email`. O completo inclui uma lista `enderecos` com pelo menos um item. Cada endereço exige `cep`, `logradouro` e `bairro`. Ambos criam uma conta `BASICO`. Envie o campo `token` retornado pelo login no cabeçalho `Authorization: Bearer <token>` das rotas protegidas. Os CRUDs registram operação, conta e status HTTP nos logs da aplicação.

## Checkout

1. Cadastre um endereço próprio ou use um endereço do cadastro completo.
2. Envie ao pedido o corpo `{"enderecoId":1,"itens":[{"mosquetaoId":1,"quantidade":2}]}`. A API usa o preço do catálogo e o frete configurado no servidor. `MONTANHISMO_CHECKOUT_FRETE` define o valor fixo e tem padrão `0.00` para desenvolvimento.
3. Crie uma tentativa com `{"metodo":"PIX"}`, `{"metodo":"BOLETO"}` ou `{"metodo":"CARTAO","bandeira":"Visa","parcelas":2}`.
4. Entre como administrador e aprove uma das tentativas. Ela passa de `PENDENTE` para `APROVADO`. As outras tentativas pendentes do mesmo pedido passam para `VENCIDO`. A API rejeita alterações e exclusões do pedido pago.

Os pagamentos são simulados. O histórico inclui itens, tentativas e a indicação de pagamento aprovado.

## Testes

`mvnw.cmd test` executa os testes unitários. Para incluir os testes HTTP com PostgreSQL, configure um **banco descartável e vazio** e ajuste a URL e as credenciais no comando.

```powershell
.\mvnw.cmd test '-Dmontanhismo.test.postgres=true' '-D%test.quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/montanhismobd_test'
```

A integração recria as tabelas desse banco. O fluxo de recuperação usa uma caixa de e-mail simulada nos testes.

## Contrato dos CRUDs administrativos

Os recursos `/mosquetao`, `/marca`, `/formato`, `/fornecedor`, `/norma`, `/gatilho` e `/trava-seguranca` exigem um JWT com perfil `ADMIN`.

- `POST /recurso` responde `201`, devolve o registro criado com `id` e envia o cabeçalho `Location: /recurso/{id}`.
- `PUT /recurso/{id}` responde `204` quando a atualização é aceita e `404` quando o id não existe.
- `DELETE /recurso/{id}` responde `204`; depois da exclusão, consultar, editar ou excluir novamente responde `404`.
- Corpo ausente, campo obrigatório ausente ou valor inválido responde `400` com Problem Details e a lista `violations`.
- Os DTOs de resposta incluem `id` e os demais campos do registro.

`POST /usuario/perfil/{perfil}` cria uma conta já com o perfil informado no caminho (`BASICO`, `TECNICO`, `ADMIN`, o label ou o id numérico). O corpo usa os mesmos campos do cadastro administrativo (`login`, `senha`, `nome`, `cpf`, `email` e `enderecos` opcionais), sem o campo `perfis`, e a resposta é `201` com o usuário criado. Perfil desconhecido responde `400`.

O cadastro de mosquetão aceita as referências por id (`formatoId`, `travaSegurancaId`, `gatilhoId`, `marcaId`, `normaId`, `fornecedorId`) ou por objeto aninhado (`formato`, `travaSeguranca`, etc.). Quando as duas formas são enviadas, o id tem precedência. Um id relacionado inexistente responde `404`; um objeto aninhado sem id é persistido na mesma transação do mosquetão. O preço deve ser não negativo e ter no máximo duas casas decimais. As associações omitidas ficam nulas.

A conta possui um campo de versão otimista gerenciado pelo JPA. Uma atualização feita a partir de uma leitura desatualizada é rejeitada com `OptimisticLockException`, preservando a alteração já confirmada.
