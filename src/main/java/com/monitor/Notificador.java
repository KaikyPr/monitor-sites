package com.monitor;

/**
 * Qualquer forma de avisar o usuário (console, Telegram, e-mail...).
 * Usar uma interface permite trocar ou somar notificadores sem mudar o resto do código.
 */
public interface Notificador {

    void notificar(String mensagem);
}
