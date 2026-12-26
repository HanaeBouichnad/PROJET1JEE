package org.sid.creditservice.services;

import org.sid.creditservice.dtos.LinkCodeDTO;
import org.sid.creditservice.entities.LinkCode;
import org.sid.creditservice.entities.TelegramLink;
import org.sid.creditservice.repositories.LinkCodeRepository;
import org.sid.creditservice.repositories.TelegramLinkRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.Date;

@Service
@Transactional
public class TelegramLinkService {

    private static final long CODE_VALIDITY_MS = 10 * 60 * 1000; //10 minutes

    private final TelegramLinkRepository telegramLinkRepository;
    private final LinkCodeRepository linkCodeRepository;
    private final SecureRandom random = new SecureRandom();

    public TelegramLinkService(TelegramLinkRepository telegramLinkRepository,
                               LinkCodeRepository linkCodeRepository) {
        this.telegramLinkRepository = telegramLinkRepository;
        this.linkCodeRepository = linkCodeRepository;
    }

    //appele depuis Angular : le client est identifie par son token
    public LinkCodeDTO generateCode(String username) {
        linkCodeRepository.deleteByUsername(username); //un seul code actif par client
        String code;
        do {
            code = String.format("%06d", random.nextInt(1_000_000));
        } while (linkCodeRepository.existsById(code));
        LinkCode linkCode = LinkCode.builder()
                .code(code)
                .username(username)
                .expiresAt(new Date(System.currentTimeMillis() + CODE_VALIDITY_MS))
                .build();
        linkCodeRepository.save(linkCode);
        return LinkCodeDTO.builder().code(code).expiresAt(linkCode.getExpiresAt()).build();
    }

    //appele par le bot telegram avec le code envoye par le client
    public String linkAccount(String code, Long chatId) {
        LinkCode linkCode = linkCodeRepository.findById(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code invalide"));
        if (linkCode.getExpiresAt().before(new Date())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code expire");
        }
        linkCodeRepository.delete(linkCode); //usage unique
        telegramLinkRepository.deleteByUsername(linkCode.getUsername()); //un seul telegram par client
        telegramLinkRepository.save(TelegramLink.builder()
                .chatId(chatId)
                .username(linkCode.getUsername())
                .linkedAt(new Date())
                .build());
        return linkCode.getUsername();
    }

    //retrouve le client verifie a partir du chat telegram
    public String getUsername(Long chatId) {
        return telegramLinkRepository.findById(chatId)
                .map(TelegramLink::getUsername)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Compte Telegram non lie"));
    }

    public boolean isLinked(String username) {
        return telegramLinkRepository.findByUsername(username).isPresent();
    }
}