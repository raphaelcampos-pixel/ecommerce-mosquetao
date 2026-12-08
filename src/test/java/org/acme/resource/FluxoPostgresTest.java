package org.acme.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.acme.model.Usuario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import io.quarkus.mailer.MockMailbox;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.OptimisticLockException;

@QuarkusTest
@TestProfile(FluxoPostgresTest.Config.class)
@EnabledIfSystemProperty(named = "montanhismo.test.postgres", matches = "true")
class FluxoPostgresTest {

    private static final String SENHA_TESTE = "SomenteParaTeste!01";
    private static final String SENHA_ADMIN = "12345678";
    private static final Map<String, String> ENDERECO = Map.of(
            "cep", "77000-000", "logradouro", "Rua de Teste", "bairro", "Centro");

    @Inject
    MockMailbox caixa;

    @Inject
    EntityManagerFactory entityManagerFactory;

    @Inject
    EntityManager entityManager;

    @Test
    void protegeAsComprasEAprovaApenasUmaTentativa() throws Exception {
        given().get("/mosquetao").then().statusCode(401);
        var admin = login("admin", SENHA_ADMIN);
        autenticado(admin).get("/mosquetao").then().statusCode(200);

        given().queryParam("nome", "Petzl").get("/catalogo/mosquetoes").then()
                .statusCode(200).body("id", containsInAnyOrder(1, 2));
        var produto = given().get("/catalogo/mosquetoes/1").then().statusCode(200).extract().jsonPath();
        var preco = new BigDecimal(produto.getString("preco"));
        var total = preco.multiply(BigDecimal.TWO).add(new BigDecimal("9.50"));

        var cliente = cadastrar("comprador", "10000000001", false);
        var outro = cadastrar("outra", "10000000002", true);
        autenticado(cliente).get("/mosquetao").then().statusCode(403);
        autenticado(cliente).get("/conta/enderecos").then().statusCode(200).body("size()", equalTo(0));
        int endereco = autenticado(cliente).body(ENDERECO).post("/conta/enderecos")
                .then().statusCode(201).extract().path("id");
        int enderecoAlheio = autenticado(outro).get("/conta/enderecos")
                .then().statusCode(200).extract().path("[0].id");
        autenticado(cliente).get("/conta/enderecos/{id}", enderecoAlheio).then().statusCode(404);

        autenticado(cliente).put("/conta/lista-desejos/1").then().statusCode(204);
        autenticado(cliente).put("/conta/lista-desejos/1").then().statusCode(204);
        autenticado(cliente).get("/conta/lista-desejos").then().statusCode(200).body("id", equalTo(List.of(1)));
        autenticado(outro).get("/conta/lista-desejos").then().statusCode(200).body("size()", equalTo(0));
        autenticado(cliente).delete("/conta/lista-desejos/1").then().statusCode(204);

        var itens = List.of(Map.of("mosquetaoId", 1, "quantidade", 2));
        autenticado(cliente).body(Map.of("enderecoId", enderecoAlheio, "itens", itens))
                .post("/conta/pedidos").then().statusCode(400);
        var pedido = autenticado(cliente).body(Map.of("enderecoId", endereco, "itens", itens))
                .post("/conta/pedidos").then().statusCode(201).extract().jsonPath();
        int id = pedido.getInt("id");
        assertEquals(0, total.compareTo(new BigDecimal(pedido.getString("precoTotal"))));
        autenticado(cliente).get("/conta/pedidos").then().statusCode(200).body("id", equalTo(List.of(id)));
        autenticado(outro).get("/conta/pedidos/{id}", id).then().statusCode(404);
        autenticado(outro).body(Map.of("metodo", "PIX")).post("/conta/pedidos/{id}/pagamento", id)
                .then().statusCode(404);

        int pix = tentativa(cliente, id, Map.of("metodo", "PIX"), total);
        int boleto = tentativa(cliente, id, Map.of("metodo", "BOLETO"), total);
        tentativa(cliente, id, Map.of("metodo", "CARTAO", "bandeira", "Visa", "parcelas", 2), total);
        int item = pedido.getInt("itens[0].id");

        var primeira = CompletableFuture.supplyAsync(() -> aprovar(admin, pix));
        var segunda = CompletableFuture.supplyAsync(() -> aprovar(admin, boleto));
        assertEquals(List.of(200, 409),
                List.of(primeira.get(15, TimeUnit.SECONDS), segunda.get(15, TimeUnit.SECONDS))
                        .stream().sorted().toList());
        autenticado(cliente).get("/conta/pedidos/{id}", id).then().statusCode(200)
                .body("pago", equalTo(true))
                .body("pagamentos.statusPg.label", containsInAnyOrder("Aprovado", "Vencido", "Vencido"));
        autenticado(admin).delete("/pedido/{id}", id).then().statusCode(409);
        autenticado(admin).delete("/itempedido/{id}", item).then().statusCode(409);
    }

    @Test
    void adminTambemUsaListaDeDesejosEEnderecosParaComprar() {
        var admin = login("admin", SENHA_ADMIN);

        autenticado(admin).put("/conta/lista-desejos/2").then().statusCode(204);
        autenticado(admin).get("/conta/lista-desejos").then().statusCode(200).body("id", hasItem(2));
        autenticado(admin).delete("/conta/lista-desejos/2").then().statusCode(204);

        int endereco = autenticado(admin).body(ENDERECO).post("/conta/enderecos")
                .then().statusCode(201).extract().path("id");
        var pedido = autenticado(admin)
                .body(Map.of("enderecoId", endereco,
                        "itens", List.of(Map.of("mosquetaoId", 2, "quantidade", 1))))
                .post("/conta/pedidos").then().statusCode(201).extract().jsonPath();
        int id = pedido.getInt("id");
        autenticado(admin).get("/conta/pedidos/{id}", id).then().statusCode(200).body("id", equalTo(id));
        tentativa(admin, id, Map.of("metodo", "BOLETO"), new BigDecimal(pedido.getString("precoTotal")));
    }

    @Test
    void alteraPerfilESenhaERedefineComCodigoDeUsoUnico() throws InterruptedException {
        var token = cadastrar("perfil", "10000000003", false);
        String email = "perfil.novo@example.test";
        autenticado(token).body(Map.of("login", "perfil-novo", "nome", "Nome Atualizado", "email", email))
                .put("/conta/perfil").then().statusCode(200).body("email", equalTo(email));
        autenticado(token).get("/conta/perfil").then().statusCode(200).body("nome", equalTo("Nome Atualizado"));
        autenticado(token).body(Map.of("senhaAtual", SENHA_TESTE, "novaSenha", "Alterada!2026"))
                .put("/conta/senha").then().statusCode(204);
        login("perfil-novo", "Alterada!2026");

        json().body(Map.of("email", email)).post("/conta/recuperar-senha").then().statusCode(202);
        var mensagens = caixa.getMailsSentTo(email);
        for (int i = 0; i < 30 && mensagens.isEmpty(); i++) {
            Thread.sleep(100);
            mensagens = caixa.getMailsSentTo(email);
        }
        assertEquals(1, mensagens.size());
        String codigo = mensagens.getFirst().getText().lines().filter(linha -> linha.matches("[A-Za-z0-9_-]{43}"))
                .findFirst().orElseThrow();
        var redefinicao = Map.of("token", codigo, "novaSenha", "Redefinida!2026");
        json().body(redefinicao).post("/conta/redefinir-senha").then().statusCode(204);
        json().body(redefinicao).post("/conta/redefinir-senha").then().statusCode(400);
        login("perfil-novo", "Redefinida!2026");
    }

    @Test
    void administraOsSeteCrudsAdministrativos() {
        var admin = login("admin", SENHA_ADMIN);

        var marca = new LinkedHashMap<String, Object>();
        marca.put("nome", "Marca CRUD");
        var marcaEditada = new LinkedHashMap<>(marca);
        marcaEditada.put("nome", "Marca CRUD editada");
        exercitarCrud(admin, "/marca", marca, marcaEditada, "nome", "Marca CRUD editada");

        var norma = new LinkedHashMap<String, Object>();
        norma.put("codigo", "CRUD 001");
        var normaEditada = new LinkedHashMap<>(norma);
        normaEditada.put("codigo", "CRUD 002");
        exercitarCrud(admin, "/norma", norma, normaEditada, "codigo", "CRUD 002");

        var fornecedor = new LinkedHashMap<String, Object>();
        fornecedor.put("nome", "Fornecedor CRUD");
        fornecedor.put("cnpj", "12345678000199");
        fornecedor.put("telefone", "11999999999");
        var fornecedorEditado = new LinkedHashMap<>(fornecedor);
        fornecedorEditado.put("nome", "Fornecedor CRUD editado");
        exercitarCrud(admin, "/fornecedor", fornecedor, fornecedorEditado, "nome", "Fornecedor CRUD editado");

        var formato = new LinkedHashMap<String, Object>();
        formato.put("nome", "Formato CRUD");
        formato.put("geometria", "D");
        formato.put("cargaDeRuptura", 100);
        formato.put("prazoDeValidade", 10);
        formato.put("peso", 1.5);
        formato.put("preco", 10.0);
        var formatoEditado = new LinkedHashMap<>(formato);
        formatoEditado.put("nome", "Formato CRUD editado");
        exercitarCrud(admin, "/formato", formato, formatoEditado, "nome", "Formato CRUD editado");

        var gatilho = new LinkedHashMap<String, Object>();
        gatilho.put("nome", "Gatilho CRUD");
        gatilho.put("espessuraGatilho", 1.0);
        gatilho.put("tipoAbertura", "Manual");
        gatilho.put("cargaDeRuptura", 100);
        gatilho.put("prazoDeValidade", 10);
        gatilho.put("peso", 1.0);
        gatilho.put("preco", 10.0);
        var gatilhoEditado = new LinkedHashMap<>(gatilho);
        gatilhoEditado.put("nome", "Gatilho CRUD editado");
        exercitarCrud(admin, "/gatilho", gatilho, gatilhoEditado, "nome", "Gatilho CRUD editado");

        var trava = new LinkedHashMap<String, Object>();
        trava.put("nome", "Trava CRUD");
        trava.put("numeroPassos", 2);
        trava.put("cargaDeRuptura", 100);
        trava.put("prazoDeValidade", 10);
        trava.put("peso", 1.0);
        trava.put("preco", 10.0);
        var travaEditada = new LinkedHashMap<>(trava);
        travaEditada.put("nome", "Trava CRUD editada");
        exercitarCrud(admin, "/trava-seguranca", trava, travaEditada, "nome", "Trava CRUD editada");

        var mosquetao = criacaoMosquetao();
        var mosquetaoEditado = new LinkedHashMap<>(mosquetao);
        mosquetaoEditado.put("nome", "Mosq. novo");
        exercitarCrud(admin, "/mosquetao", mosquetao, mosquetaoEditado, "nome", "Mosq. novo");

        var comMarcaAninhada = criacaoMosquetao();
        comMarcaAninhada.remove("marcaId");
        comMarcaAninhada.put("marca", Map.of("nome", "Marca Criada Junto"));
        var criado = autenticado(admin).body(comMarcaAninhada).post("/mosquetao").then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("marcaId", notNullValue())
                .body("marca", equalTo("Marca Criada Junto"))
                .extract();
        int id = criado.path("id");

        autenticado(admin).get("/mosquetao/mosquetao/formato/{id}", 1).then().statusCode(200)
                .body("id", hasItem(1));
        autenticado(admin).get("/mosquetao/mosquetao/travaSeguranca/{id}", 4).then().statusCode(200)
                .body("id", hasItem(1));
        autenticado(admin).get("/mosquetao/mosquetao/gatilho/{id}", 7).then().statusCode(200)
                .body("id", hasItem(1));
        autenticado(admin).get("/mosquetao/mosquetao/marca/{id}", 1).then().statusCode(200)
                .body("id", hasItem(1));
        autenticado(admin).get("/mosquetao/mosquetao/norma/{id}", 1).then().statusCode(200)
                .body("id", hasItem(1));
        autenticado(admin).get("/mosquetao/mosquetao/fornecedor/{id}", 1).then().statusCode(200)
                .body("id", hasItem(1));

        autenticado(admin).delete("/mosquetao/{id}", id).then().statusCode(204);

        var precoNegativo = criacaoMosquetao();
        precoNegativo.put("preco", -1.0);
        autenticado(admin).body(precoNegativo).post("/mosquetao").then().statusCode(400);

        var precoComTresCasas = criacaoMosquetao();
        precoComTresCasas.put("preco", new BigDecimal("129.999"));
        autenticado(admin).body(precoComTresCasas).post("/mosquetao").then().statusCode(400);

        var referenciaInexistente = criacaoMosquetao();
        referenciaInexistente.put("formatoId", 9999);
        autenticado(admin).body(referenciaInexistente).post("/mosquetao").then().statusCode(404);
    }

    @Test
    void protegeAGravacaoConcorrenteDaConta() {
        cadastrar("concorrente", "10000000004", false);

        Long id;
        Usuario antigo;
        try (EntityManager leitura = entityManagerFactory.createEntityManager()) {
            id = leitura.createQuery(
                    "select u.id from Usuario u where u.login = :login", Long.class)
                    .setParameter("login", "concorrente")
                    .getSingleResult();
            antigo = leitura.find(Usuario.class, id);
        }

        QuarkusTransaction.requiringNew().run(() -> {
            Usuario atual = entityManager.find(Usuario.class, id);
            atual.setNome("Nome confirmado");
        });

        Exception falha = assertThrows(Exception.class, () -> QuarkusTransaction.requiringNew().run(() -> {
            entityManager.merge(antigo);
            entityManager.flush();
        }));
        assertTrue(falha instanceof OptimisticLockException
                        || falha.getCause() instanceof OptimisticLockException,
                "A gravacao desatualizada deveria falhar com OptimisticLockException: " + falha);

        try (EntityManager leitura = entityManagerFactory.createEntityManager()) {
            assertEquals("Nome confirmado", leitura.find(Usuario.class, id).getNome());
        }
    }

    private static Map<String, Object> criacaoMosquetao() {
        var dados = new LinkedHashMap<String, Object>();
        dados.put("nome", "Mosq. CRUD");
        dados.put("preco", 129.90);
        dados.put("material", Map.of("id", 1));
        dados.put("modalidade", "ALPINISMO");
        dados.put("formatoId", 1);
        dados.put("travaSegurancaId", 4);
        dados.put("gatilhoId", 7);
        dados.put("marcaId", 1);
        dados.put("normaId", 1);
        dados.put("fornecedorId", 1);
        return dados;
    }

    private static void exercitarCrud(String token, String recurso, Map<String, ?> criacao,
            Map<String, ?> edicao, String campo, Object esperado) {
        var criado = autenticado(token).body(criacao).post(recurso).then()
                .statusCode(201)
                .body("id", notNullValue())
                .extract();
        int id = criado.path("id");
        String location = criado.header("Location");
        assertTrue(location != null && location.endsWith(recurso + "/" + id),
                "Location deveria apontar para o recurso criado: " + location);

        autenticado(token).get(location).then().statusCode(200).body("id", equalTo(id));
        autenticado(token).body(edicao).put(location).then().statusCode(204);
        autenticado(token).get(location).then().statusCode(200).body(campo, equalTo(esperado));
        autenticado(token).delete(location).then().statusCode(204);
        autenticado(token).get(location).then().statusCode(404);
        autenticado(token).body(edicao).put(location).then().statusCode(404);
        autenticado(token).delete(location).then().statusCode(404);
    }

    private static int tentativa(String token, int id, Map<String, ?> dados, BigDecimal total) {
        var pagamento = autenticado(token).body(dados).post("/conta/pedidos/{id}/pagamento", id).then()
                .statusCode(201).body("statusPg.label", equalTo("Pendente")).extract().jsonPath();
        assertEquals(0, total.compareTo(new BigDecimal(pagamento.getString("valor"))));
        return pagamento.getInt("id");
    }

    private static int aprovar(String admin, int id) {
        return autenticado(admin).queryParam("statusPg", "APROVADO").patch("/pagamento/{id}/status", id).statusCode();
    }

    private static String cadastrar(String login, String cpf, boolean completo) {
        var dados = new java.util.HashMap<String, Object>(Map.of(
                "login", login, "nome", "Conta de Teste", "cpf", cpf,
                "email", login + "@example.test", "senha", SENHA_TESTE));
        if (completo) {
            dados.put("enderecos", List.of(ENDERECO));
        }
        json().body(dados).post("/conta/cadastro/" + (completo ? "completo" : "simples"))
                .then().statusCode(201);
        return login(login, SENHA_TESTE);
    }

    private static String login(String login, String senha) {
        return json().body(Map.of("login", login, "senha", senha)).post("/conta/login")
                .then().statusCode(200).extract().path("token");
    }

    private static RequestSpecification autenticado(String token) {
        return json().auth().oauth2(token);
    }

    private static RequestSpecification json() {
        return given().contentType(ContentType.JSON);
    }

    public static class Config implements QuarkusTestProfile {

        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of(
                    "montanhismo.admin.email", "admin@example.test",
                    "montanhismo.admin.senha", SENHA_TESTE,
                    "montanhismo.admin.cpf", "10000000000",
                    "montanhismo.checkout.frete", "9.50",
                    "quarkus.hibernate-orm.log.sql", "false");
        }
    }
}
