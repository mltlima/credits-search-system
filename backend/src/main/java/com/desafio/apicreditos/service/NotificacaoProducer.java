package com.desafio.apicreditos.service;

import com.desafio.apicreditos.dto.NotificacaoEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificacaoProducer {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.kafka.topic.consultas:consultas-realizadas}")
    private String topico;

    public void enviarMensagemConsulta(String tipoConsulta, String valorPesquisado) {
        try {
            NotificacaoEvent evento = new NotificacaoEvent(
                    tipoConsulta,
                    valorPesquisado,
                    java.time.LocalDateTime.now());

            String jsonMensagem = objectMapper.writeValueAsString(evento);

            kafkaTemplate.send(topico, jsonMensagem);

            log.info("Evento de auditoria enviado para o tópico [{}]: {}", topico, jsonMensagem);

        } catch (JsonProcessingException e) {
            log.error("Falha ao serializar evento de auditoria para JSON", e);
        }
    }
}