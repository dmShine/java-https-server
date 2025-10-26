package com.dmshine.handler;

import java.io.IOException;

import com.dmshine.api.ApiException;
import com.dmshine.api.RestHandler;
import com.sun.net.httpserver.HttpExchange;

public class HeavyTaskHandler extends RestHandler {
    
    @Override
    public void handle(HttpExchange exchange) throws IOException, ApiException {
        requireMethod(exchange, "GET");

        try {
            System.out.println("[INFO] Iniciando tarefa pesada na thread: " + Thread.currentThread().getName());
            Thread.sleep(5000);
            sendJson(exchange, 200, "{\"status\": \"Tarefa concluída\"}");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(500, "Tarefa interrompida");
        }
    }
}
