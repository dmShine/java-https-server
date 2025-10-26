package com.dmshine;

import java.io.InputStream;
import java.net.InetSocketAddress;
import java.security.KeyStore;
import java.util.concurrent.*;

import javax.net.ssl.*;

import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;

import com.dmshine.api.ApiException;

public class HTTPServerApplication {
    private int corePoolSize = 4;
    private int maxPoolSize = 20;
    private int keepAlive = 60;
    private int port = 8080;

    private SSLContext ssl = null;
    private HttpsServer server = null;
    private KeyManagerFactory kmf = null;
    private TrustManagerFactory tmf = null;

    public HTTPServerApplication() {}

    // Permite configurar porta e pool
    public void setPort(int port) { this.port = port; }
    public void setThreadPool(int core, int max, int keepAliveSeconds) {
        this.corePoolSize = core;
        this.maxPoolSize = max;
        this.keepAlive = keepAliveSeconds;
    }

    public void setSSLContext(SSLContext ssl) { this.ssl = ssl; }

    public void loadKeyStore(char[] password) {
        try (InputStream keyStoreStream = getClass().getClassLoader().getResourceAsStream("keystore.jks")) {
            KeyStore ks = KeyStore.getInstance("JKS");
            ks.load(keyStoreStream, password);

            createKeyManagerFactory();
            createTrustManagerFactory();

            kmf.init(ks, password);
            tmf.init(ks);

        } catch (Exception e) {
            throw new ApiException(500, "Falha ao carregar o KeyStore: " + e.getMessage(), e);
        }
    }

    private void createKeyManagerFactory() {
        try {
            kmf = KeyManagerFactory.getInstance("SunX509");
        } catch (Exception e) {
            throw new ApiException(500, "Erro ao criar KeyManagerFactory.", e);
        }
    }

    private void createTrustManagerFactory() {
        try {
            tmf = TrustManagerFactory.getInstance("SunX509");
        } catch (Exception e) {
            throw new ApiException(500, "Erro ao criar TrustManagerFactory.", e);
        }
    }

    private void createSSLContext() {
        try {
            if (kmf == null || tmf == null)
                throw new IllegalStateException("KeyManagerFactory/TrustManagerFactory não inicializados.");

            ssl = SSLContext.getInstance("TLS");
            ssl.init(kmf.getKeyManagers(), tmf.getTrustManagers(), null);
        } catch (Exception e) {
            throw new ApiException(500, "Não foi possível inicializar o SSLContext.", e);
        }
    }

    private ThreadPoolExecutor newThreadPoolExecutor() {
        BlockingQueue<Runnable> queue = new LinkedBlockingQueue<>(100);
        ThreadPoolExecutor threadPool = new ThreadPoolExecutor(
                corePoolSize, maxPoolSize, keepAlive, TimeUnit.SECONDS, queue,
                new ThreadPoolExecutor.AbortPolicy()
        );

        threadPool.setThreadFactory(r -> {
            Thread t = new Thread(r);
            t.setUncaughtExceptionHandler((thr, ex) ->
                    System.err.println("[ERRO THREAD] " + ex.getMessage())
            );
            return t;
        });

        return threadPool;
    }

    private void createHTTPSServer() {
        if (ssl == null)
            throw new ApiException(500, "SSLContext não definido.");

        try {
            server = HttpsServer.create(new InetSocketAddress(port), 0);
            server.setHttpsConfigurator(new HttpsConfigurator(ssl));
            server.createContext("/api", new RequestRouter());
            server.setExecutor(newThreadPoolExecutor());
            server.start();

            System.out.printf("Servidor HTTPS iniciado na porta %d (pool: %d–%d threads)%n",
                    port, corePoolSize, maxPoolSize);
        } catch (Exception e) {
            throw new ApiException(500, "Falha ao criar o servidor HTTPS.", e);
        }
    }

    public void start() {
        if (ssl == null)
            createSSLContext();

        createHTTPSServer();
    }

    public void stop() {
        if (server != null) {
            server.stop(1);
            System.out.println("Servidor HTTPS parado.");
        }
    }
}
