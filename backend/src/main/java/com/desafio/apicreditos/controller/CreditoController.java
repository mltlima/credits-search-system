package com.desafio.apicreditos.controller;

import com.desafio.apicreditos.dto.ConsultaCreditoRequest;
import com.desafio.apicreditos.dto.CreditoDTO;
import com.desafio.apicreditos.service.CreditoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/creditos")
@CrossOrigin(origins = "*")
@Validated
public class CreditoController {

    private final CreditoService service;

    public CreditoController(CreditoService service) {
        this.service = service;
    }

    // Endpoint 1: Consult by NFS-e
    // GET http://localhost:8080/api/creditos/{numeroNfse}
    @GetMapping("/{numeroNfse}")
    public ResponseEntity<List<CreditoDTO>> consultarPorNfse(@PathVariable @NotBlank String numeroNfse) {
        log.info("Recebida solicitação de busca por NFS-e: {}", numeroNfse);
        List<CreditoDTO> creditos = service.buscarPorNfse(numeroNfse);
        return ResponseEntity.ok(creditos);
    }

    // Endpoint 1b: Consult using DTO (allows future filters with Bean Validation)
    @PostMapping("/consulta")
    public ResponseEntity<List<CreditoDTO>> consultar(@Valid @RequestBody ConsultaCreditoRequest request) {
        log.info("Recebida solicitação de busca via DTO por NFS-e: {}", request.numeroNfse());
        List<CreditoDTO> creditos = service.buscarPorNfse(request.numeroNfse());
        return ResponseEntity.ok(creditos);
    }

    // Endpoint 2: Detailed Consult by Credit Number
    // GET http://localhost:8080/api/creditos/credito/{numeroCredito}
    @GetMapping("/credito/{numeroCredito}")
    public ResponseEntity<CreditoDTO> consultarPorNumeroCredito(@PathVariable @NotBlank String numeroCredito) {
        log.info("Recebida solicitação de busca por Crédito: {}", numeroCredito);
        try {
            CreditoDTO credito = service.buscarPorNumeroCredito(numeroCredito);
            return ResponseEntity.ok(credito);
        } catch (EntityNotFoundException e) {
            log.warn("Crédito não encontrado: {}", numeroCredito);
            return ResponseEntity.notFound().build();
        }
    }
}