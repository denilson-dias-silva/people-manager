package com.peoplemanager.peopleapi.controller;

import com.peoplemanager.peopleapi.dto.correios.EnderecoDTO;
import com.peoplemanager.peopleapi.service.CorreiosService;
import com.peoplemanager.peopleapi.validation.Cep;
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

    public CorreiosController(CorreiosService service) {
        this.service = service;
    }

    @GetMapping("/{cep}")
    public ResponseEntity<EnderecoDTO> obterEndereco(@PathVariable @Cep String cep) {
        return ResponseEntity.ok(service.buscarEnderecoPorCep(cep));
    }
}