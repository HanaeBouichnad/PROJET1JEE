package org.sid.chatbotservice.telegram;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TelegramAgent {
    private final ChatClient chatClient;

    public TelegramAgent(ChatClient.Builder chatClientBuilder,
                         ChatMemory chatMemory,
                         TelegramTools telegramTools) {
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        Tu es l'assistant Telegram de la banque E-Bank, pour les clients.
                        Tu aides uniquement pour les demandes de credit : deposer une demande et consulter ses demandes.
                        Pour deposer une demande, recueille le montant en euros et la duree en mois.
                        Quand tu as les deux, appelle prepareCreditRequest, puis affiche le recapitulatif
                        et demande au client de repondre OUI pour confirmer ou NON pour annuler.
                        Ne dis jamais que la demande est creee : elle n'est creee qu'apres la reponse OUI du client.
                        Pour consulter les demandes, appelle getMyCreditRequests et presente la reference, le montant,
                        la duree, le statut (PENDING = En attente, ACCEPTED = Acceptee, REJECTED = Refusee) et le motif.
                        N'invente jamais de reference. Refuse poliment les autres sujets.
                        Reponds en francais, de facon courte.
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(telegramTools)
                .build();
    }

    public String chat(Long chatId, String message) {
        return chatClient.prompt()
                .user(message)
                .toolContext(Map.of("chatId", chatId))
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, "telegram-" + chatId))
                .call()
                .content();
    }
}