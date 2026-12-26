# Arquitetura e Organização do Código — RideNav Link

Este documento descreve a organização final do aplicativo Android **RideNav Link** após o amadurecimento da interface (remoção de todas as telas e controles de teste manual) e a integração dos alertas viários do Google Maps.

---

## 1. Estrutura de Pacotes e Módulos (`ride_nav_link/app/src/main/java/com/custom/ridenavlink/`)

| Arquivo | Responsabilidade |
|---|---|
| `BajajBridgeApp.kt` | Classe `Application`; inicializa `AppPreferences`, `BajajBleManager` e `MaintenanceManager`. |
| `BajajProtocol.kt` | Codificador/decodificador dos pacotes binários BLE GATT (`CHAR_TBT`, `CHAR_STATUS`, `CHAR_CALLS`, `CHAR_ALERTS`, `CHAR_MEDIA`, `CHAR_CONTROLS`), tabela de códigos ASCII de manobras, limiares de piscar (`< 40 m` destino, `< 100 m` curvas) e transliteração US-ASCII para o LCD Bajaj. |
| `BajajBleManager.kt` | Gerencia varredura BLE, conexão GATT, fila serializada de escrita/leitura, polling de controles do punho (`700 ms`), estado de bateria/sinal/fone, chamadas e integração com o `MapsHybridNavigator`. |
| `BajajForegroundService.kt` | Serviço em primeiro plano (`connectedDevice` / `location`) com reconexão automática e notificação persistente. |
| `MapsNotificationListener.kt` | `NotificationListenerService` que captura em tempo real: (1) chamadas de telefone e WhatsApp, (2) navegação TBT e alertas viários do Google Maps (polícia, radar, acidente, obras, etc.), (3) sessões de mídia (`MediaSessionManager`) e (4) alertas de aplicativos permitidos. |
| `GoogleMapsNotificationParser.kt` | Parser textual multilíngue (PT-BR / EN / ES / FR / DE) para distância de manobra, distância total (ETD), ETA, saída de rotatória, chegada ao destino, recálculo de rota e detecção de alertas viários (`detectRoadAlert`). |
| `GoogleMapsIconParser.kt` | Extração do ícone de manobra da notificação do Maps (via nome do recurso no APK do Maps ou análise visual do bitmap com detecção de anel de rotatória de 7 pontas). |
| `IconShapeClassifier.kt` | Classificador geométrico puro em Kotlin para bitmaps de setas do Google Maps (destino pino+estrada/pino único, retorno em U, detecção Dual-Tone de bifurcação/alça/manter/convergência, Y-merge de caminho único e templates canônicos `32 × 32`). |
| `MapsHybridNavigator.kt` | Odômetro híbrido via GPS para interpolar/suavizar a distância entre atualizações de notificação do Google Maps e detectar chegada mesmo quando a notificação some. |
| `MaintenanceManager.kt` | Odômetro acumulado por GPS, calibração e plano de revisões Bajaj (1ª revisão em 1.000 km e subsequentes a cada 5.000 km / 6 meses). |
| `AppPreferences.kt` | Persistência local via `SharedPreferences` (moto fixada, apps de alerta, modo de exibição no painel, alertas viários do Maps, sentido da rotatória, SMS rápido, odômetro e revisões). |
| `M3DesignSystem.kt` | Tokens de cor, tipografia e superfícies Material Design 3 (`DynamicColors` + modo claro/escuro adaptativo). |
| `MainActivity.kt` | Interface principal em **2 abas** (**Cockpit** e **Perfil**), com Cluster Virtual em tempo real, pareamento BLE, configurações do Google Maps (incluindo alertas de trânsito/polícia), permissões, odômetro/revisões e **Diagnóstico ao vivo** somente leitura no Perfil. |
| `BootCompletedReceiver.kt` | Reinício automático do serviço após boot quando habilitado. |

---

## 2. Fluxo de Interface (2 Abas)

1. **Cockpit (`activeTabIndex = 0`):**
   - **Tela de Boas-Vindas (inicialização):** Mensagem informando que é um projeto independente em desenvolvimento contínuo (sem acesso físico a todos os painéis Bajaj) e com meta de publicação na Google Play Store via apoio da comunidade, com opção *"Não mostrar novamente"*.
   - **Cluster Virtual (Hero):** Prévia em tempo real do painel da moto (manobra atual, distância, nome da rua/via e banner de chamada ativa) + faixa de telemetria (bateria, sinal e chamada).
   - **Moto fixada & Dispositivos Bluetooth:** Varredura, pareamento, fixação e renomeação local da moto.
   - **Navegação (Google Maps):** Status do listener, última captura, botão para abrir o Maps e toggle para **Alertas de trânsito e polícia (Maps)**.
   - **Modelo da moto:** Seletor em ordem alfabética dos modelos Bajaj (`BajajBikeModel`), controlando automaticamente a lógica da rotatória e exibindo **Controles e integrações** somente para motos compatíveis.
   - **Notificações no painel:** Seletor de apps permitidos com ciclo inteligente (pisca → estabiliza → apaga ao limpar).
   - **Configurações recomendadas & Apoio ao projeto:** Segundo plano, otimização de bateria, permissões (incluindo localização precisa GPS) e cartão PIX / Ko-fi no rodapé.
2. **Perfil (`activeTabIndex = 1`):**
   - Perfil do piloto/moto, toggle para ativar/desativar **Odômetro estimado e revisões**, odômetro GPS e plano de revisões Bajaj.
   - Apoio ao projeto (PIX / Ko-fi).
   - **Diagnóstico ao vivo:** Cartão somente leitura exibindo o estado atual do listener, última captura do Maps, música, áudio/fone, chamadas, último alerta enviado, comandos do guidão e conexão BLE.

---

## 3. Pipeline de Alertas Viários e Notificações Inteligentes

1. **Alertas Viários como Breve Ligação (`detectRoadAlert` → `sendRoadAlertAsBriefCall`):**
   - `MapsNotificationListener.handleMapsNavigationNotification` analisa os textos do Google Maps via `GoogleMapsNotificationParser.detectRoadAlert(...)`.
   - Quando detectado (polícia, radar, acidente, obra, faixa/via interditada, etc.) e nenhuma ligação real está ativa, `BajajBleManager.sendRoadAlertAsBriefCall` envia o nome do evento em US-ASCII como `CALL_INCOMING` por **10 segundos** e retorna ao estado `CALL_NO_CALL` automaticamente (com cooldown de 45s por tipo).
2. **Ciclo Inteligente de Notificações de Apps (`sendSmartAppAlert` → `clearSmartAppAlertsIfActive`):**
   - Ao receber notificação de um app monitorado, `CHAR_ALERTS` (`0410`) exibe o aviso diretamente no **ícone de mensagem/SMS** do painel (`ALERT_SMS` para apps de SMS, `ALERT_WHATSAPP` para demais apps), sem usar `CHAR_CALLS` (ícone de chamada perdida).
   - Quando o usuário limpa as notificações monitoradas no celular (`onNotificationRemoved`), o app verifica `hasActiveMonitoredAppNotifications` e apaga `CHAR_ALERTS` automaticamente sem apagar chamadas perdidas reais.
3. **Perfis por Geração de Painel (`BikeClusterProfile`):**
   - Ajusta o cálculo de saída de rotatória entre modo **angular de 7 pontas** (LCD Segmentado — Pulsar N160/N250/NS160) e modo **ordinal literal `1..7`** (Dot-Matrix / TFT 5" — Dominar / NS400Z).

---

## 4. Documentação Relacionada

- [COMMUNICATION_PROTOCOL_REPORT.md](../COMMUNICATION_PROTOCOL_REPORT.md) — Especificação dos pacotes BLE GATT.
- [BAJAJ_CLUSTERS_ANALYSIS.md](BAJAJ_CLUSTERS_ANALYSIS.md) — Levantamento completo dos painéis Bajaj e evolução do app.
- [GOOGLE_MAPS_NOTIFICATIONS_STUDY.md](GOOGLE_MAPS_NOTIFICATIONS_STUDY.md) — Estudo de engenharia reversa do APK do Google Maps.
