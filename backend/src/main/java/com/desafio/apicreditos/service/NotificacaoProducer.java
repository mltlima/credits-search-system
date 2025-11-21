package com.desafio.apicreditos.service;

import com.desafio.apicreditos.dto.NotificacaoEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class NotificacaoProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topic.consultas:consultas-realizadas}")
    private String topico;

    public NotificacaoProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void enviarMensagemConsulta(String tipoConsulta, String valorPesquisado) {
        try {
            NotificacaoEvent evento = new NotificacaoEvent(
                    tipoConsulta,
                    valorPesquisado,
                    LocalDateTime.now());

            String jsonMensagem = objectMapper.writeValueAsString(evento);

            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topico, jsonMensagem);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Falha ao enviar evento de auditoria para o tópico [{}]", topico, ex);
                    return;
                }

                RecordMetadata metadata = result.getRecordMetadata();
                log.info("Evento de auditoria enviado para o tópico [{}]: {} (partition={}, offset={})",
                        topico,
                        jsonMensagem,
                        metadata.partition(),
                        metadata.offset());
            });

        } catch (JsonProcessingException e) {
            log.error("Falha ao serializar evento de auditoria para JSON", e);
        } catch (Exception e) {
            log.error("Falha inesperada ao publicar evento de auditoria", e);
        }
    }
}