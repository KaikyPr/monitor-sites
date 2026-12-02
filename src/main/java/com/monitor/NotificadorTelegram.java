package com.monitor;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * Envia o alerta para um chat do Telegram usando a API de bots.
 *
 * Como configurar:
 * 1. No Telegram, fale com o @BotFather e crie um bot -> ele te dá o TOKEN.
 * 2. Mande qualquer mensagem para o seu bot.
 * 3. Acesse https://api.telegram.org/bot<TOKEN>/getUpdates e pegue o "chat":{"id": ...}.
 * 4. Defina as variáveis de ambiente TELEGRAM_TOKEN e TELEGRAM_CHAT_ID.
 */
public class NotificadorTelegram implements Notificador {

    private final String token;
    private final String chatId;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public NotificadorTelegram(String token, String chatId) {
        this.token = token;
        this.chatId = chatId;
    }

    @Override
    public void notificar(String mensagem) {
        String corpo = "chat_id=" + URLEncoder.encode(chatId, StandardCharsets.UTF_8)
                + "&text=" + URLEncoder.encode(mensagem, StandardCharsets.UTF_8);

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create("https://api.telegram.org/bot" + token + "/sendMessage"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(corpo))
                .build();

        try {
            HttpResponse<String> resposta = httpClient.send(requisicao, HttpResponse.BodyHandlers.ofString());
            if (resposta.statusCode() != 200) {
                System.err.println("Falha ao enviar para o Telegram: " + resposta.body());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("Erro ao enviar para o Telegram: " + e.getMessage());
        }
    }
}
