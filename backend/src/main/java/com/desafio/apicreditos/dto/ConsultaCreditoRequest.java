package com.desafio.apicreditos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Encapsulates filters for credit lookups so we can evolve validation in a single place.
 */
public record ConsultaCreditoRequest(
        @NotBlank(message = "numeroNfse é obrigatório")
        @Size(max = 44, message = "numeroNfse deve ter no máximo 44 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "numeroNfse aceita apenas letras, números e hífen")
        String numeroNfse
) {
}
