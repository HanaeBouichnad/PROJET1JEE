package org.sid.chatbotservice.telegram;

import org.sid.chatbotservice.mcp.CreditMcpClient;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class TelegramTools {

    private final CreditMcpClient creditMcpClient;
    private final PendingCreditStore pendingCreditStore;

    public TelegramTools(CreditMcpClient creditMcpClient, PendingCreditStore pendingCreditStore) {
        this.creditMcpClient = creditMcpClient;
        this.pendingCreditStore = pendingCreditStore;
    }

    @Tool(description = """
            Prepare a credit request with the amount and the duration given by the client.
            It does NOT create the request: it only keeps it until the client explicitly answers OUI.
            """)
    public String prepareCreditRequest(
            @ToolParam(description = "The amount of the credit in euros") Double amount,
            @ToolParam(description = "The duration of the credit in months") Integer durationMonths,
            ToolContext toolContext) {
        //le chatId vient du code du bot, jamais du LLM
        Long chatId = (Long) toolContext.getContext().get("chatId");
        if (amount == null || amount <= 0 || durationMonths == null || durationMonths <= 0) {
            return "Le montant et la duree doivent etre positifs. Redemandez-les au client.";
        }
        try {
            creditMcpClient.getCredits(chatId); //verifie que le compte Telegram est lie
        } catch (IllegalArgumentException e) {
            return "Le compte Telegram n'est pas lie. Le client doit generer un code dans son espace E-Bank puis envoyer /lier CODE.";
        } catch (IllegalStateException e) {
            return "Le service de credit est indisponible. Demandez au client de reessayer plus tard.";
        }
        pendingCreditStore.save(chatId, amount, durationMonths);
        return String.format("Recapitulatif : credit de %.2f euros sur %d mois. "
                + "Demandez au client de repondre OUI pour confirmer ou NON pour annuler.", amount, durationMonths);
    }

    @Tool(description = "Show the status of the credit requests of the client")
    public String getMyCreditRequests(ToolContext toolContext) {
        Long chatId = (Long) toolContext.getContext().get("chatId");
        try {
            return creditMcpClient.getCredits(chatId);
        } catch (IllegalArgumentException e) {
            return "Le compte Telegram n'est pas lie. Le client doit envoyer /lier CODE.";
        } catch (IllegalStateException e) {
            return "Le service de credit est indisponible.";
        }
    }
}