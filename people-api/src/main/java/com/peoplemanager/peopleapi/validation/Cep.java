package com.peoplemanager.peopleapi.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER}) // Onde pode ser usada (campos e parâmetros de método)
@Retention(RetentionPolicy.RUNTIME)                 // Disponível em tempo de execução
@Constraint(validatedBy = CepValidator.class)       // Quem vai validar essa anotação
@Documented
public @interface Cep {
    String message() default "{cep.invalido}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}