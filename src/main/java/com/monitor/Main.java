package com.monitor;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;

/**
 * Ponto de entrada do programa.
 *
 * Uso: java -jar monitor-sites.jar [arquivo-de-sites] [intervalo-em-segundos]
 * Padrões: sites.txt e 60 segundos.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        Path arquivo = Path.of(args.length > 0 ? args[0] : "sites.txt");
        long intervalo = args.length > 1 ? Long.parseLong(args[1]) : 60;

        if (!Files.exists(arquivo)) {
            System.err.println("Arquivo não encontrado: " + arquivo.toAbsolutePath());
            System.err.println("Crie o arquivo ou passe o caminho certo como argumento.");
            return;
        }

        List<Site> sites = new CarregadorSites().carregar(arquivo);
        if (sites.isEmpty()) {
            System.err.println("Nenhum site encontrado em " + arquivo.toAbsolutePath());
            return;
        }

        List<Notificador> notificadores = new ArrayList<>();
        notificadores.add(new NotificadorConsole());

        // O Telegram só é ativado se as variáveis de ambiente existirem.
        // Nunca coloque o token direto no código!
        String token = System.getenv("TELEGRAM_TOKEN");
        String chatId = System.getenv("TELEGRAM_CHAT_ID");
        if (token != null && chatId != null) {
            notificadores.add(new NotificadorTelegram(token, chatId));
            System.out.println("Alertas pelo Telegram ativados.");
        }

        MonitorSites monitor = new MonitorSites(sites, new VerificadorSite(), notificadores);

        // Encerra as threads direitinho quando o usuário apertar Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(monitor::parar));

        monitor.iniciar(intervalo);
    }
}
