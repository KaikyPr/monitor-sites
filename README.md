# Monitor de Sites

Ferramenta de linha de comando em **Java puro** que verifica periodicamente se uma lista de sites está no ar e envia um alerta (no terminal e, opcionalmente, no **Telegram**) quando algum site cai ou volta.

![Console do monitor](docs/console.png)

## Funcionalidades

- Checagem periódica com intervalo configurável
- Verificação de vários sites **em paralelo** (pool de threads)
- Mede o **tempo de resposta** de cada site
- Alerta apenas quando o estado **muda** (caiu / voltou), sem spam
- Notificação pelo Telegram (opcional), com token lido de variável de ambiente
- Mensagem clara quando o arquivo de sites não existe
- Nenhuma dependência externa: só a biblioteca padrão do Java

## Tecnologias e conceitos

- Java 17+ (`record`, `HttpClient`)
- `ScheduledExecutorService` para agendamento
- `ExecutorService` + `ConcurrentHashMap` para concorrência
- Interface `Notificador` (fácil adicionar e-mail, Discord etc.)
- Maven

## Estrutura

```
src/main/java/com/monitor/
├── Main.java                 # Ponto de entrada, monta as dependências
├── MonitorSites.java         # Agenda as checagens e decide quando alertar
├── VerificadorSite.java      # Faz a requisição HTTP
├── CarregadorSites.java      # Lê o arquivo sites.txt
├── Site.java                 # Modelo (record)
├── ResultadoChecagem.java    # Modelo (record)
├── Notificador.java          # Interface de notificação
├── NotificadorConsole.java   # Alerta no terminal
└── NotificadorTelegram.java  # Alerta no Telegram
```

## Como rodar

Requisito: Java 17 ou mais novo.

**Pelo IntelliJ:** abra a pasta como projeto Maven e execute a classe `Main`.

**Pelo terminal:**

```bash
mvn package
java -jar target/monitor-sites-1.0.0.jar sites.txt 60
```

Argumentos (opcionais): arquivo com os sites (padrão `sites.txt`) e intervalo em segundos (padrão `60`).

### Arquivo de sites

```
# nome;url
Google;https://www.google.com
Meu portfólio;https://meusite.com
```

### Alertas no Telegram (opcional)

1. Crie um bot com o [@BotFather](https://t.me/BotFather) e copie o token.
2. Mande uma mensagem qualquer para o bot.
3. Abra `https://api.telegram.org/bot<TOKEN>/getUpdates` e copie o `chat.id`.
4. Defina as variáveis de ambiente antes de rodar.

Windows (PowerShell):

```powershell
$env:TELEGRAM_TOKEN="seu-token"
$env:TELEGRAM_CHAT_ID="seu-chat-id"
```

Linux / macOS:

```bash
export TELEGRAM_TOKEN="seu-token"
export TELEGRAM_CHAT_ID="seu-chat-id"
```

## Exemplo de saída

```
Monitorando 3 site(s) a cada 10 segundo(s). Ctrl+C para sair.

[02/12 00:21:01] OFFLINE Site inexistente     ConnectException
>>> ALERTA: [CAIU] Site inexistente está FORA DO AR (https://esse-site-nao-existe-123456.com) - ConnectException
[02/12 00:21:01] ONLINE  GitHub               status 200 em 618 ms
[02/12 00:21:01] ONLINE  Google               status 200 em 622 ms
[02/12 00:21:11] OFFLINE Site inexistente     ConnectException
[02/12 00:21:11] ONLINE  GitHub               status 200 em 63 ms
[02/12 00:21:11] ONLINE  Google               status 200 em 124 ms
```

Repare que o site inexistente só gera alerta na primeira vez: nas rodadas seguintes ele continua fora, mas o estado não mudou.

## Sobre o desenvolvimento

Este projeto foi desenvolvido como parte dos meus estudos de Java, com o auxílio do Claude (IA da Anthropic) como ferramenta de aprendizado. Usei a IA para gerar a primeira versão do código e para entender cada parte: records, interfaces, HttpClient, threads com ExecutorService e ConcurrentHashMap.

Depois disso, estudei o código linha por linha, executei e testei localmente, e sigo evoluindo o projeto por conta própria. Minha primeira melhoria foi tratar o caso de o arquivo de sites não existir: antes o programa terminava com uma exceção técnica, e agora mostra uma mensagem clara com o caminho procurado.

## Próximos passos

- [ ] Salvar o histórico de checagens em CSV ou SQLite
- [ ] Calcular o uptime (%) de cada site
- [ ] Testes unitários com JUnit
- [ ] Notificação por e-mail
- [ ] Migrar para Spring Boot com API REST
