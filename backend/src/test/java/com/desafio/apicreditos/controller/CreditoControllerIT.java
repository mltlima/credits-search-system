package com.desafio.apicreditos.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(scripts = "/sql/insert_creditos.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/clean_creditos.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class CreditoControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Deve retornar creditos por numero de NFSe")
    void deveListarCreditosPorNfse() throws Exception {
        mockMvc.perform(get("/api/creditos/{nfse}", "7891011")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].numeroNfse").value("7891011"))
                .andExpect(jsonPath("$[0].numeroCredito", notNullValue()));
    }

    @Test
    @DisplayName("Deve aceitar DTO de consulta com validacao")
    void deveConsultarViaDtoComValidacao() throws Exception {
        mockMvc.perform(post("/api/creditos/consulta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroNfse\":\"7891011\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].numeroNfse").value("7891011"));
    }

    @Test
    @DisplayName("Deve rejeitar DTO invalido")
    void deveRejeitarDtoInvalido() throws Exception {
        mockMvc.perform(post("/api/creditos/consulta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroNfse\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("numeroNfse é obrigatório"));
    }

    @Test
    @DisplayName("Deve retornar credito especifico por numero")
    void deveBuscarCreditoPorNumero() throws Exception {
        mockMvc.perform(get("/api/creditos/credito/{numero}", "123456")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroCredito").value("123456"))
                .andExpect(jsonPath("$.valorIssqn").value(1500.75));
    }

    @Test
    @DisplayName("Deve retornar 404 quando credito nao encontrado")
    void deveRetornar404QuandoCreditoNaoExiste() throws Exception {
        mockMvc.perform(get("/api/creditos/credito/{numero}", "999999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
