package com.desafio.apicreditos.service;

import com.desafio.apicreditos.domain.Credito;
import com.desafio.apicreditos.dto.CreditoDTO;
import com.desafio.apicreditos.repository.CreditoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // Habilita o Mockito
class CreditoServiceTest {

    @Mock // Cria um "dublê" do Repositório (não conecta no banco real)
    private CreditoRepository repository;

    @InjectMocks // Injeta o dublê dentro do Service que vamos testar
    private CreditoService service;

    private Credito creditoExemplo;

    @BeforeEach
    void setUp() {
        // Prepara um dado falso para usar nos testes
        creditoExemplo = new Credito();
        creditoExemplo.setId(1L);
        creditoExemplo.setNumeroCredito("123456");
        creditoExemplo.setNumeroNfse("7891011");
        creditoExemplo.setDataConstituicao(LocalDate.now());
        creditoExemplo.setValorIssqn(new BigDecimal("100.00"));
        creditoExemplo.setTipoCredito("ISSQN");
        creditoExemplo.setSimplesNacional(true);
        creditoExemplo.setAliquota(new BigDecimal("5.0"));
        creditoExemplo.setValorFaturado(new BigDecimal("2000.00"));
        creditoExemplo.setValorDeducao(BigDecimal.ZERO);
        creditoExemplo.setBaseCalculo(new BigDecimal("2000.00"));
    }

    @Test
    @DisplayName("Deve retornar lista de DTOs quando buscar por NFS-e existente")
    void deveBuscarPorNfseComSucesso() {
        // Cenário (Given)
        when(repository.findByNumeroNfse("7891011")).thenReturn(List.of(creditoExemplo));

        // Ação (When)
        List<CreditoDTO> resultado = service.buscarPorNfse("7891011");

        // Verificação (Then)
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("7891011", resultado.get(0).getNumeroNfse());
        assertEquals("Sim", resultado.get(0).getSimplesNacional()); // Testa a conversão boolean -> String

        verify(repository, times(1)).findByNumeroNfse("7891011");
    }

    @Test
    @DisplayName("Deve retornar DTO quando buscar por Número do Crédito existente")
    void deveBuscarPorNumeroCreditoComSucesso() {
        // Cenário
        when(repository.findByNumeroCredito("123456")).thenReturn(Optional.of(creditoExemplo));

        // Ação
        CreditoDTO resultado = service.buscarPorNumeroCredito("123456");

        // Verificação
        assertNotNull(resultado);
        assertEquals("123456", resultado.getNumeroCredito());
    }

    @Test
    @DisplayName("Deve lançar exceção quando buscar por Crédito inexistente")
    void deveLancarErroQuandoCreditoNaoExiste() {
        // Cenário
        when(repository.findByNumeroCredito("999999")).thenReturn(Optional.empty());

        // Ação & Verificação
        Exception exception = assertThrows(RuntimeException.class, () -> {
            service.buscarPorNumeroCredito("999999");
        });

        assertEquals("Crédito não encontrado: 999999", exception.getMessage());
    }
}