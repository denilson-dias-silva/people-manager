package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.dto.EnderecoDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class CorreiosService {

    private final WebClient webClient;

    public CorreiosService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://viacep.com.br/ws").build();
    }

    public EnderecoDTO buscarEnderecoPorCep(String cep) {
        return webClient.get()
                .uri("/{cep}/json", cep)
                .retrieve()
                .bodyToMono(EnderecoDTO.class)
                .block(); // .block() transforma a chamada assíncrona em síncrona
    }
}