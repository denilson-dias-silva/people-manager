package com.peoplemanager.peopleapi.unit;

import com.peoplemanager.peopleapi.dto.correios.EnderecoDTO;
import com.peoplemanager.peopleapi.service.CorreiosService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
class CorreiosServiceTest {
    @Autowired
    private CorreiosService service;
    @Test
    void shouldBuscarEnderecoPorCepValido() {
        // ARRANGE
        String cepValido = "01310100"; // CEP de São Paulo
        // ACT
        EnderecoDTO result = service.buscarEnderecoPorCep(cepValido);
        // ASSERT
        assertNotNull(result);
    }
}
