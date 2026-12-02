package com.monitor;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Coordena tudo: de tempos em tempos verifica todos os sites
 * e avisa quando algum muda de estado (caiu ou voltou).
 */
public class MonitorSites {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss");

    private final List<Site> sites;
    private final VerificadorSite verificador;
    private final List<Notificador> notificadores;

    // Agenda a rodada de checagens
    private final ScheduledExecutorService agendador = Executors.newSingleThreadScheduledExecutor();
    // Verifica vários sites em paralelo, para um site lento não atrasar os outros
    private final ExecutorService trabalhadores = Executors.newFixedThreadPool(5);

    // Último estado conhecido de cada site (true = online).
    // ConcurrentHashMap porque várias threads escrevem aqui ao mesmo tempo.
    private final Map<String, Boolean> ultimoEstado = new ConcurrentHashMap<>();

    public MonitorSites(List<Site> sites, VerificadorSite verificador, List<Notificador> notificadores) {
        this.sites = sites;
        this.verificador = verificador;
        this.notificadores = notificadores;
    }

    public void iniciar(long intervaloSegundos) {
        System.out.printf("Monitorando %d site(s) a cada %d segundo(s). Ctrl+C para sair.%n%n",
                sites.size(), intervaloSegundos);

        // Roda agora (atraso 0) e depois repete a cada intervalo
        agendador.scheduleAtFixedRate(this::verificarTodos, 0, intervaloSegundos, TimeUnit.SECONDS);
    }

    public void parar() {
        agendador.shutdownNow();
        trabalhadores.shutdownNow();
        System.out.println("\nMonitor encerrado.");
    }

    private void verificarTodos() {
        for (Site site : sites) {
            trabalhadores.submit(() -> processar(verificador.verificar(site)));
        }
    }

    private void processar(ResultadoChecagem resultado) {
        imprimir(resultado);

        String url = resultado.site().url();
        Boolean estadoAnterior = ultimoEstado.put(url, resultado.online());

        // Só notifica quando o estado MUDA, para não mandar alerta a cada checagem.
        // Na primeira checagem (estadoAnterior == null) avisa apenas se o site já estiver fora.
        boolean primeiraVez = estadoAnterior == null;
        boolean mudou = !primeiraVez && estadoAnterior != resultado.online();

        if (mudou || (primeiraVez && !resultado.online())) {
            String mensagem = resultado.online()
                    ? "[VOLTOU] " + resultado.site().nome() + " voltou ao ar (" + url + ")"
                    : "[CAIU] " + resultado.site().nome() + " está FORA DO AR (" + url + ") - " + descreverFalha(resultado);
            notificadores.forEach(n -> n.notificar(mensagem));
        }
    }

    private void imprimir(ResultadoChecagem r) {
        String hora = r.horario().format(FORMATO_HORA);
        if (r.online()) {
            System.out.printf("[%s] ONLINE  %-20s status %d em %d ms%n",
                    hora, r.site().nome(), r.statusCode(), r.tempoRespostaMs());
        } else {
            System.out.printf("[%s] OFFLINE %-20s %s%n",
                    hora, r.site().nome(), descreverFalha(r));
        }
    }

    private String descreverFalha(ResultadoChecagem r) {
        return r.erro() != null ? r.erro() : "status " + r.statusCode();
    }
}
