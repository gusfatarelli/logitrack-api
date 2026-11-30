package br.com.fatarelli.logitrack.carga;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Teste de ponta a ponta: sobe a aplicação inteira com H2, faz login de verdade
 * e chama os endpoints como o painel faria.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CargaApiIntegracaoTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    private String token;

    @BeforeEach
    void login() throws Exception {
        String resposta = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "operador@logitrack.dev", "senha": "logitrack123"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        token = "Bearer " + mapper.readTree(resposta).get("token").asText();
    }

    @Test
    void semTokenRetorna401() throws Exception {
        mvc.perform(get("/api/cargas")).andExpect(status().isUnauthorized());
    }

    @Test
    void senhaErradaRetorna401() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "operador@logitrack.dev", "senha": "errada"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("E-mail ou senha incorretos"));
    }

    @Test
    void fluxoCompletoDeUmaCarga() throws Exception {
        String previsao = LocalDate.now().plusDays(3).toString();

        String criada = mvc.perform(post("/api/cargas")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"origem": "Campinas/SP", "destino": "Curitiba/PR", "pesoKg": 750.5,
                                 "transportadora": "Rota Sul Cargas", "previsaoEntrega": "%s"}
                                """.formatted(previsao)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("AGUARDANDO_COLETA"))
                .andReturn().getResponse().getContentAsString();

        String codigo = mapper.readTree(criada).get("codigo").asText();

        mvc.perform(patch("/api/cargas/{codigo}/status", codigo)
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "EM_TRANSITO", "local": "Campinas/SP", "observacao": "Coletada"}
                                """))
                .andExpect(status().isCreated());

        // pular direto de EM_TRANSITO pra ENTREGUE não pode
        mvc.perform(patch("/api/cargas/{codigo}/status", codigo)
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "ENTREGUE"}
                                """))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(get("/api/cargas/{codigo}/eventos", codigo).header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].local").value("Campinas/SP"));

        String lista = mvc.perform(get("/api/cargas")
                        .param("status", "EM_TRANSITO")
                        .param("transportadora", "rota sul")
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode conteudo = mapper.readTree(lista).get("content");
        org.assertj.core.api.Assertions.assertThat(conteudo).isNotEmpty();
    }

    @Test
    void camposObrigatoriosSaoValidados() throws Exception {
        mvc.perform(post("/api/cargas")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"origem": "", "pesoKg": -1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.origem").exists())
                .andExpect(jsonPath("$.campos.pesoKg").value("o peso precisa ser maior que zero"));
    }

    @Test
    void kpisRespondem() throws Exception {
        mvc.perform(get("/api/kpis").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taxaEntregaNoPrazo").exists());
    }
}
