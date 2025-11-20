package com.desafio.apicreditos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificacaoEvent {
    private String tipoConsulta;
    private String valorPesquisado;
    private LocalDateTime dataHora;
}