# Levantamento Técnico dos Painéis Bajaj e Roadmap de Evolução — RideNav Link

Este documento apresenta o levantamento técnico das gerações de painéis de instrumentos das motocicletas e scooters da **Bajaj** equipadas com conectividade Bluetooth / **Bajaj Ride Connect**, comparando hardware, funcionalidades suportadas e oportunidades de evolução no **RideNav Link**.

---

## 1. Visão Geral do Ecossistema de Painéis Bajaj

A Bajaj utiliza diferentes arquiteturas de painel conforme a geração e categoria do veículo. No protocolo BLE GATT observado nos painéis LCD e Dot-Matrix compatíveis com o **RideNav Link**, a comunicação ocorre por **6 características GATT** sob o sufixo `-676e-6972-6565-6e69-676e4543544f` (detalhadas em [COMMUNICATION_PROTOCOL_REPORT.md](../COMMUNICATION_PROTOCOL_REPORT.md)).

### Geração 1 — LCD Negativo Segmentado + Bluetooth (BLE GATT)
- **Modelos típicos:** Pulsar N160, Pulsar N250, Pulsar NS160, Pulsar NS200 (versões LCD 2024+), Pulsar N150, Pulsar NS125, Freedom 125 (Disc LED), RS200 (LCD conectada).
- **Hardware do visor:** Painel LCD monocromático invertido (fundo escuro com segmentos claros) com área alfanumérica dedicada para rua/contato/alerta (até 32 bytes US-ASCII) e ícones fixos segmentados para setas, bateria do celular, sinal de rede, chamada e mensagem/SMS.
- **Recursos no painel:**
  - Navegação Turn-by-Turn (TBT) com setas direcionais (fixas e piscantes a `< 100 m` ou `< 40 m` no destino), distância até a manobra, ETD (distância total), ETA e posição de saída na rotatória (`1..7` em roda angular de 45°).
  - Telemetria do smartphone: porcentagem da bateria (com animação de carregamento), barras de sinal de rede e indicador de fone/intercomunicador HFP.
  - Chamadas: exibição do identificador do chamador, aceitar/rejeitar ligação pelos botões do punho esquerdo e resposta rápida automática por SMS.
  - Notificações de mensagens: alerta piscante para SMS (`type = 1` em `CHAR_ALERTS`) e aplicativos de mensagens (`type = 2` em `CHAR_ALERTS`), além de aviso persistente de chamada perdida (`CHAR_CALLS`).
  - Controles do punho (`CHAR_CONTROLS` `0A10`): atendimento/recusa de chamada, comando "Levar para casa" (*Take Me Home*), controle de mídia e volume.
- **Limitações de hardware conhecidas:**
  - Não possui segmentos para caracteres acentuados (`á`, `ç`, `ã`, etc.) — exigindo transliteração para US-ASCII (`BajajProtocol.sanitizeForClusterLcd`).
  - Segmentos específicos de **Balsa (`Y`/`y`)** e **Trem (`T`)** não existem na maioria dos visores segmentados da linha.

### Geração 2 — LCD Colorido Bonded-Glass + Inset Dot-Matrix (BLE GATT)
- **Modelos típicos:** Pulsar NS400Z (lançamento), Dominar 250 / Dominar 400 (painel unificado 2025/2026 sem visor secundário no tanque).
- **Hardware do visor:** Tela principal colorida LCD com vidro colado (*bonded-glass*) somada a um bloco matricial (*dot-matrix*) dedicado à conectividade e navegação, além de porta USB-C no cockpit.
- **Recursos adicionais:**
  - Melhor legibilidade para nomes de rua, contatos e títulos de música (`CHAR_MEDIA` `0610`: título, álbum, artista, duração e tempo decorrido).
  - Navegação TBT integrada com suporte ao controle de música (play/pause, próxima/anterior) e alternância de telas pelo comando no punho esquerdo (`pagePlaylist`).
  - Leitura embarcada da moto: indicador de marcha, IFE/AFE/DTE, modos de pilotagem (*Road, Rain, Off-Road, Sport*), controle de tração (TCS) e *Lap Timer* (na NS400Z).

### Geração 3 — TFT Colorido 5" (Bluetooth + Wi-Fi Local)
- **Modelos típicos:** Pulsar NS400Z (atualizada), Pulsar NS200 TFT, Dominar 400 TFT (variantes topo de linha 2025/2026).
- **Hardware do visor:** Painel TFT colorido de 5 polegadas de alta resolução com conectividade híbrida (BLE + Wi-Fi local).
- **Recursos adicionais do sistema oficial:**
  - Espelhamento visual de mapa (*Google Maps mirroring* via Wi-Fi local / banda estendida) além do modo TBT padrão via BLE.
  - Armazenamento digital de documentos (CNH, CRLV/RC, seguro) gerenciado pelo app.
  - Em modelos tourer equipados, leitura de TPMS (pressão dos pneus), modos de pilotagem e *Lap Timer*.
- **Compatibilidade com o RideNav Link:** Mantém suporte à camada BLE GATT para TBT, chamadas, alertas, status do telefone e mídia quando pareado via perfil BLE padrão; espelhamento gráfico completo via Wi-Fi é exclusivo do protocolo proprietário de vídeo/mapa do TFT.

### Ecossistema Elétrico — Bajaj Chetak (LCD Colorido / TFT 5" Touchscreen)
- **Modelos típicos:** Chetak Urbane, Premium, Series 30 e Series 35 (exceto versões de entrada sem módulo conectado, como C25).
- **Arquitetura:** Utiliza aplicativo dedicado (**Chetak App**) e pacote **TecPac** nos modelos avançados.
- **Recursos:** TBT, chamadas, SMS, controle de música, estado de carga/autonomia da scooter, geofencing, alertas de queda e imobilização remota.

---

## 2. Matriz Comparativa de Funcionalidades

| Funcionalidade | Gen 1 (LCD Segmentado) | Gen 2 (LCD + Dot-Matrix) | Gen 3 (TFT 5") | Chetak (EV) | Suporte atual no RideNav Link |
|---|---|---|---|---|---|
| **Turn-by-Turn (Setas + Distância)** | Sim | Sim | Sim | Sim (TecPac) | **Completo** (`CHAR_TBT` `0110`) |
| **Rotatória Angular 7 Pontas** | Sim (`1..7`) | Sim (`1..7`) | Sim | Parcial | **Completo** (análise visual + texto) |
| **Nome da Rua / ETD / ETA** | Até 32 chars ASCII | Sim | Sim | Sim | **Completo** (`CHAR_TBT` `0110`) |
| **Espelhamento de Mapa (Wi-Fi)** | Não | Não | Sim | Não | Não aplicável (foco BLE offline) |
| **Chamada Recebida / Ativa + ID** | Sim | Sim | Sim | Sim | **Completo** (`CHAR_STATUS` `0210`) |
| **Atender/Rejeitar pelo Punho** | Sim | Sim | Sim | Sim | **Completo** (`CHAR_CONTROLS` `0A10`) |
| **Resposta Rápida por SMS** | Sim | Sim | Sim | Sim | **Completo** |
| **Alertas Piscantes (SMS / Apps)** | Sim | Sim | Sim | Sim | **Completo** (`CHAR_ALERTS` `0410`) |
| **Alertas de Via (Polícia / Radar)** | Via `CHAR_ALERTS` | Via `CHAR_ALERTS` | Via `CHAR_ALERTS` | — | **Novo** (integrado via Maps → `CHAR_ALERTS`) |
| **Chamadas Perdidas** | Sim | Sim | Sim | Sim | **Completo** (`CHAR_CALLS` `0310`) |
| **Controle & Metadados de Mídia** | Parcial (comandos) | Sim (título/artista/tempo) | Sim | Sim | **Completo** (`CHAR_MEDIA` `0610`) |
| **Bateria e Sinal do Celular** | Sim | Sim | Sim | Sim | **Completo** (`CHAR_STATUS` `0210`) |
| **Modo Pilotagem / TCS / TPMS / Lap** | Não | Nativo da moto | Nativo da moto | Nativo EV | Leitura interna da ECU (fora do BLE) |

---

## 3. Oportunidades e Melhorias Mapeadas para o RideNav Link

Com base nas capacidades reais do hardware Bajaj e nas características GATT disponíveis, as seguintes evoluções direcionam o amadurecimento do aplicativo:

1. **Perfis por Geração de Painel (`BikeClusterProfile` — Rotatória e Permissões por Moto):**
   - **Implementado nesta versão:** Seleção automática (pelo nome BLE da moto) ou manual no Cockpit entre 3 gerações de painel:
     - **LCD Segmentado (7 pontas)** (*Pulsar N160, N250, NS160, NS200 LCD, N150, NS125, Freedom 125, RS200 LCD*): usa mapeamento angular de 7 pontas na rotatória (`1ª→2`, `2ª→4`, `3ª→6`, `4ª+→7`).
     - **LCD Colorido + Dot-Matrix** (*Dominar 250/400 2025+, Pulsar NS400Z*) e **TFT Colorido 5"**: usam o número ordinal literal da saída na rotatória (`1ª→1`, `2ª→2`, `3ª→3`, `4ª→4`) para evitar exibir a 4ª saída quando a saída real é a 1ª ou 2ª.
2. **Alertas de Incidentes Viários do Google Maps como Breve Ligação (`CHAR_STATUS` `CALL_INCOMING`):**
   - **Implementado nesta versão:** Avisos de **Polícia**, **Radar**, **Acidente**, **Obra**, **Faixa/Via interditada**, **Veículo parado**, **Objeto na pista**, **Via alagada/Neblina** e **Trânsito intenso** são exibidos na tela do painel por **10 segundos** simulando uma breve chamada recebida (`POLICIA A FRENTE`, `RADAR A FRENTE`, etc.) e encerrados automaticamente sem interromper ligações reais.
3. **Ciclo de Vida Inteligente de Notificações (`CHAR_ALERTS` → Limpeza):**
   - **Implementado nesta versão:** Ao chegar uma notificação de app monitorado, o aviso é enviado exclusivamente via `CHAR_ALERTS` (`ALERT_SMS` para SMS ou `ALERT_WHATSAPP` para outros apps), acendendo o **ícone de mensagem** no painel (sem desviar para `CHAR_CALLS`/chamada perdida), e **apaga automaticamente** assim que todas as notificações daquele grupo forem limpas no celular (`clearSmartAppAlertsIfActive`).
4. **Precisão Visual e de Recursos nas Manobras do Google Maps (`GoogleMapsIconParser`):**
   - **Implementado nesta versão:** Mapeamento completo dos nomes de recursos reais do Google Maps (`maneuver_roundabout_enter_and_exit_*` com resolução angular 1..7, `maneuver_off_ramp_*`, `maneuver_on_ramp_*`, `maneuver_depart`, `maneuver_name_change`) e classificação geométrica aprimorada para `Merge` de caminho único.
5. **Experiência Focada em Pilotagem (Remoção de Áreas de Teste):**
   - **Implementado nesta versão:** Remoção completa das abas e simuladores de teste manual, consolidando a interface em **Cockpit** e **Perfil** com diagnóstico ao vivo somente leitura.
4. **Evoluções Futuras Recomendadas:**
   - **Suporte dedicado a perfis de mídia no Dot-Matrix/TFT:** Exibição adaptativa de caracteres estendidos caso versões TFT aceitem UTF-8 além do US-ASCII.
   - **Filtro inteligente de prioridade de alertas:** Cooldown configurável por tipo de incidente viário e silenciamento automático próximo a manobras críticas (`< 100 m`).
   - **Exportação de histórico de revisões e viagens:** Backup local (JSON/CSV) do odômetro GPS e plano de revisões Bajaj.
