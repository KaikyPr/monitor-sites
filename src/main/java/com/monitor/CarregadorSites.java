package com.monitor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê a lista de sites de um arquivo de texto.
 * Formato de cada linha: nome;url
 */
public class CarregadorSites {

    public List<Site> carregar(Path arquivo) throws IOException {
        List<Site> sites = new ArrayList<>();

        for (String linha : Files.readAllLines(arquivo)) {
            linha = linha.trim();

            // Ignora linhas vazias e comentários
            if (linha.isEmpty() || linha.startsWith("#")) {
                continue;
            }

            String[] partes = linha.split(";", 2);
            if (partes.length != 2) {
                System.err.println("Linha ignorada (formato inválido): " + linha);
                continue;
            }

            sites.add(new Site(partes[0].trim(), partes[1].trim()));
        }

        return sites;
    }
}
