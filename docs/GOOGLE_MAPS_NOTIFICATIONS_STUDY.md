# Estudo do APK do Google Maps: Notificações, Geometrias de Manobra e Incidentes Viários

Este documento consolida a análise técnica realizada diretamente sobre o pacote oficial do **Google Maps** extraído via ADB do dispositivo conectado. Todos os nomes de recursos, strings e caminhos vetoriais listados abaixo seguem a metodologia *evidence-based* (`seen` vs `inferred`).

---

## 1. Metadados do Pacote Analisado (`seen`)

- **Pacote:** `com.google.android.apps.maps`
- **Version Code:** `1068916962`
- **Version Name:** `26.49.00.1032234246`
- **Splits inspecionados (cópia isolada em `/tmp/re/gmaps`):**
  - `base.apk` (74 MB)
  - `split_config.pt.apk` (1,4 MB — localização `pt-rBR`)
  - `split_config.xxhdpi.apk` (1,4 MB — recursos raster `xxhdpi`)

---

## 2. Catálogo de Ícones de Manobra e Geometrias (`seen`)

No `base.apk`, todos os ícones modernos de manobra de navegação (`drawable/maneuver_*`) são **Vector Drawables XML** com viewport `24 × 24` (`viewportWidth=24`, `viewportHeight=24`), usando `#ff000000` como cor base e `fillAlpha=0.5` para separar visualmente a via secundária/não-seguida da rota ativa.

### 2.1 Padrões Geométricos Observados nos Vector Drawables

1. **Seta Simples de Caminho Único (`paths = 1`, sem `fillAlpha = 0.5`):**
   - `maneuver_straight` (`res/nCW.xml`) e `maneuver_name_change` (`res/yPH.xml`): Haste central vertical (`x=10.75..13.25`) até `y=21` e ponta centrada em `(12, 3)`.
   - `maneuver_depart` (`res/FLR.xml`): Idêntica à reta, porém com dois traços pontilhados na base (`y=16..18` e `y=19..21`).
   - `maneuver_turn_normal_left/right` (`res/6oh.xml`, `res/yhi.xml`): Haste sobe pela borda oposta, curva de 90° (`r=5`), ponta horizontal em `y=9.5` (`x=2` ou `x=22`).
   - `maneuver_turn_slight_left/right` (`res/5PL.xml`, `res/0D5.xml`): Curva diagonal ascendente a ~45° para o canto superior (`(6,3)` ou `(18,3)`).
   - `maneuver_turn_sharp_left/right` (`res/3kY.xml`, `res/0om.xml`): Sobe até arco superior (`y=4.24..6.74`) e retorna diagonalmente para baixo (`~135°`, ponta em `y=18`).
   - `maneuver_u_turn_left/right` (`res/eCq.xml`, `res/rjO.xml`): Duas pernas verticais paralelas unidas por arco semicircular no topo (`y=3`) e ponta apontando para baixo (`y=19`).
   - **`maneuver_on_ramp_*` (`res/VQ2.xml`..`res/L2Y.xml`):** Reutilizam exatamente os mesmos paths de caminho único de `maneuver_turn_*` (sem via secundária esmaecida).
   - **`maneuver_off_ramp_slight_*` / `sharp_*` / `u_turn_*`:** Também utilizam caminho único sem `fillAlpha=0.5`.
   - **`maneuver_merge` (`res/td5.xml`), `maneuver_merge_left` (`res/xaS.xml`), `maneuver_merge_right` (`res/dJr.xml`):** Todas compartilham **o mesmo caminho único simétrico em Y** (`paths = 1`), com duas pernas inferiores separadas (`x≈5.75..8.25` e `x≈15.75..18.25` em `y=21`) convergindo para uma única seta reta centrada no topo `(12, 3)`.

2. **Ícones Dual-Tone (`paths = 2`, com `fillAlpha = 0.5` na via secundária):**
   - `maneuver_fork_left/right` (`res/rYE.xml`, `res/Z2-.xml`) e `maneuver_keep_left/right` (`res/agO.xml`, `res/RQu.xml`): Compartilham exatamente os mesmos dois paths em Y — ramo secundário esmaecido (`fillAlpha=0.5`) e ramo ativo sólido a 45°.
   - `maneuver_off_ramp_keep_left/right` (`res/8Rd.xml`, `res/4yo.xml`) e `maneuver_on_ramp_keep_left/right` (`res/QlM.xml`, `res/b0G.xml`): Reutilizam a mesma geometria Dual-Tone de `fork`/`keep`.
   - `maneuver_off_ramp_normal_left/right` (`res/yaG.xml`, `res/Djm.xml`): Barra vertical reta esmaecida (`M17.5,3h2.5v18h-2.5z` ou `M4,3h2.5v18h-2.5z`, `fillAlpha=0.5`) + seta curva de saída sólida (`fillAlpha=1.0`).

3. **Rotatórias (`maneuver_roundabout_*`, `paths = 2`, `fillAlpha = 0.5` no anel não percorrido):**
   - O anel da rotatória possui centro deslocado conforme o ângulo de saída (ou centrado em `(12, 13.5)` na saída reta `PL_.xml`), com o arco completo de fundo em `fillAlpha=0.5` e o percurso ativo + seta de saída sólidos.
   - Variantes explícitas encontradas no APK:
     - `maneuver_roundabout_enter_and_exit_ccw` / `_cw`
     - Sufixos angulares: `_sharp_right`, `_normal_right`, `_slight_right`, `_straight`, `_slight_left`, `_normal_left`, `_sharp_left`, `_u_turn`
     - Genéricos: `maneuver_roundabout_enter_ccw` / `_cw`, `maneuver_roundabout_exit_ccw` / `_cw`

4. **Destino (`paths = 1`, composto ou pino único):**
   - `maneuver_destination` (`res/w6u.xml`) e `maneuver_destination_straight` (`res/M1a.xml`): Pino em gota centralizado com furo circular interno (`(12, 10)`).
   - `maneuver_destination_left` (`res/yzS.xml`) e `maneuver_destination_right` (`res/i4_.xml`): Pino deslocado à esquerda (`cx=7`) ou à direita (`cx=17`) + estrada em perspectiva com faixa central tracejada no lado oposto.

### 2.2 Implicações Diretas no Classificador do RideNav Link
- **Lacuna identificada (`seen` -> corrigido):**
  1. Em `GoogleMapsIconParser.parseResourceName`, os nomes reais `maneuver_depart`, `maneuver_name_change`, `maneuver_off_ramp_normal_*`, `maneuver_on_ramp_normal_*` e os sufixos angulares de rotatória (`_slight_right`, `_normal_right`, `_straight`, `_slight_left`, `_normal_left`, `_sharp_left`, `_u_turn`, `_sharp_right`) não tinham mapeamento completo para o código ou para os raios `1..7` da rotatória Bajaj.
  2. Em `IconShapeClassifier`, o ícone `maneuver_merge` real do Google Maps em notificações pode chegar como **caminho único simétrico em Y** (sem pixel esmaecido de `secondaryMask`). Um detector geométrico específico para **Y-Merge simétrico de caminho único** evita que esse formato seja confundido com seta reta (`G`).

---

## 3. Notificações de Navegação e Incidentes Viários (EN + PT-BR) (`seen`)

### 3.1 Formatos de Notificação de Manobra
- `DA_NOTIFICATION_STEP_FORMAT`: `"{0} - {1}"` (EN e PT-BR)
- `DA_ONTO`: `"onto {0}"` / `"para {0}"`
- `DA_TOWARD`: `"toward {0}"` / `"em direção a {0}"`
- `DA_DESTINATION_REACHED`: `"You have arrived"` / `"Você chegou"`
- `DA_REROUTING` / `STATUS_REROUTING`: `"Rerouting..."` / `"Traçando novo trajeto..."`

### 3.2 Catálogo Completo de Alertas de Polícia, Radares e Incidentes Viários (`seen`)

O Google Maps possui um conjunto padronizado de strings para incidentes e alertas de trânsito exibidos durante a navegação (`MIDTRIP_UGC_*`, `REPORTED_*`, `*_LABEL`, `*_WARNING_TITLE`):

| Categoria | Resource IDs (`base.apk`) | Texto em Inglês (`seen`) | Texto em Português BR (`seen`) | Ação no RideNav Link (`CHAR_ALERTS`) |
|---|---|---|---|---|
| **Polícia / Blitz** | `POLICE_LABEL`, `REPORTED_POLICE`, `MIDTRIP_UGC_VOTE_QUESTION_POLICE_PRESENCE` | `"Police"`, `"Police reported"`, `"Are police still there?"`, `"Police ahead"` | `"Polícia"`, `"Polícia reportada à frente"`, `"A polícia ainda está no local?"`, `"Polícia à frente"` | `"POLICIA A FRENTE"` |
| **Radar Móvel / Câmera** | `SPEED_TRAP_LABEL`, `REPORTED_SPEED_TRAP`, `MOBILE_SPEED_CAMERA_LABEL`, `REPORTED_MOBILE_SPEED_CAMERA`, `SPEED_CAMERA_WARNING_TITLE`, `SPEED_CAMERA_ZONE_WARNING_TITLE`, `MIDTRIP_UGC_VOTE_QUESTION_MOBILE_SPEED_CAMERA` | `"Speed trap"`, `"Speed trap reported"`, `"Mobile speed camera"`, `"Mobile speed camera reported"`, `"Speed camera"`, `"High Vigilance Zone"`, `"Is a camera still there?"` | `"Radar móvel"`, `"Radar móvel reportado à frente"`, `"Radar de velocidade móvel"`, `"Radar de velocidade móvel reportado à frente"`, `"Radar de velocidade"`, `"Área com muitos radares"`, `"Ainda há uma câmera no local?"` | `"RADAR A FRENTE"` |
| **Acidente** | `CRASH_LABEL`, `MIDTRIP_UGC_VOTE_QUESTION_CRASH` | `"Crash"`, `"Crash ahead"`, `"Is a crash still there?"` | `"Acidente"`, `"Acidente à frente"`, `"Ainda há um acidente?"` | `"ACIDENTE A FRENTE"` |
| **Obra na via** | `CONSTRUCTION_LABEL`, `MIDTRIP_UGC_VOTE_QUESTION_CONSTRUCTION` | `"Construction"`, `"Construction ahead"`, `"Is construction still there?"` | `"Obra"`, `"Obra à frente"`, `"Ainda há obras no local?"` | `"OBRAS A FRENTE"` |
| **Faixa interditada** | `LANE_CLOSURE_LABEL`, `MIDTRIP_UGC_VOTE_QUESTION_LANE_CLOSURE` | `"Lane closure"`, `"Is a lane still closed?"` | `"Faixa interditada"`, `"Ainda há uma faixa fechada?"` | `"FAIXA INTERDITADA"` |
| **Via interditada** | `ROAD_CLOSURE_LABEL`, `REPORTED_ROAD_CLOSURE`, `MIDTRIP_UGC_ROAD_CLOSURE_REROUTE_PROMPT_TITLE`, `MIDTRIP_UGC_VOTE_QUESTION_SUSPECTED_ROAD_CLOSURE` | `"Road closure"`, `"Road closure reported"`, `"Rerouting to avoid road closure"`, `"Is this road closed?"` | `"Via interditada"`, `"Via interditada reportada"`, `"Criando novo trajeto para evitar via interditada"`, `"Essa via está fechada?"` | `"VIA INTERDITADA"` |
| **Veículo parado** | `STALLED_VEHICLE_LABEL`, `REPORTED_STALLED_VEHICLE` | `"Stalled vehicle"`, `"Stalled vehicle reported"` | `"Veículo parado"`, `"Veículo parado reportado à frente"` | `"VEICULO PARADO"` |
| **Objeto na pista** | `OBJECT_ON_ROAD_LABEL`, `REPORTED_OBJECT_ON_ROAD`, `MIDTRIP_UGC_VOTE_QUESTION_OBJECT_ON_ROAD` | `"Object on road"`, `"Object on road reported"`, `"Is an object still there?"` | `"Objeto na via"`, `"Objeto na via reportado à frente"`, `"Ainda há um objeto no local?"` | `"OBJETO NA PISTA"` |
| **Via alagada / Neblina** | `FLOOD_LABEL`, `FLOOD_ROAD_CONDITION_INFO`, `MIDTRIP_UGC_VOTE_QUESTION_FLOOD`, `MIDTRIP_UGC_VOTE_QUESTION_FOG` | `"Flooded road"`, `"This road may be waterlogged"`, `"Is the road still flooded?"`, `"Is visibility still low?"` | `"Via alagada"`, `"Esta via pode estar alagada"`, `"A via ainda está alagada?"`, `"A visibilidade continua baixa?"` | `"VIA ALAGADA"` / `"NEBLINA NA VIA"` |
| **Trânsito intenso** | `HEAVY_TRAFFIC`, `COMMUTE_NOTIFICATION_HEAVY_TRAFFIC`, `VIA_HEAVY_TRAFFIC_ROADS_IN_TWO_WHEELER` | `"Heavy traffic"`, `"Drive via %1$s · Heavy traffic"` | `"Trânsito intenso"`, `"Dirija pela %1$s · Trânsito intenso"` | `"TRANSITO INTENSO"` |

### 3.3 Padrões de Frase Dinâmica de Alerta (`MIDTRIP_UGC_VOTE_PROMPT_INCIDENT_*`)
No Maps, quando um alerta aparece durante a navegação, ele usa os templates:
- `"%1$s ahead"` / `"%1$s à frente"`
- `"%1$s in %2$s"` / `"%1$s em %2$s"`
- `"%1$s nearby"` / `"%1$s por perto"`
- `"For next %1$s"` / `"Nos próximos %1$s"`

**Nota de segurança contra falsos positivos (`inferred`):** Como nomes de ruas podem conter palavras como *"Polícia"* (ex.: *"Av. Polícia Militar"*), o parser do RideNav Link exige contexto de incidente (como `"a frente"`, `"ahead"`, `"por perto"`, `"nearby"`, `"reportad"`, `"reported"`, `"radar"`, `"speed trap"`, `"speed camera"`, `"ainda"`, `"still there"`, ou notificação isolada sem instrução de curva) antes de disparar o alerta no painel.
