# RCTAPI — port Fabric de desenvolvimento para 26.3

Código original: HDainester e demais autores indicados nos fontes. Alterações locais de port com assistência do Codex; licença original MCOML preservada.

## Ambiente

Minecraft 26.3, JDK 25, Fabric Loader 0.19.5, Fabric API 0.162.0+26.3 e Architectury 22.0.5. Os resultados históricos abaixo usaram Cobblemon 1.8.2+26.3; o candidato de código agora aponta para Cobblemon 1.8.4+26.3 e precisa ser validado novamente.

O checkout é isolado do projeto/servidor de uso normal. O build ativo contempla Common/Fabric; NeoForge não está validado.

Em 28/11/2026, o candidato com Cobblemon 1.8.4 foi compilado após preparar os
artefatos do checkout público no Maven local. `:common:test :fabric:shadowJar
:fabric:runGameTest` passou (quatro testes unitários e dois GameTests de
servidor obrigatórios), assim como `:fabric:runClientGameTest`, que apenas
carrega um mundo e confirma que a API está ativa. Um build separado do
Asymmetric Battles 1.5.1 também compilou com esse JAR como dependência local.
Essas verificações não comprovam uma batalha real com treinadores, outras
integrações ou multiplayer no candidato 1.8.4. Esses resultados históricos não
comprovam sozinhos uma release; a pré-release `dev.public1` e seus limites são
descritos no README. Os termos continuam no [LICENSE.txt](LICENSE.txt).

O JAR local desse candidato também foi carregado em um servidor dedicado
isolado junto aos candidatos do Cobblemon, Asymmetric Battles 1.5.1 e Raid Dens
0.14.4; inicialização, `/reload` e encerramento passaram sem jogadores. Com o
RCT API carregado, os 17 GameTests de servidor do Raid Dens passaram. Isso
testa coexistência nos cenários da suíte, não uma batalha contra treinador.

## Alterações

- Toolchain/build e dependências atualizados para 26.3.
- Payloads, identificadores, registros e integrações do Cobblemon migrados.
- Mixins conferidos contra os descritores JVM do Cobblemon local.
- Fluxo customizado de escolhas preserva checkForfeit e checkFleeAttempt via Invoker.
- Tratamento de movimentos consulta os resultados miss/fail, incluindo cada alvo spread.
- Regras de cura independentes do ajuste de nível; resultados empatados não atribuem vencedor fictício, e fuga agenda a limpeza do estado após os handlers do Cobblemon.
- Shadow JAR incorpora apenas o Common próprio, evitando empacotar transitivamente Cobblemon/Minecraft.

## Preparação e validação

Com JDK 25, use `scripts/prepare-cobblemon-runtime.ps1 -CobblemonPath <checkout-do-port>` para preparar os artefatos do Cobblemon no Maven local. O script executa Gradle no checkout informado e modifica o repositório Maven local do usuário; revise-o antes de executar. Use um checkout do candidato público 1.8.4/26.3 compatível.

Depois execute:

```powershell
.\gradlew.bat :common:compileJava :fabric:compileJava :fabric:shadowJar publishToMavenLocal
```

Esta compilação e publicação local passaram em `build/rctapi-runtime11.log`. O JAR tem aproximadamente 266 KB e a inspeção confirmou ausência de classes `com/cobblemon`, `net/minecraft` e `org/graalvm` incorporadas.

`build/rctapi-runtime12.log`: os dois testes unitários passaram, incluindo a independência entre cura e ajuste de nível, e a publicação Maven local foi regenerada.

O Client GameTest do RCT Mod (`../rctmod-26.3-port/build/rctmod-client18.log` e `rctmod-client20.log`) aplicou os mixins, iniciou uma batalha real com AI, enviou Splash pela GUI e confirmou o próximo turno. A execução encerrou com sucesso.

O GameTest de servidor (`../rctmod-26.3-port/build/rctmod-server25.log`) confirmou a desistência real do jogador, a vitória do NPC e a limpeza dos estados da API/RCT Mod/Cobblemon sem conceder progresso na derrota; todos os dez testes obrigatórios passaram. O pacing de 50 ms entre verificações fica restrito à fixture, pois o servidor GameTest ignora a espera normal entre ticks e o Cobblemon usa relógio real nos seus dispatches.

Ainda faltam vitória do jogador com recompensas/progresso, salvar/reabrir, fuga, troca e resultados de golpes. Para instalação local, use o `fabric/build/libs/rctapi-fabric-26.3-0.16.2-beta-mc26.3-dev-dev-shadow.jar`; o JAR padrão menor não incorpora as classes comuns da API. A instalação externa ao Gradle permanece pendente.

Não é uma versão Alpha publicada.
