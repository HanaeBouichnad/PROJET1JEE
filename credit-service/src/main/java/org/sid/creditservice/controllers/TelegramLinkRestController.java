package org.sid.creditservice.controllers;

import org.sid.creditservice.dtos.LinkCodeDTO;
import org.sid.creditservice.dtos.TelegramStatusDTO;
import org.sid.creditservice.services.TelegramLinkService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/telegram")
public class TelegramLinkRestController {

    private final TelegramLinkService telegramLinkService;

    public TelegramLinkRestController(TelegramLinkService telegramLinkService) {
        this.telegramLinkService = telegramLinkService;
    }

    @PostMapping("/link-code")
    @PreAuthorize("hasAuthority('CLIENT')")
    public LinkCodeDTO generateLinkCode(Authentication authentication) {
        return telegramLinkService.generateCode(authentication.getName());
    }

    @GetMapping("/status")
    @PreAuthorize("hasAuthority('CLIENT')")
    public TelegramStatusDTO getStatus(Authentication authentication) {
        return TelegramStatusDTO.builder()
                .linked(telegramLinkService.isLinked(authentication.getName()))
                .build();
    }
}