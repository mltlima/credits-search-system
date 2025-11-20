package com.desafio.apicreditos.service;

import com.desafio.apicreditos.domain.Credito;
import com.desafio.apicreditos.dto.CreditoDTO;
import com.desafio.apicreditos.repository.CreditoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CreditoService {

    @Autowired
    private CreditoRepository repository;

    @Autowired
    private NotificacaoProducer notificacaoProducer;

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
                .orElseThrow(() -> new RuntimeException("Crédito não encontrado: " + numeroCredito));

        return new CreditoDTO(credito);
    }
}