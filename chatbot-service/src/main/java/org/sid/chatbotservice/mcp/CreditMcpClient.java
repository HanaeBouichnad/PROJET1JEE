package org.sid.chatbotservice.mcp;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.http.HttpRequest;
import java.time.Duration;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class CreditMcpClient {

    private static final Pattern REFERENCE = Pattern.compile("\"reference\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern ERROR_MESSAGE = Pattern.compile("\"([^\"]+)\"");

    private final String creditServiceUrl;
    private final String mcpKey;
    private McpSyncClient client;

    public CreditMcpClient(@Value("${ebank.credit-service.url}") String creditServiceUrl,
                           @Value("${ebank.mcp.key}") String mcpKey) {
        this.creditServiceUrl = creditServiceUrl;
        this.mcpKey = mcpKey;
    }

    //connexion creee au premier appel : credit-service peut demarrer apres le chatbot
    private synchronized McpSyncClient client() {
        if (client == null) {
            HttpClientStreamableHttpTransport transport = HttpClientStreamableHttpTransport.builder(creditServiceUrl)
                    .requestBuilder(HttpRequest.newBuilder().header("X-Mcp-Key", mcpKey))
                    .build();
            McpSyncClient newClient = McpClient.sync(transport)
                    .requestTimeout(Duration.ofSeconds(30))
                    .build();
            newClient.initialize();
            client = newClient;
        }
        return client;
    }

    private String callTool(String tool, Map<String, Object> arguments) {
        McpSchema.CallToolResult result;
        try {
            result = client().callTool(new McpSchema.CallToolRequest(tool, arguments));
        } catch (Exception e) {
            client = null; //la connexion sera recreee au prochain appel
            throw new IllegalStateException("le service de credit est indisponible", e);
        }
        String text = result.content().stream()
                .filter(content -> content instanceof McpSchema.TextContent)
                .map(content -> ((McpSchema.TextContent) content).text())
                .collect(Collectors.joining("\n"));
        if (Boolean.TRUE.equals(result.isError())) {
            Matcher matcher = ERROR_MESSAGE.matcher(text);
            throw new IllegalArgumentException(matcher.find() ? matcher.group(1) : text);
        }
        return text;
    }

    public String linkAccount(String code, Long chatId) {
        return callTool("linkTelegramAccount", Map.of("code", code, "chatId", chatId));
    }

    //renvoie la reference de la demande creee
    public String createCredit(Long chatId, Double amount, Integer durationMonths) {
        String json = callTool("createCreditFromTelegram",
                Map.of("chatId", chatId, "amount", amount, "durationMonths", durationMonths));
        Matcher matcher = REFERENCE.matcher(json);
        return matcher.find() ? matcher.group(1) : json;
    }

    public String getCredits(Long chatId) {
        return callTool("getTelegramCredits", Map.of("chatId", chatId));
    }
}