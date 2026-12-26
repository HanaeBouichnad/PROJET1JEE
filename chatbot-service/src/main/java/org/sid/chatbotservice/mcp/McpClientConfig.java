package org.sid.chatbotservice.mcp;

import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpClientConfig {

    //ajoute la cle a chaque requete vers customer-service et bank-account-service
    @Bean
    public McpSyncHttpClientRequestCustomizer mcpKeyCustomizer(@Value("${ebank.mcp.key}") String mcpKey) {
        return (builder, method, endpoint, body, context) -> builder.header("X-Mcp-Key", mcpKey);
    }
}