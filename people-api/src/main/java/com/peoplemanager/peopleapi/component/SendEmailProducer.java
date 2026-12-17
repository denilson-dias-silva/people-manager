package com.peoplemanager.peopleapi.component;

import com.peoplemanager.peopleapi.dto.email.SendEmailDTO;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class SendEmailProducer {

    private final KafkaTemplate<String, SendEmailDTO> kafkaTemplate;

    public SendEmailProducer(KafkaTemplate<String, SendEmailDTO> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void createSendEmailProducer(SendEmailDTO dto) {
        // O tópico pode vir do application.properties
        kafkaTemplate.send("password-reset-topic", dto.getEmail(), dto);
    }
}
