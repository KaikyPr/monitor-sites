package com.monitor;

/**
 * Representa um site a ser monitorado.
 * "record" cria automaticamente construtor, getters, equals, hashCode e toString.
 */
public record Site(String nome, String url) {
}
