package com.monitor;

/**
 * Notificador mais simples: só escreve o alerta no terminal.
 */
public class NotificadorConsole implements Notificador {

    @Override
    public void notificar(String mensagem) {
        System.out.println(">>> ALERTA: " + mensagem);
    }
}
