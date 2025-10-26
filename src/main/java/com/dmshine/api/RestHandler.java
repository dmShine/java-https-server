package com.dmshine.api;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Classe base para todos os handlers REST.
 * Fornece utilitários para envio de resposta e tratamento de métodos HTTP.
 */
public abstract class RestHandler {
    
    /**
     * Método principal a ser implementado pelos handlers concretos.
     */
    public abstract void handle(HttpExchange exchange) throws IOException, ApiException;

    /**
     * Envia uma resposta JSON com status HTTP.
     */
    protected void sendJson(HttpExchange exchange, int statusCode, String jsonBody) throws IOException {
        byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    /**
     * Envia uma resposta sem corpo (por exemplo, DELETE 204).
     */
    protected void sendEmpty(HttpExchange exchange, int statusCode) throws IOException {
        exchange.sendResponseHeaders(statusCode, -1);
    }

    /**
     * Lê o corpo da requisição como String.
     */
    protected String readRequestBody(HttpExchange exchange) throws IOException {
        try (var is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Verifica se o método HTTP é permitido para este endpoint.
     */
    protected void requireMethod(HttpExchange exchange, String... allowedMethods) {
        String method = exchange.getRequestMethod();
        for (String m : allowedMethods) {
            if (m.equalsIgnoreCase(method)) {
                return;
            }
        }
        throw new ApiException(405, "Método não permitido: " + method);
    }
}
