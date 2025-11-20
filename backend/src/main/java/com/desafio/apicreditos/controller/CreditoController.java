package com.desafio.apicreditos.controller;

import com.desafio.apicreditos.dto.CreditoDTO;
import com.desafio.apicreditos.service.CreditoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/creditos")
@CrossOrigin(origins = "*")
public class CreditoController {

    @Autowired
    private CreditoService service;

    // Endpoint 1: Consult by NFS-e
    // GET http://localhost:8080/api/creditos/{numeroNfse}
    @GetMapping("/{numeroNfse}")
    public ResponseEntity<List<CreditoDTO>> consultarPorNfse(@PathVariable String numeroNfse) {
        log.info("Recebida solicitação de busca por NFS-e: {}", numeroNfse);
        List<CreditoDTO> creditos = service.buscarPorNfse(numeroNfse);
        return ResponseEntity.ok(creditos);
    }

    // Endpoint 2: Detailed Consult by Credit Number
    // GET http://localhost:8080/api/creditos/credito/{numeroCredito}
    @GetMapping("/credito/{numeroCredito}")
    public ResponseEntity<CreditoDTO> consultarPorNumeroCredito(@PathVariable String numeroCredito) {
        log.info("Recebida solicitação de busca por Crédito: {}", numeroCredito);
        try {
            CreditoDTO credito = service.buscarPorNumeroCredito(numeroCredito);
            return ResponseEntity.ok(credito);
        } catch (RuntimeException e) {
            log.warn("Crédito não encontrado: {}", numeroCredito);
            return ResponseEntity.notFound().build();
        }
    }
}