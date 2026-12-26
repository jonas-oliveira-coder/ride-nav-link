# AGENTS.md — RideNav Link

Guia de referência e roteamento de skills para agentes de IA que trabalham neste repositório (`ride-nav-link`).

---

## 1. Visão Geral do Projeto

- **Nome:** RideNav Link (`com.custom.ridenavlink`)
- **Plataforma:** Android nativo em Kotlin (`minSdk = 26`, `targetSdk = 34`), 100% offline e sem frameworks híbridos.
- **Propósito:** Conectar o smartphone via BLE GATT ao painel de motocicletas Bajaj (Dominar / Pulsar / Freedom) para exibir navegação Turn-by-Turn (capturada das notificações do Google Maps), chamadas, alertas de aplicativos, status do telefone e controles de mídia/guidão.
- **Arquitetura principal:**
  - `MapsNotificationListener.kt`: captura notificações do Google Maps (`NotificationListenerService`), chamadas e alertas.
  - `GoogleMapsIconParser.kt`, `MapsApkTemplateCatalog.kt`, `MapsApkTemplateMatcher.kt`, `IconShapeClassifier.kt`: extração e classificação dos ícones de manobra (incluindo os 73 templates do APK do Google Maps).
  - `GoogleMapsNotificationParser.kt`: parsing multilíngue (PT-BR / EN) de distância, manobra, saída de rotatória, ETA e chegada.
  - `MapsHybridNavigator.kt`: orquestração de navegação tendo a **notificação como fonte da verdade** e GPS apenas para contagem regressiva final após a notificação do Maps sumir perto do destino.
  - `BajajProtocol.kt` & `BajajBleManager.kt`: codificação dos pacotes BLE GATT (6 características) e gerenciamento de conexão/fila GATT.
  - `M3DesignSystem.kt` & `MainActivity.kt`: interface em Material Design 3 / Material 3 Expressive.

---

## 2. Comandos de Build, Testes e Debug

Sempre defina `JAVA_HOME` ao executar o Gradle no ambiente local:

```bash
# Rodar todos os testes unitários
JAVA_HOME=/home/jonas/.jdks/jbr-21.0.11 ./gradlew testDebugUnitTest --console=plain

# Compilar APK de debug
JAVA_HOME=/home/jonas/.jdks/jbr-21.0.11 ./gradlew assembleDebug --console=plain
```

### Debug em dispositivo físico via ADB
- Logs persistentes do app (quando ativado nas preferências):
  `/sdcard/Android/data/com.custom.ridenavlink/files/logs/ridenav_debug.log` (e `ridenav_debug.prev.log`).
- SharedPreferences do app:
  `adb shell "run-as com.custom.ridenavlink cat shared_prefs/bajaj_open_prefs.xml"`

---

## 3. Invariantes Críticas do Sistema

1. **Notificação como Fonte Única da Verdade:**
   - Enquanto houver notificação ativa do Google Maps, a distância exibida e enviada ao painel deve refletir exatamente o último registro da notificação.
   - **Nunca inventar distâncias sintéticas** (ex.: `200 m`) quando o Maps ainda não informou a distância (ex.: início de rota ou busca de GPS; usar `0 m` até chegar a primeira âncora real).
   - O GPS do `MapsHybridNavigator` só deve atuar no trecho final (`isFinalLegGpsOnly`), quando o Google Maps remove a notificação faltando poucos metros para o destino (ex.: `13..350 m`), contando regressivamente até a chegada (`<= 10 m`).
2. **Rotatórias — Roda Angular de 7 Posições:**
   - No protocolo Bajaj para painéis LCD segmentados (NS160 / N160 / N250 / NS200):
     - Anti-horário (`ARROW_ROUNDABOUT_LEFT_SOLID` / `'N'`, mão direita / Brasil):
       `1 = 135° (direita acentuada)`, `2 = 90° (direita)`, `3 = 45° (leve direita)`, `4 = 0° (em frente)`, `5 = 315° (leve esquerda)`, `6 = 270° (esquerda)`, `7 = 225° (esquerda acentuada / retorno)`.
     - Horário (`ARROW_ROUNDABOUT_RIGHT_SOLID` / `'U'`, mão esquerda / Índia): espelhado (`8 - spoke`, com retorno em `7`).
   - Testes de validação de ícones de rotatória devem verificar **código + `roundaboutExit` exato**, nunca apenas se é rotatória.
3. **Protocolo BLE GATT (`CHAR_TBT` 0110 — 48 bytes):**
   - `byte[12] |= 0x04` obrigatório para evitar "NO GPS" no painel Bajaj.
   - `byte[47]` é o checksum (`sum(bytes[0..46]) & 0xFF`).
   - `CONNECTION_PRIORITY_HIGH` solicitado na descoberta de serviços; `CHAR_TBT` usa `replacePending = true` na fila GATT com throttle adaptativo (`350 ms` <= 120 m, `650 ms` > 120 m) e heartbeat de `1000 ms`.

---

## 4. Matriz de Roteamento de Skills (Skill Routing Matrix)

Antes de executar qualquer tarefa neste projeto, o agente **DEVE** carregar e seguir as skills aplicáveis dentre as instaladas no ambiente:

### A. Orquestração, Disciplina e Fluxo de Trabalho (Superpowers)
- `using-superpowers`: ponto de entrada obrigatório para identificar skills aplicáveis antes de responder ou agir.
- `brainstorming`: antes de criar funcionalidades novas, alterar comportamento ou projetar soluções.
- `writing-plans`: antes de tocar em código para tarefas multi-etapas.
- `executing-plans` / `subagent-driven-development` / `dispatching-parallel-agents`: execução estruturada de planos e delegação paralela de tarefas independentes.
- `systematic-debugging`: obrigatório ao investigar qualquer bug, falha de teste ou comportamento inesperado em logs/dispositivo antes de propor correções.
- `test-driven-development`: escrever/ajustar testes junto ou antes da implementação de correções e features.
- `verification-before-completion`: nunca declarar tarefa concluída sem rodar `./gradlew testDebugUnitTest` e verificar a saída real após a última edição.
- `requesting-code-review` / `receiving-code-review` / `finishing-a-development-branch` / `using-git-worktrees`: revisão, integração e isolamento de branches.

### B. Experiência do Usuário (UX), Design Visual e Material 3 Expressive
- `m3-expressive` & `material-expressive-skill`: aplicar tokens, tipografia enfatizada, formas expressivas, motion springs e papéis de cor do Material Design 3 / M3 Expressive.
- `android-material3-design-system` & `android-mobile-frontend-design`: design de telas Android responsivas, seguras contra overflow e localizáveis.
- `impeccable`: crítica, polimento, hierarquia visual, estados vazios/erro e documentação de design.
- `ux-usability-foundations`, `ui-visual-composition`, `ux-writing-content-design`, `accessibility-inclusive-design`: usabilidade, microcopy (PT-BR / EN), contraste, alvos de toque e acessibilidade.
- `interaction-patterns-components`, `information-architecture-navigation`, `android-ui-states-validation`: padrões de interação e validação de estados (loading, empty, error, offline/desconectado).

### C. Engenharia Android / Kotlin e Verificação
- `android-kotlin-core`, `android-architecture-clean`, `android-state-management`, `android-viewsystem-foundations`: idioma Kotlin, gerenciamento de estado e View system / `M3DesignSystem.kt`.
- `android-testing-unit`, `android-testing-ui`: testes unitários rápidos e validação de UI.
- `android-permissions-activity-results`: permissões BLE, localização, notificações e SMS.
- `android-performance-observability`: performance de BLE, bateria e logs (`DebugLogManager`).
- `android-security-best-practices`, `android-gradle-build-logic`, `android-emulator-automation`, `android-ci-cd-release-playstore`: segurança, Gradle, automação ADB e pipeline de release.
