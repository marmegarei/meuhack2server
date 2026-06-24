# MeuHack2 Server

Mod **server-side** para **Minecraft 1.21.1** (**NeoForge**) que fornece **regeneração de vida
acelerada** controlada por servidor. É o backend do módulo `Regen` do cliente
[**meuhack2**](https://github.com/marmegarei/meuhack2).

A cura é aplicada inteiramente no servidor (sem efeitos/ícones visíveis), seguindo as regras do
vanilla: depende da *gamerule* `naturalRegeneration`, é *food-gated* e custa fome. Só funciona
para jogadores que estejam **na whitelist** e tenham o regen **ligado** via comando.

> ⚠️ **Aviso**: projeto educacional/recreativo. Instala-o apenas em servidores que controlas
> ou onde tens autorização.

## Requisitos

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.172 (`[21.1,)`) |
| Java | JDK 21 |
| Lado | **Servidor** (dedicated server ou host de mundo LAN) |

## Compilar

```bash
# Linux/macOS
./gradlew build

# Windows
gradlew.bat build
```

O `.jar` final fica em `build/libs/`.

## Instalar

1. Instala o NeoForge 21.1.x no teu servidor de Minecraft 1.21.1.
2. Copia o `.jar` para a pasta `mods/` do servidor.
3. Arranca o servidor uma vez para gerar o ficheiro de configuração.

## Configuração

Na primeira execução é criado `config/meuhack2server.json`:

```json
{
  "whitelist": [],
  "baseIntervalTicks": 10,
  "minFood": 18,
  "exhaustion": 6.0
}
```

| Campo | Significado |
|---|---|
| `whitelist` | Lista de **UUIDs** autorizados a usar o `/regen`. **Começa vazia** — só os UUIDs que adicionares aqui poderão usar/ver o comando. |
| `baseIntervalTicks` | Ticks por 1 HP a 1x (10 = regen rápida do vanilla). |
| `minFood` | Nível de fome mínimo para curar (vanilla = 18). |
| `exhaustion` | Custo de fome por cada HP curado. |

Adiciona o UUID de cada jogador autorizado ao array `whitelist` e reinicia o servidor
(ou recarrega a config).

## Como usar (em jogo)

Os comandos só são visíveis/usáveis por jogadores cujo UUID está na whitelist:

```
/regen on <mult> <minFood>   # liga; mult 1.0–2.0, minFood 0–20
/regen off                   # desliga
```

Exemplo: `/regen on 2.0 6` — cura ao dobro da velocidade, desde que a fome esteja ≥ 6.

## Arquitetura

- `MeuHackServer` — entry point do mod
- `RegenServer` — estado e config (whitelist, jogadores ativos, leitura/escrita do JSON)
- `ServerEvents` — registo do comando `/regen` e a cura por tick

## Licença

[MIT](LICENSE)
