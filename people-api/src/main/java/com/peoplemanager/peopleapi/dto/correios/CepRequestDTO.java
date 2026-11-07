package com.peoplemanager.peopleapi.dto.correios;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CepRequestDTO {

    @Size(min = 8, max = 8, message = "O CEP deve ter exatamente 8 caracteres")
    @Pattern(regexp = "^[0-9]*$", message = "O CEP deve conter apenas números")
    private String cep;

}
