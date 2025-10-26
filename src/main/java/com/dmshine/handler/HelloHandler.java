package com.dmshine.handler;

import java.io.IOException;

import com.dmshine.api.ApiException;
import com.dmshine.api.RestHandler;
import com.sun.net.httpserver.HttpExchange;

public class HelloHandler extends RestHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException, ApiException {
        requireMethod(exchange, "GET", "POST");

        String method = exchange.getRequestMethod();
        if (method.equalsIgnoreCase("GET")) {
            sendJson(exchange, 200, "{\"message\": \"Olá, mundo!\"}");
        } else if (method.equalsIgnoreCase("POST")) {
            String body = readRequestBody(exchange);
            sendJson(exchange, 201, String.format("{\"received\": %s}", body));
        }
    }
}
