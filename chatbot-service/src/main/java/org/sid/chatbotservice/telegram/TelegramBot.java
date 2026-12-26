package org.sid.chatbotservice.telegram;

import jakarta.annotation.PostConstruct;
import org.sid.chatbotservice.mcp.CreditMcpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.text.Normalizer;
import java.util.Optional;
import java.util.Set;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    private static final Set<String> YES = Set.of("oui", "o", "yes", "ok", "je confirme", "confirmer", "confirme");
    private static final Set<String> NO = Set.of("non", "n", "no", "annuler", "annule");
    private static final String WELCOME = """
            Bienvenue sur E-Bank.
            1. Generez un code dans votre espace E-Bank (Mes demandes > Lier mon compte).
            2. Envoyez-le ici : /lier CODE
            Ensuite, vous pourrez deposer une demande de credit et suivre vos demandes.
            """;

    @Value("${telegram.token}")
    private String telegramBotToken;
    private final TelegramAgent telegramAgent;
    private final CreditMcpClient creditMcpClient;
    private final PendingCreditStore pendingCreditStore;

    public TelegramBot(TelegramAgent telegramAgent, CreditMcpClient creditMcpClient,
                       PendingCreditStore pendingCreditStore) {
        this.telegramAgent = telegramAgent;
        this.creditMcpClient = creditMcpClient;
        this.pendingCreditStore = pendingCreditStore;
    }

    @PostConstruct
    public void registerTelegramBot() {
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);
        } catch (Exception e) {
            //Telegram injoignable (reseau) : le reste du chatbot continue de fonctionner
            System.err.println("Bot Telegram non demarre : " + e.getMessage());
        }
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;
        Long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText().trim();
        try {
            sendTyping(chatId);
            sendText(chatId, handle(chatId, text));
        } catch (TelegramApiException e) {
            System.err.println("Reponse Telegram non envoyee : " + e.getMessage());
        }
    }

    private String handle(Long chatId, String text) {
        if (text.equals("/start")) {
            return WELCOME;
        }
        if (text.startsWith("/lier")) {
            return link(chatId, text);
        }
        //la confirmation est verifiee par le code, pas par le LLM
        Optional<PendingCreditStore.PendingCredit> pending = pendingCreditStore.get(chatId);
        if (pending.isPresent()) {
            String answer = normalize(text);
            if (YES.contains(answer)) {
                return confirm(chatId, pending.get());
            }
            if (NO.contains(answer)) {
                pendingCreditStore.remove(chatId);
                return "Demande annulee. Aucune demande n'a ete creee.";
            }
        }
        try {
            return telegramAgent.chat(chatId, text);
        } catch (Exception e) {
            e.printStackTrace(); //affiche la cause dans la console
            return "Desole, l'assistant est indisponible pour le moment.";
        }
    }

    private String link(Long chatId, String text) {
        String[] parts = text.split("\\s+");
        if (parts.length != 2) {
            return "Utilisez : /lier CODE (le code est affiche dans votre espace E-Bank).";
        }
        try {
            return creditMcpClient.linkAccount(parts[1], chatId)
                    + ". Vous pouvez maintenant deposer une demande de credit.";
        } catch (RuntimeException e) {
            return "Liaison impossible : " + e.getMessage();
        }
    }

    private String confirm(Long chatId, PendingCreditStore.PendingCredit pending) {
        pendingCreditStore.remove(chatId); //une seule tentative par demande preparee
        try {
            String reference = creditMcpClient.createCredit(chatId, pending.amount(), pending.durationMonths());
            return "Votre demande a bien ete deposee. Reference : " + reference;
        } catch (RuntimeException e) {
            e.printStackTrace();
            return "La demande n'a pas pu etre deposee : " + e.getMessage();
        }
    }

    //"Oui !" ou "Annulé" deviennent "oui" et "annule"
    private static String normalize(String text) {
        String withoutAccents = Normalizer.normalize(text.toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return withoutAccents.replaceAll("[^a-z ]", "").trim();
    }

    @Override
    public String getBotUsername() {
        return "EbankBot2003";
    }

    @Override
    public String getBotToken() {
        return telegramBotToken;
    }

    private void sendText(Long chatId, String text) throws TelegramApiException {
        execute(new SendMessage(String.valueOf(chatId), text));
    }

    private void sendTyping(Long chatId) throws TelegramApiException {
        SendChatAction sendChatAction = new SendChatAction();
        sendChatAction.setChatId(String.valueOf(chatId));
        sendChatAction.setAction(ActionType.TYPING);
        execute(sendChatAction);
    }
}