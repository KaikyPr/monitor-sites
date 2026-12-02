package com.monitor;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Faz a requisição HTTP para um site e diz se ele está online.
 */
public class VerificadorSite {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    // Um único HttpClient pode (e deve) ser reutilizado em todas as requisições
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(TIMEOUT)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public ResultadoChecagem verificar(Site site) {
        long inicio = System.currentTimeMillis();

        try {
            HttpRequest requisicao = HttpRequest.newBuilder()
                    .uri(URI.create(site.url()))
                    .timeout(TIMEOUT)
                    .GET()
                    .build();

            // Não precisamos do corpo da página, só do status
            HttpResponse<Void> resposta = httpClient.send(requisicao, HttpResponse.BodyHandlers.discarding());

            long tempo = System.currentTimeMillis() - inicio;
            int status = resposta.statusCode();

            // Consideramos online qualquer status entre 200 e 399
            boolean online = status >= 200 && status < 400;

            return new ResultadoChecagem(site, online, status, tempo, null, LocalDateTime.now());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return falha(site, inicio, "Checagem interrompida");
        } catch (Exception e) {
            // Timeout, DNS não encontrado, conexão recusada, URL inválida...
            String mensagem = e.getClass().getSimpleName()
                    + (e.getMessage() != null ? ": " + e.getMessage() : "");
            return falha(site, inicio, mensagem);
        }
    }

    private ResultadoChecagem falha(Site site, long inicio, String erro) {
        long tempo = System.currentTimeMillis() - inicio;
        return new ResultadoChecagem(site, false, -1, tempo, erro, LocalDateTime.now());
    }
}
