package com.peoplemanager.peopleapi.component;

import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Component
public class EmailTemplateBuilder {

    private final TemplateEngine templateEngine;

    public EmailTemplateBuilder(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public String buildPasswordResetEmail(String name, String token) {
        // Cria o contexto com as variáveis que o HTML espera
        Context context = new Context();
        context.setVariable("name", name);
        context.setVariable("resetLink", "http://localhost:5173/update-password?token=" + token);

        // Processa o arquivo 'password-reset-email.html' e devolve a String HTML pronta
        return templateEngine.process("password-reset-email", context);
    }

}
