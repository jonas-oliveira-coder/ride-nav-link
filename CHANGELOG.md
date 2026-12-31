# Changelog

## [2.5.1] - 2026-12-31

### 🇺🇸 English
- **Monotonic turn countdown & fluid arrival**:
  - Preserves smooth GPS countdown (`50 → 40 → 30 → 20 → 10 → 0 m`) when Google Maps omits turn distance below `50 m` or repeats quantized anchors, preventing upward distance jumps.
  - Clears `isApproachingDestination` cleanly when new turns/roundabouts appear, and treats `"Chegando"` / `"Arriving"` as final approach rather than instant `0 m` arrival, preserving the real destination address and holding arrival cleanly before `NAV OFF`.
  - Expands `isFinalLegGpsOnly` so straight/destination final legs (`11..120 m`) continue counting down via GPS if Maps clears its notification early.
- **Icon & parser stability**:
  - Hardened `GoogleMapsIconParser.detectRoundaboutFromMask` (requires entry stem + clean ring interior) to eliminate false-positive roundabout detections on circular icon borders.
  - Normalized Unicode NBSP (`\u00A0` / `\u202F`) in distances and protected explicit maneuver verbs from low-confidence icon overrides.
- **WhatsApp alerts & group calls**:
  - Extracts latest message from `Notification.EXTRA_MESSAGES` (`MessagingStyle`), unlocks content updates with `FLAG_ONLY_ALERT_ONCE`, strips `(N mensagens)` from group titles, and pulse-resets `CHAR_ALERTS` (`0410`) with GATT retry/reconnect sync.
  - Prioritizes `conversationTitle` / `EXTRA_TITLE` for group calls, restricts `isCallCandidate` to real call packages/CallStyle, and isolates `activeNotificationCallKey` so caller/group names never swap.
- **Guided onboarding & UI polish**:
  - Added upfront M3 Expressive welcome screen explaining all permissions (Bluetooth, Notifications, Background Location, Battery) before requesting them, plus a step-by-step guided prompt to enable Notification Listener access.
  - Renamed `"Padrão msgs"` to `"Apps de mensagem"` with proper pluralization, and added a background-mode notice explaining automatic bike connection vs. light battery/data usage.

### 🇧🇷 Português (BR)
- **Contagem regressiva monotônica e chegada fluida**:
  - Preserva a contagem regressiva suave pelo GPS (`50 → 40 → 30 → 20 → 10 → 0 m`) quando o Google Maps omite a distância abaixo de `50 m` ou repete âncoras quantizadas, evitando saltos de distância para cima.
  - Limpa `isApproachingDestination` ao surgir nova curva/rotatória e trata `"Chegando"` como aproximação final (sem pular direto para `0 m` / texto genérico), preservando o endereço real do destino e segurando a chegada antes do `NAV OFF`.
  - Expande `isFinalLegGpsOnly` para concluir a contagem pelo GPS em trechos finais (`11..120 m`) mesmo quando o Maps limpa a notificação antes.
- **Estabilidade de ícones e parser**:
  - Reforçada a detecção de rotatória em `GoogleMapsIconParser.detectRoundaboutFromMask` (exigindo haste de entrada e interior limpo) para eliminar falsos positivos em bordas circulares.
  - Normalização de espaços NBSP (`\u00A0` / `\u202F`) nas distâncias e proteção de verbos de manobra explícitos contra sobrescritas de baixa confiança.
- **Alertas do WhatsApp e chamadas em grupo**:
  - Leitura da última mensagem real em `Notification.EXTRA_MESSAGES` (`MessagingStyle`), desbloqueio de atualizações de conteúdo com `FLAG_ONLY_ALERT_ONCE`, limpeza de `(N mensagens)` no título de grupos e pulso de reset + retry/ressincronização em `CHAR_ALERTS` (`0410`).
  - Prioridade de `conversationTitle` / `EXTRA_TITLE` para chamadas em grupo, restrição de `isCallCandidate` para apps/CallStyle reais e isolamento por `activeNotificationCallKey` para nunca trocar o nome de quem está ligando.
- **Boas-vindas guiadas e melhorias de interface**:
  - Nova tela inicial em Material 3 Expressive explicando todas as permissões (Bluetooth, Notificações, Localização o tempo todo e Bateria) antes de solicitá-las, além de guia passo a passo para ativar a leitura de notificações.
  - Botão `"Padrão msgs"` renomeado para `"Apps de mensagem"` com pluralização corrigida e aviso explicativo na opção de segundo plano sobre conexão automática ao subir na moto.

## [2.5.0] - 2026-12-06

### 🇺🇸 English
- **Bajaj bike model profiles & cluster-aware roundabout logic**:
  - Individual model selector (Dominar, Pulsar, and Freedom families) with alphabetical ordering and family filter chips.
  - Adapts roundabout exits to each cluster generation (7-spoke angular LCD vs literal ordinal Dot-Matrix/TFT) and hides handlebar/music controls on incompatible clusters.
- **Google Maps road incident alerts & smart app notifications**:
  - Detects Maps road incidents (police, speed camera, crash, stalled vehicle, roadwork, hazard) and displays them on the cluster as a brief 4-second call banner with real-call protection.
  - Smart notification lifecycle: blinks briefly on arrival, settles steady, and auto-clears when dismissed on the phone.
- **Final-leg straight-line GPS & WhatsApp call fix**:
  - Icon-proof final-leg GPS approach (`<= 500 m` distance convergence, faster close-range turn countdown `<= 120 m`, and GPS-only finish if Maps clears its notification early).
  - Fixed WhatsApp / WhatsApp Business incoming call caller name detection (`FLAG_GROUP_SUMMARY` on VoIP calls + Android 13+ `Person` extraction).
  - Added `ACCESS_BACKGROUND_LOCATION` ("Allow all the time") prompt, Cockpit warning banner, and 3-state status row.
- **Material 3 UI & documentation**:
  - Custom animated Material 3 `M3SwitchView`, cleaned-up Material icons, consolidated Cockpit + Perfil tabs (removed legacy simulator tabs), optional odometer/maintenance toggle, welcome dialog with PIX (copy-only) & Ko-fi support, and new docs under `docs/`.

### 🇧🇷 Português (BR)
- **Perfis de modelos Bajaj e rotatórias por painel**:
  - Seletor individual de modelos (Dominar, Pulsar e Freedom) em ordem alfabética com filtros por família.
  - Adapta saídas de rotatória para cada geração de painel (LCD segmentado 7 pontas vs Dot-Matrix/TFT ordinal) e exibe controles de guidão apenas em motos compatíveis.
- **Alertas de via do Google Maps e notificações inteligentes**:
  - Detecta polícia, radar, acidente, veículo parado, obra e perigo na via e exibe como chamada rápida de 4 s no painel (sem interromper ligações reais).
  - Notificações inteligentes: piscam ao chegar, estabilizam e apagam automaticamente quando limpas no celular.
- **Reta final por GPS e correção de chamadas do WhatsApp**:
  - Aproximação final à prova de troca de ícone (convergência de distância `<= 500 m`, contagem rápida abaixo de `120 m` e chegada automática via GPS mesmo se o Maps limpar a notificação antes).
  - Corrigida a exibição do nome do contato em ligações do WhatsApp / WhatsApp Business (`FLAG_GROUP_SUMMARY` em chamadas VoIP + leitura de `Person` no Android 13+).
  - Suporte a localização "Permitir o tempo todo" com aviso automático, banner no Cockpit e status em 3 níveis.
- **Interface Material 3 e documentação**:
  - Novo switch Material 3 animado (`M3SwitchView`), ícones revisados, abas consolidadas (Cockpit e Perfil), opção para desativar odômetro/revisões, tela de boas-vindas com PIX (cópia direta) e Ko-fi, e documentação em `docs/`.

## [2.4.4] - 2026-11-27

### 🇺🇸 English
- **Overhauled Google Maps icon recognition (`IconShapeClassifier`)**:
  - Dual-tone foreground extraction (`primaryMask` + `secondaryMask`) separates active routes from faded secondary branches for reliable Fork, Ramp, Keep, and Merge detection.
  - Hybrid 32×32 canonical template matching + arrow geometry descriptors accurately distinguish Straight, Slight (45°), Turn (90°), Sharp (135°), and U-Turn (180°) maneuvers while keeping 7-spoke roundabout detection intact.
  - 2D connected-component detection for composite Destination icons (Pin + Road left/right and centered Pin).
- **Improved destination arrival & startup navigation**:
  - Removed the false `1 km` straight-arrow fallback when Google Maps starts without a distance yet.
  - Displays a straight arrow with synced ETD while approaching the final destination (`> 40 m`), then automatically switches to the blinking arrival icon (`0 m`) for 25–35 s upon arrival or when the notification dismisses.
- **Calls & Bajaj LCD text fixes**:
  - Added US-ASCII transliteration (`á → a`, `ç → c`, `ã → a`, etc.) for calls, missed calls, alerts, and media so accented characters never render blank on the LCD.
  - Fixed stale phone numbers leaking into subsequent calls on Android 12+ and improved caller name extraction for WhatsApp and Dialer notifications.
- **F-Droid security & automated tests**:
  - Added `distributionSha256Sum` to `gradle-wrapper.properties` (resolving `insecure-gradlew`).
  - Added 21 JVM unit tests covering icon classification, ASCII transliteration, startup filtering, and destination arrival.

### 🇧🇷 Português (BR)
- **Nova engine de reconhecimento de ícones do Google Maps (`IconShapeClassifier`)**:
  - Extração Dual-Tone (`primaryMask` + `secondaryMask`) separa a rota ativa da via secundária esmaecida para detectar Bifurcação, Alça, Manter-se na faixa e Convergência.
  - Classificador híbrido (templates canônicos 32×32 + geometria da seta) diferencia com precisão Reto, Leve (45°), Curva (90°), Acentuada (135°) e Retorno (180°), mantendo a rotatória de 7 pontas intacta.
  - Detecção por componentes conectados 2D para ícones compostos de destino (Pino + Estrada à esquerda/direita e Pino central).
- **Chegada ao destino e início de rota corrigidos**:
  - Removido o bug de `1 km` linha reta ao iniciar a navegação antes de o Google Maps enviar a primeira distância real.
  - Exibe seta reta com ETD sincronizado na aproximação final (`> 40 m`) e muda automaticamente para o ícone de chegada piscando (`0 m`) por 25–35 s ao chegar ou quando a notificação some.
- **Correções em ligações e acentos no LCD Bajaj**:
  - Adicionada transliteração ASCII (`á → a`, `ç → c`, `ã → a`, etc.) em ligações, chamadas perdidas, alertas e mídia para não ficar espaço em branco no painel.
  - Corrigido reaproveitamento de número da ligação anterior no Android 12+ e melhorada a extração do nome real em ligações normais e WhatsApp.
- **F-Droid e testes automatizados**:
  - Adicionado `distributionSha256Sum` em `gradle-wrapper.properties` (removendo o aviso `insecure-gradlew`).
  - Adicionados 21 testes unitários cobrindo classificação de ícones, acentos, início de rota e chegada.

## [2.4.3] - 2026-11-23

### 🇺🇸 English
- **Reliable destination arrival detection**:
  - Arrival phrase checks now inspect all raw notification fields (`title`, `text`, `bigText`, `subText`, `textLines`) without discarding fields containing ETA/duration (e.g., `"0 min"`).
  - Automatic arrival detection on the final meters (`<= 25 m` remaining or `eta == 0` with `<= 40 m`) even when Google Maps shows only the destination name/address without an explicit *"arrived"* phrase.
  - GPS hybrid fallback now enters arrival state when total remaining distance reaches `<= 15 m`.
  - Ignored ambient summary notifications in `hasActiveGoogleMapsNotification()` so clearing the turn-by-turn notification near the destination triggers arrival reliably.

### 🇧🇷 Português (BR)
- **Detecção confiável de chegada ao destino**:
  - Verificação de frases de chegada agora lê todos os campos brutos da notificação (`title`, `text`, `bigText`, `subText`, `textLines`), sem descartar campos que contenham ETA/duração (ex.: `"0 min"`).
  - Detecção automática nos metros finais (`<= 25 m` restantes ou `eta == 0` com `<= 40 m`) mesmo quando o Google Maps exibe apenas o nome/endereço do local sem a palavra *"chegou"*.
  - Contagem regressiva por GPS no navegador híbrido agora dispara o estado de chegada quando a distância total restante atinge `<= 15 m`.
  - Notificações residuais/ambiente do Google Maps não bloqueiam mais o disparo de chegada ao encerrar a navegação próximo ao destino.

## [2.4.2] - 2026-11-23

### 🇺🇸 English

#### Roundabout Intelligence (7-Spoke Bajaj LCD Wheel)
- **7-spoke angular mapping (45° steps)**: `GoogleMapsIconParser` now reads the real geometric exit angle from the Google Maps notification icon and maps it directly to the Bajaj LCD's 7 radial arrows (`1` = 135°/4:30 sharp right, `2` = 90°/3:00 right, `3` = 45°/1:30 slight right, `4` = 0°/12:00 straight, `5` = 315°/10:30 slight left, `6` = 270°/9:00 left, `7` = 225°/7:30 U-turn/sharp left), automatically mirrored for left-hand traffic.
- **Language-independent visual priority**: The geometric exit angle extracted from the icon takes priority over ordinal exit numbers in text, working across any Google Maps language; expanded multilingual text fallback (EN, PT, ES, FR, DE) mapped to the 7-spoke wheel (`1st→2`, `2nd/straight→4`, `3rd→6`, `4th+/U-turn→7`; safe default `4`).
- **7 Google Maps–style HUD icons & i18n**: Added dedicated vector icons (`ic_arrow_roundabout_pos1`..`pos7`) and translatable exit direction labels (`roundabout_dir_1`..`7`) in `values/strings.xml` (EN) and `values-pt-rBR/strings.xml` (PT-BR), ready for Weblate.
- **Roundabout rotation direction (`'N'` vs `'U'`)**: Preserved `'N'` (`ARROW_ROUNDABOUT_LEFT_SOLID`) for counter-clockwise (right-hand traffic / Brazil) and `'U'` (`ARROW_ROUNDABOUT_RIGHT_SOLID`) for clockwise (left-hand traffic), with corrected protocol comments in `BajajProtocol.kt`.

#### Fixed (Google Maps & TBT Navigation)
- **False roundabout on standard turns**: Required `>= 7` of 8 ring octants in bitmap detection and prevented a roundabout icon heuristic from overriding explicit turn instructions (e.g., *"Turn left"*).
- **90° turns vs. sharp turns & U-turns**: Improved arrow classification using arrowhead tip height (`tipAvgNormY`) and added dedicated U-turn detection (`detectUTurnFromMask`).
- **Opaque-background notification icons**: Added luminance-contrast fallback to extract arrow geometry when the notification icon lacks a transparent alpha cutout.
- **Destination arrival detection**: Added destination pin silhouette detection (`isDestinationPinShape`), expanded localized arrival phrases, and prioritized explicit arrival text over ambiguous bitmaps.

---

### 🇧🇷 Português (BR)

#### Inteligência de Rotatórias (7 posições angulares do LCD Bajaj)
- **Mapeamento angular de 7 pontas (45° em 45°)**: o `GoogleMapsIconParser` agora lê o ângulo real da seta de saída no ícone da notificação do Google Maps e converte diretamente para a posição `1..7` do painel LCD da moto (`1` = 135°/4h30 fechada à direita, `2` = 90°/3h direita, `3` = 45°/1h30 leve à direita, `4` = 0°/12h em frente, `5` = 315°/10h30 leve à esquerda, `6` = 270°/9h esquerda, `7` = 225°/7h30 retorno/fechada à esquerda), com espelhamento automático para mão esquerda.
- **Prioridade visual independente de idioma**: a posição angular extraída do ícone tem prioridade sobre o número ordinal em texto, funcionando em qualquer idioma do Google Maps; fallback por texto ampliado (PT, EN, ES, FR, DE) alinhado ao disco de 7 posições (`1ª→2`, `2ª/em frente→4`, `3ª→6`, `4ª+/retorno→7`; padrão seguro `4`).
- **7 ícones estilo Google Maps no HUD + Multilíngue**: adicionados vetores dedicados (`ic_arrow_roundabout_pos1`..`pos7`) e legendas traduzíveis (`roundabout_dir_1`..`7`) em `values/strings.xml` (EN) e `values-pt-rBR/strings.xml` (PT-BR), prontos para o Weblate.
- **Sentido de giro da rotatória (`'N'` vs `'U'`)**: mantido `'N'` (`ARROW_ROUNDABOUT_LEFT_SOLID`) para giro anti-horário (Brasil / mão direita) e `'U'` (`ARROW_ROUNDABOUT_RIGHT_SOLID`) para giro horário (mão esquerda), com documentação corrigida em `BajajProtocol.kt`.

#### Corrigido (Google Maps & Navegação TBT)
- **Falso positivo de rotatória em curvas simples**: exigência de cobertura de `>= 7` de 8 octantes no anel do bitmap e bloqueio para que um ícone detectado como rotatória nunca sobrescreva uma instrução explícita de curva no texto (ex.: *"Vire à esquerda"*).
- **Curvas de 90° vs. curvas fechadas e retornos**: classificação de setas baseada na altura média da ponta da seta (`tipAvgNormY`) e detecção dedicada de retorno em U (`detectUTurnFromMask`).
- **Ícones com fundo opaco**: fallback por contraste de luminância para extrair o formato da seta quando o ícone da notificação não tem recorte alfa transparente.
- **Chegada ao destino**: detecção da silhueta de pino de destino no bitmap (`isDestinationPinShape`), ampliação das frases de chegada em português (*"O destino estará..."*, *"destino fica"*, *"chegou"*) e priorização do texto explícito de chegada.

## [2.4] (versionCode 6)

### 🇺🇸 English
- Animated battery charging bar indicator on the cluster.
- Improved Google Maps notification & roundabout icon parsing.
- Internationalization support (English default + Brazilian Portuguese, Weblate ready).
- Material Design 3 project support card (PIX & Ko-fi).

### 🇧🇷 Português (BR)
- Animação de barras de bateria carregando no painel.
- Revisão do parser de notificações e ícones de rotatória do Google Maps.
- Suporte a internacionalização (Inglês padrão + Português BR).
- Card de apoio ao projeto em Material Design 3 (PIX e Ko-fi).
