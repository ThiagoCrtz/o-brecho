package br.org.ang.brechojpa;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:brecho_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMINISTRADOR")
class BrechoIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired DataSource dataSource;

    private JsonNode read(String path) throws Exception {
        return json.readTree(mvc.perform(get(path))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray());
    }

    private JsonNode create(String path, Object body) throws Exception {
        return json.readTree(mvc.perform(post(path).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsBytes(body)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsByteArray());
    }

    private String id(JsonNode n) {
        return n.get("id").asText();
    }

    private String admin() throws Exception {
        for (JsonNode f : read("/api/equipe")) {
            if (f.get("perfil").asText().equals("ADMINISTRADOR")) {
                return id(f);
            }
        }
        throw new AssertionError("Seed sem administrador");
    }

    private Map<String, Object> peca(String nome) {
        return Map.of("nome", nome, "descricao", "Teste", "tamanho", "M", "marca", "Sem marca",
                "condicao", "BOM", "observacoes", "");
    }

    @Test
    void frontendIsServed() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/app.js")).andExpect(status().isOk());
        mvc.perform(get("/style.css")).andExpect(status().isOk());
    }

    @Test
    void seedAndHealth() throws Exception {
        mvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/api/doacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].produtos").isArray());
        mvc.perform(get("/api/vendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].pagamento.metodo").value("PIX"));

        // O seeding cobre os quatro estados do produto, úteis na inspeção do H2.
        JsonNode produtos = read("/api/produtos");
        List<String> status = new java.util.ArrayList<>();
        produtos.forEach(p -> status.add(p.get("status").asText()));
        assertTrue(status.containsAll(List.of("PENDENTE", "DISPONIVEL", "VENDIDO", "DESCARTADO")),
                "Status presentes: " + status);
    }

    @Test
    void esquemaTemTabelasEForeignKeys() throws Exception {
        List<String> tabelas = jdbc.queryForList(
                "select table_name from information_schema.tables " +
                        "where table_schema='PUBLIC' and table_type='BASE TABLE'", String.class);
        assertTrue(tabelas.containsAll(List.of("CATEGORIAS", "CLIENTES", "DOACOES", "FUNCIONARIOS",
                "ITENS_VENDA", "PAGAMENTOS", "PRODUTOS", "VENDAS")), "Tabelas: " + tabelas);

        List<String> fks = new java.util.ArrayList<>();
        try (var conexao = dataSource.getConnection()) {
            var meta = conexao.getMetaData();
            for (String tabela : List.of("DOACOES", "PRODUTOS", "VENDAS", "ITENS_VENDA", "PAGAMENTOS")) {
                try (var rs = meta.getImportedKeys(null, "PUBLIC", tabela)) {
                    while (rs.next()) {
                        fks.add(tabela + "." + rs.getString("FKCOLUMN_NAME")
                                + "->" + rs.getString("PKTABLE_NAME"));
                    }
                }
            }
        }
        assertTrue(fks.containsAll(List.of(
                "DOACOES.RECEBIDA_POR_ID->FUNCIONARIOS",
                "PRODUTOS.DOACAO_ID->DOACOES",
                "PRODUTOS.CATEGORIA_ID->CATEGORIAS",
                "VENDAS.CLIENTE_ID->CLIENTES",
                "VENDAS.FUNCIONARIO_ID->FUNCIONARIOS",
                "ITENS_VENDA.VENDA_ID->VENDAS",
                "ITENS_VENDA.PRODUTO_ID->PRODUTOS",
                "PAGAMENTOS.VENDA_ID->VENDAS"
        )), "FKs encontradas: " + fks);
    }

    @Test
    void categoriaCrudAndValidation() throws Exception {
        JsonNode c = create("/api/categorias", Map.of("nome", "Acessórios teste", "descricao", "Teste"));
        String id = id(c);

        mvc.perform(get("/api/categorias/{id}", id)).andExpect(status().isOk());
        mvc.perform(put("/api/categorias/{id}", id).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Bolsas teste\",\"descricao\":\"Atualizado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Bolsas teste"));
        mvc.perform(post("/api/categorias").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"descricao\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").value("Informe o nome da categoria."));
        mvc.perform(delete("/api/categorias/{id}", id).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/categorias/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void funcionarioCrudEAProtecaoDoUltimoAdministrador() throws Exception {
        JsonNode criado = create("/api/equipe",
                Map.of("nome", "Atendente teste", "perfil", "ATENDENTE", "ativo", true));
        String id = id(criado);

        mvc.perform(get("/api/equipe/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil").value("ATENDENTE"))
                .andExpect(jsonPath("$.ativo").value(true));

        mvc.perform(put("/api/equipe/{id}", id).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Atendente editado\",\"perfil\":\"TRIAGEM\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Atendente editado"))
                .andExpect(jsonPath("$.perfil").value("TRIAGEM"))
                .andExpect(jsonPath("$.ativo").value(true));

        mvc.perform(delete("/api/equipe/{id}", id).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/equipe/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        mvc.perform(post("/api/equipe").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"perfil\":\"ATENDENTE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").exists());

        // O único administrador ativo do seed não pode ser arquivado nem rebaixado.
        String admin = admin();
        mvc.perform(delete("/api/equipe/{id}", admin).with(csrf())).andExpect(status().isConflict());
        mvc.perform(put("/api/equipe/{id}", admin).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Administrador Demo\",\"perfil\":\"TRIAGEM\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void errosDeJsonEParametrosInvalidos() throws Exception {
        mvc.perform(post("/api/categorias").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("JSON inválido"));

        mvc.perform(post("/api/categorias").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"X\",\"descricao\":\"\",\"campoInexistente\":1}"))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/api/produtos/nao-e-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Valor inválido para o parâmetro 'id'."));

        mvc.perform(get("/api/produtos?status=INVALIDO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Valor inválido para o parâmetro 'status'."));
    }

    @Test
    void doacaoProdutoVendaPagamentoEIntegridade() throws Exception {
        JsonNode c = create("/api/categorias", Map.of("nome", "Categoria fluxo", "descricao", ""));
        JsonNode cliente = create("/api/clientes", Map.of("nome", "Cliente fluxo",
                "telefone", "15999990002", "email", "fluxo@example.test", "observacoes", ""));
        JsonNode d = create("/api/doacoes", Map.of("origem", "Fluxo teste", "observacoes", "",
                "recebidaPorId", admin(), "produtos", List.of(peca("Blusa teste"))));
        String p = id(d.get("produtos").get(0));

        mvc.perform(get("/api/doacoes/{id}/produtos", id(d)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(p));

        Map<String, Object> venda = Map.of("clienteId", id(cliente), "funcionarioId", admin(),
                "produtoIds", List.of(p), "metodo", "PIX");

        // Peça ainda PENDENTE não pode ser vendida.
        mvc.perform(post("/api/vendas").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsBytes(venda)))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/triagens/{id}/aprovar", p).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsBytes(Map.of("categoriaId", id(c),
                                "preco", 35.50, "localizacao", "Arara teste"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISPONIVEL"));

        mvc.perform(get("/api/categorias/{id}/produtos", id(c)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(p));

        JsonNode v = create("/api/vendas", venda);
        mvc.perform(get("/api/vendas/{id}", id(v)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(35.5))
                .andExpect(jsonPath("$.itens[0].produtoId").value(p))
                .andExpect(jsonPath("$.pagamento.valor").value(35.5));
        mvc.perform(get("/api/clientes/{id}/vendas", id(cliente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id(v)));
        mvc.perform(get("/api/produtos/{id}", p))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VENDIDO"));

        // Venda repetida, exclusão de vínculos e exclusão de peça vendida são bloqueadas.
        mvc.perform(post("/api/vendas").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsBytes(venda)))
                .andExpect(status().isConflict());
        mvc.perform(delete("/api/categorias/{id}", id(c)).with(csrf())).andExpect(status().isConflict());
        mvc.perform(delete("/api/doacoes/{id}", id(d)).with(csrf())).andExpect(status().isConflict());
        mvc.perform(delete("/api/produtos/{id}", p).with(csrf())).andExpect(status().isConflict());

        mvc.perform(delete("/api/clientes/{id}", id(cliente)).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/clientes/{id}", id(cliente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));
        mvc.perform(get("/api/clientes/{id}/vendas", id(cliente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id(v)));

        // Cliente arquivado não pode comprar de novo.
        mvc.perform(post("/api/vendas").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsBytes(Map.of("clienteId", id(cliente),
                                "funcionarioId", admin(), "produtoIds", List.of(p), "metodo", "PIX"))))
                .andExpect(status().isConflict());
    }

    @Test
    void crudDoacaoEProdutoPendente() throws Exception {
        JsonNode d = create("/api/doacoes", Map.of("origem", "CRUD teste", "observacoes", "",
                "recebidaPorId", admin(), "produtos", List.of(peca("Peça inicial"))));
        String did = id(d);
        String p = id(d.get("produtos").get(0));

        mvc.perform(put("/api/doacoes/{id}", did).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsBytes(Map.of("origem", "Origem atualizada", "observacoes", ""))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.origem").value("Origem atualizada"));

        JsonNode p2 = create("/api/produtos", Map.of("doacaoId", did, "dados", peca("Outra peça")));
        mvc.perform(put("/api/produtos/{id}", id(p2)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsBytes(peca("Peça editada"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Peça editada"));

        mvc.perform(delete("/api/produtos/{id}", p).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(delete("/api/produtos/{id}", id(p2)).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(delete("/api/doacoes/{id}", did).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/doacoes/{id}", did)).andExpect(status().isNotFound());
    }
}
