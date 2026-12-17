package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.component.EmailTemplateBuilder;
import com.peoplemanager.peopleapi.dto.email.SendEmailDTO;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class SendEmailConsumer {

    private final JavaMailSender mailSender;
    private final EmailTemplateBuilder templateBuilder;

    public SendEmailConsumer(JavaMailSender mailSender, EmailTemplateBuilder templateBuilder) {
        this.mailSender = mailSender;
        this.templateBuilder = templateBuilder;
    }

    @KafkaListener(topics = "password-reset-topic", groupId = "email-consumer-group")
    public void consumePasswordResetEvent(SendEmailDTO dto) {
        try {
            // 1. Gera o HTML preenchido com os dados que vieram do Kafka
            String htmlBody = templateBuilder.buildPasswordResetEmail(dto.getName(), dto.getToken());

            // 2. Prepara a mensagem MIME (necessária para conteúdo HTML)
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("nao-responda@seuprojeto.com");
            helper.setTo(dto.getEmail());
            helper.setSubject("Recuperação de Senha");
            helper.setText(htmlBody, true); // O 'true' indica que o corpo é HTML

            // 3. Dispara o e-mail
            mailSender.send(message);

        } catch (MessagingException e) {
            // Em produção, o ideal é relançar uma exceção para o Kafka tentar reprocessar (Retry/DLQ)
            throw new RuntimeException("Falha ao enviar e-mail de recuperação de senha", e);
        }
    }
}
