package org.sid.bankaccountservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class McpKeyFilter extends OncePerRequestFilter {

    @Value("${ebank.mcp.key}")
    private String mcpKey;

    //ce filtre ne concerne que les outils MCP
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/mcp");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!mcpKey.equals(request.getHeader("X-Mcp-Key"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Cle MCP invalide");
            return;
        }
        filterChain.doFilter(request, response);
    }
}