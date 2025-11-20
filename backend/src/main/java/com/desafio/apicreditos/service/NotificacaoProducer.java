package com.desafio.apicreditos.service;

import com.desafio.apicreditos.dto.NotificacaoEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoProducer {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String TOPICO = "consultas-realizadas";

    public void enviarMensagemConsulta(String tipoConsulta, String valorPesquisado) {
        try {
            NotificacaoEvent evento = new NotificacaoEvent(
                    tipoConsulta,
                    valorPesquisado,
                    java.time.LocalDateTime.now());

            String jsonMensagem = objectMapper.writeValueAsString(evento);

            kafkaTemplate.send(TOPICO, jsonMensagem);

            System.out.println("📣 JSON KAFKA ENVIADO: " + jsonMensagem);

        } catch (JsonProcessingException e) {
            System.err.println("❌ Erro ao converter mensagem para JSON: " + e.getMessage());
        }
    }
}