package com.peoplemanager.peopleapi.controller;

import com.peoplemanager.peopleapi.dto.EnderecoDTO;
import com.peoplemanager.peopleapi.service.CorreiosService;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/correios")
public class CorreiosController {

    private final CorreiosService service;
    private final String MESSAGE = "O CEP deve conter exatamente 8 números";
    private final String REGEX = "\\d{8}";

    public CorreiosController(CorreiosService service) {
        this.service = service;
    }

    @GetMapping("/{cep}")
    public ResponseEntity<EnderecoDTO> obterEndereco(@PathVariable @Pattern(regexp = REGEX, message = MESSAGE) String cep) {
        EnderecoDTO dto = service.buscarEnderecoPorCep(cep); // bloco para teste rápido, ok no sync
        return ResponseEntity.ok(dto);
    }
}