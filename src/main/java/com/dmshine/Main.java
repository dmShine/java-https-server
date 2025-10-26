package com.dmshine;

public class Main {
    public static void main(String[] args) {
        HTTPServerApplication server = new HTTPServerApplication();

        server.loadKeyStore("changeit".toCharArray());
        server.setPort(8443);
        server.setThreadPool(4, 20, 60);

        server.start();
    }
}