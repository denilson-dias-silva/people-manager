package com.peoplemanager.peopleapi.controller;

import com.peoplemanager.peopleapi.dto.messaging.*;
import com.peoplemanager.peopleapi.service.MessagingService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/messaging")
public class MessagingController {

    private final MessagingService messagingService;

    public MessagingController(MessagingService messagingService) {
        this.messagingService = messagingService;
    }

    @GetMapping("/summary")
    public SumaryResponseDTO listSummary(Authentication authentication) {

        return messagingService.getSummary(authentication.getName());
    }
}
