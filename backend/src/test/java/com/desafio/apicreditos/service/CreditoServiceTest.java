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

@ExtendWith(MockitoExtension.class)
class CreditoServiceTest {

    @Mock
    private CreditoRepository repository;

    @Mock
    private NotificacaoProducer producer;

    @InjectMocks
    private CreditoService service;

    private Credito creditoExemplo;

    @BeforeEach
    void setUp() {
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
    @DisplayName("Deve retornar lista e notificar Kafka ao buscar por NFS-e")
    void deveBuscarPorNfseComSucesso() {
        when(repository.findByNumeroNfse("7891011")).thenReturn(List.of(creditoExemplo));

        List<CreditoDTO> resultado = service.buscarPorNfse("7891011");

        assertNotNull(resultado);
        assertEquals(1, resultado.size());

        verify(producer, times(1)).enviarMensagemConsulta(eq("NFS-e"), eq("7891011"));
    }

    @Test
    @DisplayName("Deve retornar lista vazia mas ainda notificar Kafka")
    void deveBuscarPorNfseRetornandoVazio() {
        when(repository.findByNumeroNfse("000"))
                .thenReturn(List.of());

        List<CreditoDTO> resultado = service.buscarPorNfse("000");

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(producer).enviarMensagemConsulta(eq("NFS-e"), eq("000"));
    }

    @Test
    @DisplayName("Deve retornar DTO e notificar Kafka ao buscar por Crédito")
    void deveBuscarPorNumeroCreditoComSucesso() {
        when(repository.findByNumeroCredito("123456")).thenReturn(Optional.of(creditoExemplo));

        CreditoDTO resultado = service.buscarPorNumeroCredito("123456");

        assertNotNull(resultado);

        verify(producer, times(1)).enviarMensagemConsulta(eq("CREDITO"), eq("123456"));
    }

    @Test
    @DisplayName("Deve notificar Kafka mesmo se não encontrar o crédito (Auditoria de tentativa)")
    void deveLancarErroQuandoCreditoNaoExiste() {
        when(repository.findByNumeroCredito("999999")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            service.buscarPorNumeroCredito("999999");
        });

        verify(producer, times(1)).enviarMensagemConsulta(eq("CREDITO"), eq("999999"));
    }
}