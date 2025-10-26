package com.dmshine;

import java.io.IOException;

import java.util.Map;
import java.util.HashMap;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.dmshine.api.*;

import com.dmshine.handler.*;

public class RequestRouter implements HttpHandler {

    private final Map<String, RestHandler> routes = new HashMap<>();

    public RequestRouter() {
        routes.put("/api/hello", new HelloHandler());
        routes.put("/api/heavy", new HeavyTaskHandler());
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String route = findRoute(path);

        try {
            RestHandler handler = routes.get(route);
            if (handler != null) {
                handler.handle(exchange);
            } else {
                throw new ApiException(404, "Endpoint não encontrado: " + path);
            }

        } catch (ApiException e) {
            ErrorResponse.send(exchange, e.getStatusCode(), e.getMessage());
        } catch (Exception e) {
            ErrorResponse.send(exchange, 500, "Erro interno: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String findRoute(String path) {
        for (String route : routes.keySet()) {
            if (path.startsWith(route)) {
                return route;
            }
        }
        return null;
    }
}
