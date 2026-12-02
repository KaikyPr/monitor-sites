package com.monitor;

import java.time.LocalDateTime;

/**
 * Resultado de uma checagem de um site.
 *
 * @param statusCode    código HTTP retornado (ou -1 se não houve resposta)
 * @param tempoRespostaMs quanto tempo a requisição levou
 * @param erro          mensagem de erro, se houve (ou null)
 */
public record ResultadoChecagem(
        Site site,
        boolean online,
        int statusCode,
        long tempoRespostaMs,
        String erro,
        LocalDateTime horario
) {
}
