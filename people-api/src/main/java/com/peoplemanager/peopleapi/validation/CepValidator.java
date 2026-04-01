package com.peoplemanager.peopleapi.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CepValidator implements ConstraintValidator<Cep, String> {

    private static final String REGEX_CEP = "^[0-9]{8}$";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Se o valor for nulo, o Jakarta considera válido (use @NotBlank para obrigatórios)
        if (value == null) {
            return true;
        }
        return value.matches(REGEX_CEP);
    }
}
