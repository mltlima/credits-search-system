package com.desafio.apicreditos.service;

import com.desafio.apicreditos.domain.Credito;
import com.desafio.apicreditos.dto.CreditoDTO;
import com.desafio.apicreditos.repository.CreditoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CreditoService {

    private final CreditoRepository repository;
    private final NotificacaoProducer notificacaoProducer;

    public CreditoService(CreditoRepository repository, NotificacaoProducer notificacaoProducer) {
        this.repository = repository;
        this.notificacaoProducer = notificacaoProducer;
    }

    @Transactional(readOnly = true)
    public List<CreditoDTO> buscarPorNfse(String numeroNfse) {
        notificacaoProducer.enviarMensagemConsulta("NFS-e", numeroNfse);

        List<Credito> creditos = repository.findByNumeroNfse(numeroNfse);
        return creditos.stream()
                .map(CreditoDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CreditoDTO buscarPorNumeroCredito(String numeroCredito) {
        notificacaoProducer.enviarMensagemConsulta("CREDITO", numeroCredito);

        Credito credito = repository.findByNumeroCredito(numeroCredito)
                .orElseThrow(() -> new EntityNotFoundException("Crédito não encontrado: " + numeroCredito));

        return new CreditoDTO(credito);
    }
}