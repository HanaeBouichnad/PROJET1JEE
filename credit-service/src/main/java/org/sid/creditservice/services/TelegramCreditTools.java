package org.sid.creditservice.services;

import org.sid.creditservice.dtos.CreditRequestDTO;
import org.sid.creditservice.dtos.CreditResponseDTO;
import org.sid.creditservice.enums.Channel;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TelegramCreditTools {
    private final CreditService creditService;
    private final TelegramLinkService telegramLinkService;

    public TelegramCreditTools(CreditService creditService, TelegramLinkService telegramLinkService) {
        this.creditService = creditService;
        this.telegramLinkService = telegramLinkService;
    }

    @McpTool(description = "Link a Telegram chat to an E-Bank client with the one-time code generated in the Angular client space")
    public String linkTelegramAccount(
            @McpToolParam(description = "The 6-digit link code") String code,
            @McpToolParam(description = "The Telegram chat id") Long chatId) {
        String username = telegramLinkService.linkAccount(code, chatId);
        return "Compte Telegram lie au client " + username;
    }

    @McpTool(description = "Create a credit request for the client linked to this Telegram chat, after his explicit confirmation")
    public CreditResponseDTO createCreditFromTelegram(
            @McpToolParam(description = "The Telegram chat id") Long chatId,
            @McpToolParam(description = "The amount of the credit") Double amount,
            @McpToolParam(description = "The duration of the credit in months") Integer durationMonths) {
        String username = telegramLinkService.getUsername(chatId);
        return creditService.addCredit(CreditRequestDTO.builder()
                .amount(amount)
                .durationMonths(durationMonths)
                .build(), username, Channel.TELEGRAM);
    }

    @McpTool(description = "Show the credit requests of the client linked to this Telegram chat")
    public List<CreditResponseDTO> getTelegramCredits(
            @McpToolParam(description = "The Telegram chat id") Long chatId) {
        return creditService.getCreditsByClient(telegramLinkService.getUsername(chatId));
    }
}