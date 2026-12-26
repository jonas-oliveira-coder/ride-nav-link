# Estudo Completo do APK do Google Maps — Notificações de Rota e Catálogo de Ícones

> [!NOTE]
> **APK analisado:** `com.google.android.apps.maps` **v26.48.01.1027729593** (`versionCode = 1068905304`, `minSdk = 29`, `targetSdk = 37`).  
> Todos os dados, IDs de recursos (`0x7f...`), classes DEX e ícones abaixo foram extraídos diretamente do APK oficial e cruzados com o código atual do **RideNav Link**.

---

## 1. Como o Google Maps Constrói as Notificações de Rota

A análise do bytecode DEX (`classes5.dex` e `classes7.dex`) revelou que o Google Maps possui **dois caminhos** de construção de notificação durante a navegação ativa (`CATEGORY_NAVIGATION`, grupo `navigation_status_notification_group`):

1. **Modo Clássico (`Lbmoy;.d`, `classes7.dex`):**
   - `smallIcon`: fixo em `R.drawable.nav_notification_icon` (`0x7f0809fe`).
   - `largeIcon`: **`Bitmap` renderizado dinamicamente** por `Lbxdm;.a(Lycf;I)` a partir de `Lbjkd;.d(Resources, Lbmbl, color)` (`Icon` nunca é enviado como `TYPE_RESOURCE` no fluxo padrão!).
   - `subText`: formatado por `DA_EXPANDED_NOTIFICATION_SUBTEXT` (`0x7f140916`) = `"%1$s · %2$s · %3$s"` (duração restante · distância total · horário de chegada).
   - Ação de saída: `DA_EXIT_NAVIGATION` (`0x7f140914`) com ícone `quantum_ic_close_white_24` (`0x7f080d11`).
   - Suporte opcional a `CarExtender` (`Llqm;`) quando conectado ao Android Auto.

2. **Modo Live Updates / Android 16+ (`Lanwm;.b`, `classes5.dex`):**
   - Usa `Notification.ProgressStyle` (`Lfuw;`) para barra de progresso da rota.
   - `setShortCriticalText(v6)` (`android.shortCriticalText`): envia a **distância/texto curto** (ex.: `"500 m"`).
   - `contentText`: junta distância + rua com `" · "` (`Lajhd;.g(" · ", [v6, v7])`).
   - `subText`: usa `NOTIFICATION_ARRIVE_CONTENT` (`0x7f14150e`) = `"Chegada: %1$s"` (**não inclui a distância total restante nesse campo!**).
   - `smallIcon` e `largeIcon`: ambos recebem `Icon.createWithBitmap(bitmap)` com o ícone da manobra tintado.

```mermaid
flowchart TD
    A["Step / Rota no Maps (Lyho -> Lycf)"] --> B["NavigationManeuverIndicatorUtils.getStepManeuver"]
    B --> C["Lbjkd.d(): Switch de 67 casos (Lbmbl -> R.drawable.maneuver_*)"]
    C --> D["Lbxdm.a(): Renderiza VectorDrawable em Bitmap (com PorterDuffColorFilter)"]
    D --> E{"Modo de Notificação"}
    E -->|"Clássico (Lbmoy.d)"| F["smallIcon = nav_notification_icon<br/>largeIcon = Bitmap<br/>subText = '%1$s · %2$s · %3$s'"]
    E -->|"Live Updates Android 16+ (Lanwm.b)"| G["smallIcon & largeIcon = Icon.createWithBitmap<br/>shortCriticalText = distância<br/>contentText = 'dist · rua'<br/>subText = 'Chegada: %1$s'"]
    F --> H["RideNav Link (MapsNotificationListener)"]
    G --> H
    H --> I["GoogleMapsIconParser -> IconShapeClassifier (só Bitmap!)"]
    H --> J["GoogleMapsNotificationParser (Texto + Fallbacks)"]
    I --> K{"Classificou?"}
    J --> K
    K -->|"Não / Ambíguo / >45m no destino"| L["Fallback: ARROW_STRAIGHT_SOLID ('G' = linha reta)"]
```

---

## 2. Por Que Certas Rotas Bugam e Mostram Apenas uma "Linha" (`ARROW_STRAIGHT_SOLID` / `'G'`)

Cruzando o APK do Google Maps com [GoogleMapsIconParser.kt](file:///home/jonas/Documentos/Projetos/Apps/ride-nav-link/ride_nav_link/app/src/main/java/com/custom/ridenavlink/GoogleMapsIconParser.kt), [IconShapeClassifier.kt](file:///home/jonas/Documentos/Projetos/Apps/ride-nav-link/ride_nav_link/app/src/main/java/com/custom/ridenavlink/IconShapeClassifier.kt) e [GoogleMapsNotificationParser.kt](file:///home/jonas/Documentos/Projetos/Apps/ride-nav-link/ride_nav_link/app/src/main/java/com/custom/ridenavlink/GoogleMapsNotificationParser.kt), identificamos **5 causas reais** para o bug da linha reta:

1. **O Maps envia `Bitmap` (nunca `Resource ID`) na notificação:** Como `Lbxdm.a()` rasteriza o `VectorDrawable` em `Bitmap`, o `parseResourceName()` quase nunca é acionado. Tudo depende da visão computacional do `IconShapeClassifier` + regex textual.

2. **Rotas com saída/alça/bifurcação sem texto explícito de curva (`maneuver_off_ramp_*`, `maneuver_on_ramp_*`, `maneuver_merge_left/right`):** O switch `Lbjkd.d()` do Maps possui **20 variantes** de rampa (`off_ramp_*` e `on_ramp_*`) e **3 variantes** de `merge` (`merge`, `merge_left`, `merge_right`). Quando a notificação traz texto curto (ex.: *"Acesse a Rod. ..."*, *"Pegue a saída 12"*, *"Entre na alça"*) e o `IconShapeClassifier` retorna `null` (score `< 0.54`), o parser cai no `else` da linha 631 de `GoogleMapsNotificationParser.kt` -> **`ARROW_STRAIGHT_SOLID` (`'G'`)**.

3. **Regra explícita de `> 45 m` ao se aproximar do destino (`isApproachingDestination`):** Nas linhas 612-620 de `GoogleMapsNotificationParser.kt`, mesmo quando o Maps já está enviando `maneuver_destination_left` ou `maneuver_destination_right` (entre 50 m e 500 m), o app **substitui** o ícone por `ARROW_STRAIGHT_SOLID` (`'G'`) até faltar `<= 45 m`.

4. **Caso `ShapeDrawable()` vazio no switch `Lbjkd.d()` do Maps:** Um dos 67 casos do enum `Lbmbl` no Maps retorna um `ShapeDrawable()` vazio (sem path). Quando isso ocorre, o bitmap fica sem forma reconhecível e o app cai no fallback de linha reta ou mantém o estado anterior.

5. **Live Updates (`Lanwm.b` / `NOTIFICATION_ARRIVE_CONTENT`):** No formato novo do Android 16+, `subText` passa a ser `"Chegada: 18:45"` (sem a distância total `ETD` em km/m), o que pode afetar `subInfo.totalDistanceMeters` se o texto principal também vier resumido.

---

## 3. Catálogo Completo de Ícones de Manobra (`Lbjkd.d()` — 65 ícones)

Todos os ícones do switch principal de manobras do Google Maps (`0x7f0808fd`..`0x7f08093c` + `0x7f080b60`):

| Preview | Recurso no APK | ID Hex | Tom | Status no RideNav Link | Código Bajaj / Observação |
|---|---|---|---|---|---|
| ![maneuver_depart](maps_icons/maneuver_depart.svg) | `maneuver_depart` | `0x7f0808fd` | Single-Tone | **Mapeado** | `ARROW_STRAIGHT_SOLID` (`'G'`) — Texto/Bitmap OK |
| ![maneuver_destination](maps_icons/maneuver_destination.svg) | `maneuver_destination` | `0x7f0808fe` | Single-Tone | **Mapeado (com ressalva)** | `ARROW_DESTINATION_SOLID` (`'H'`) — Acima de 45 m o parser força `'G'` (`ARROW_STRAIGHT_SOLID`) |
| ![maneuver_destination_left](maps_icons/maneuver_destination_left.svg) | `maneuver_destination_left` | `0x7f0808ff` | Single-Tone | **Mapeado (com ressalva)** | `ARROW_DESTINATION_SOLID` (`'H'`) — Acima de 45 m o parser força `'G'` (`ARROW_STRAIGHT_SOLID`) |
| ![maneuver_destination_right](maps_icons/maneuver_destination_right.svg) | `maneuver_destination_right` | `0x7f080900` | Single-Tone | **Mapeado (com ressalva)** | `ARROW_DESTINATION_SOLID` (`'H'`) — Acima de 45 m o parser força `'G'` (`ARROW_STRAIGHT_SOLID`) |
| ![maneuver_destination_straight](maps_icons/maneuver_destination_straight.svg) | `maneuver_destination_straight` | `0x7f080901` | Single-Tone | **Mapeado (com ressalva)** | `ARROW_DESTINATION_SOLID` (`'H'`) — Acima de 45 m o parser força `'G'` (`ARROW_STRAIGHT_SOLID`) |
| ![maneuver_fork_left](maps_icons/maneuver_fork_left.svg) | `maneuver_fork_left` | `0x7f080902` | Dual-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_fork_right](maps_icons/maneuver_fork_right.svg) | `maneuver_fork_right` | `0x7f080903` | Dual-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_keep_left](maps_icons/maneuver_keep_left.svg) | `maneuver_keep_left` | `0x7f080904` | Dual-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_keep_right](maps_icons/maneuver_keep_right.svg) | `maneuver_keep_right` | `0x7f080905` | Dual-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_merge](maps_icons/maneuver_merge.svg) | `maneuver_merge` | `0x7f080906` | Single-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_merge_left](maps_icons/maneuver_merge_left.svg) | `maneuver_merge_left` | `0x7f080907` | Single-Tone | **Parcial / Bug** | `LEFT`/`RIGHT` no resName; Dual-Tone no bitmap — `parseResourceName` checa `left`/`right` antes de `merge` |
| ![maneuver_merge_right](maps_icons/maneuver_merge_right.svg) | `maneuver_merge_right` | `0x7f080908` | Single-Tone | **Parcial / Bug** | `LEFT`/`RIGHT` no resName; Dual-Tone no bitmap — `parseResourceName` checa `left`/`right` antes de `merge` |
| ![maneuver_name_change](maps_icons/maneuver_name_change.svg) | `maneuver_name_change` | `0x7f080909` | Single-Tone | **Mapeado** | `ARROW_STRAIGHT_SOLID` (`'G'`) — Texto/Bitmap OK |
| ![maneuver_off_ramp_keep_left](maps_icons/maneuver_off_ramp_keep_left.svg) | `maneuver_off_ramp_keep_left` | `0x7f08090a` | Dual-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_off_ramp_keep_right](maps_icons/maneuver_off_ramp_keep_right.svg) | `maneuver_off_ramp_keep_right` | `0x7f08090b` | Dual-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_off_ramp_normal_left](maps_icons/maneuver_off_ramp_normal_left.svg) | `maneuver_off_ramp_normal_left` | `0x7f08090c` | Dual-Tone | **Mapeado** | `ARROW_RAMP_LEFT`/`RIGHT` (`'K'`/`'L'`) — Via `ramp_left`/`ramp_right` ou Dual-Tone |
| ![maneuver_off_ramp_normal_right](maps_icons/maneuver_off_ramp_normal_right.svg) | `maneuver_off_ramp_normal_right` | `0x7f08090d` | Dual-Tone | **Mapeado** | `ARROW_RAMP_LEFT`/`RIGHT` (`'K'`/`'L'`) — Via `ramp_left`/`ramp_right` ou Dual-Tone |
| ![maneuver_off_ramp_sharp_left](maps_icons/maneuver_off_ramp_sharp_left.svg) | `maneuver_off_ramp_sharp_left` | `0x7f08090e` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_off_ramp_sharp_right](maps_icons/maneuver_off_ramp_sharp_right.svg) | `maneuver_off_ramp_sharp_right` | `0x7f08090f` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_off_ramp_slight_left](maps_icons/maneuver_off_ramp_slight_left.svg) | `maneuver_off_ramp_slight_left` | `0x7f080910` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_off_ramp_slight_right](maps_icons/maneuver_off_ramp_slight_right.svg) | `maneuver_off_ramp_slight_right` | `0x7f080911` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_off_ramp_u_turn_left](maps_icons/maneuver_off_ramp_u_turn_left.svg) | `maneuver_off_ramp_u_turn_left` | `0x7f080912` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_off_ramp_u_turn_right](maps_icons/maneuver_off_ramp_u_turn_right.svg) | `maneuver_off_ramp_u_turn_right` | `0x7f080913` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_on_ramp_keep_left](maps_icons/maneuver_on_ramp_keep_left.svg) | `maneuver_on_ramp_keep_left` | `0x7f080914` | Dual-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_on_ramp_keep_right](maps_icons/maneuver_on_ramp_keep_right.svg) | `maneuver_on_ramp_keep_right` | `0x7f080915` | Dual-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_on_ramp_normal_left](maps_icons/maneuver_on_ramp_normal_left.svg) | `maneuver_on_ramp_normal_left` | `0x7f080916` | Single-Tone | **Mapeado** | `ARROW_RAMP_LEFT`/`RIGHT` (`'K'`/`'L'`) — Via `ramp_left`/`ramp_right` ou Dual-Tone |
| ![maneuver_on_ramp_normal_right](maps_icons/maneuver_on_ramp_normal_right.svg) | `maneuver_on_ramp_normal_right` | `0x7f080917` | Single-Tone | **Mapeado** | `ARROW_RAMP_LEFT`/`RIGHT` (`'K'`/`'L'`) — Via `ramp_left`/`ramp_right` ou Dual-Tone |
| ![maneuver_on_ramp_sharp_left](maps_icons/maneuver_on_ramp_sharp_left.svg) | `maneuver_on_ramp_sharp_left` | `0x7f080918` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_on_ramp_sharp_right](maps_icons/maneuver_on_ramp_sharp_right.svg) | `maneuver_on_ramp_sharp_right` | `0x7f080919` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_on_ramp_slight_left](maps_icons/maneuver_on_ramp_slight_left.svg) | `maneuver_on_ramp_slight_left` | `0x7f08091a` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_on_ramp_slight_right](maps_icons/maneuver_on_ramp_slight_right.svg) | `maneuver_on_ramp_slight_right` | `0x7f08091b` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_on_ramp_u_turn_left](maps_icons/maneuver_on_ramp_u_turn_left.svg) | `maneuver_on_ramp_u_turn_left` | `0x7f08091c` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_on_ramp_u_turn_right](maps_icons/maneuver_on_ramp_u_turn_right.svg) | `maneuver_on_ramp_u_turn_right` | `0x7f08091d` | Single-Tone | **Parcial / Sem variante dedicada** | Cai para `KEEP`/`SHARP`/`SLIGHT`/`UTURN` — No bitmap, formas de alça sem texto claro podem cair em `'G'` |
| ![maneuver_roundabout_enter_and_exit_ccw](maps_icons/maneuver_roundabout_enter_and_exit_ccw.svg) | `maneuver_roundabout_enter_and_exit_ccw` | `0x7f08091e` | Dual-Tone | **Parcial / Sem saída** | `roundaboutExit = 0` — Rotatória genérica (`enter`/`exit`/`enter_and_exit` sem direção) depende 100% do texto |
| ![maneuver_roundabout_enter_and_exit_ccw_normal_left](maps_icons/maneuver_roundabout_enter_and_exit_ccw_normal_left.svg) | `maneuver_roundabout_enter_and_exit_ccw_normal_left` | `0x7f08091f` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_ccw_normal_right](maps_icons/maneuver_roundabout_enter_and_exit_ccw_normal_right.svg) | `maneuver_roundabout_enter_and_exit_ccw_normal_right` | `0x7f080920` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_ccw_sharp_left](maps_icons/maneuver_roundabout_enter_and_exit_ccw_sharp_left.svg) | `maneuver_roundabout_enter_and_exit_ccw_sharp_left` | `0x7f080921` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_ccw_sharp_right](maps_icons/maneuver_roundabout_enter_and_exit_ccw_sharp_right.svg) | `maneuver_roundabout_enter_and_exit_ccw_sharp_right` | `0x7f080922` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_ccw_slight_left](maps_icons/maneuver_roundabout_enter_and_exit_ccw_slight_left.svg) | `maneuver_roundabout_enter_and_exit_ccw_slight_left` | `0x7f080923` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_ccw_slight_right](maps_icons/maneuver_roundabout_enter_and_exit_ccw_slight_right.svg) | `maneuver_roundabout_enter_and_exit_ccw_slight_right` | `0x7f080924` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_ccw_straight](maps_icons/maneuver_roundabout_enter_and_exit_ccw_straight.svg) | `maneuver_roundabout_enter_and_exit_ccw_straight` | `0x7f080925` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_ccw_u_turn](maps_icons/maneuver_roundabout_enter_and_exit_ccw_u_turn.svg) | `maneuver_roundabout_enter_and_exit_ccw_u_turn` | `0x7f080926` | Single-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_cw](maps_icons/maneuver_roundabout_enter_and_exit_cw.svg) | `maneuver_roundabout_enter_and_exit_cw` | `0x7f080927` | Dual-Tone | **Parcial / Sem saída** | `roundaboutExit = 0` — Rotatória genérica (`enter`/`exit`/`enter_and_exit` sem direção) depende 100% do texto |
| ![maneuver_roundabout_enter_and_exit_cw_normal_left](maps_icons/maneuver_roundabout_enter_and_exit_cw_normal_left.svg) | `maneuver_roundabout_enter_and_exit_cw_normal_left` | `0x7f080928` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_cw_normal_right](maps_icons/maneuver_roundabout_enter_and_exit_cw_normal_right.svg) | `maneuver_roundabout_enter_and_exit_cw_normal_right` | `0x7f080929` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_cw_sharp_left](maps_icons/maneuver_roundabout_enter_and_exit_cw_sharp_left.svg) | `maneuver_roundabout_enter_and_exit_cw_sharp_left` | `0x7f08092a` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_cw_sharp_right](maps_icons/maneuver_roundabout_enter_and_exit_cw_sharp_right.svg) | `maneuver_roundabout_enter_and_exit_cw_sharp_right` | `0x7f08092b` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_cw_slight_left](maps_icons/maneuver_roundabout_enter_and_exit_cw_slight_left.svg) | `maneuver_roundabout_enter_and_exit_cw_slight_left` | `0x7f08092c` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_cw_slight_right](maps_icons/maneuver_roundabout_enter_and_exit_cw_slight_right.svg) | `maneuver_roundabout_enter_and_exit_cw_slight_right` | `0x7f08092d` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_cw_straight](maps_icons/maneuver_roundabout_enter_and_exit_cw_straight.svg) | `maneuver_roundabout_enter_and_exit_cw_straight` | `0x7f08092e` | Dual-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_and_exit_cw_u_turn](maps_icons/maneuver_roundabout_enter_and_exit_cw_u_turn.svg) | `maneuver_roundabout_enter_and_exit_cw_u_turn` | `0x7f08092f` | Single-Tone | **Mapeado** | `ARROW_ROUNDABOUT_LEFT`/`RIGHT` + saída `1..7` — Via anel 7 pontas no bitmap |
| ![maneuver_roundabout_enter_ccw](maps_icons/maneuver_roundabout_enter_ccw.svg) | `maneuver_roundabout_enter_ccw` | `0x7f080930` | Dual-Tone | **Parcial / Sem saída** | `roundaboutExit = 0` — Rotatória genérica (`enter`/`exit`/`enter_and_exit` sem direção) depende 100% do texto |
| ![maneuver_roundabout_enter_cw](maps_icons/maneuver_roundabout_enter_cw.svg) | `maneuver_roundabout_enter_cw` | `0x7f080931` | Dual-Tone | **Parcial / Sem saída** | `roundaboutExit = 0` — Rotatória genérica (`enter`/`exit`/`enter_and_exit` sem direção) depende 100% do texto |
| ![maneuver_roundabout_exit_ccw](maps_icons/maneuver_roundabout_exit_ccw.svg) | `maneuver_roundabout_exit_ccw` | `0x7f080932` | Dual-Tone | **Parcial / Sem saída** | `roundaboutExit = 0` — Rotatória genérica (`enter`/`exit`/`enter_and_exit` sem direção) depende 100% do texto |
| ![maneuver_roundabout_exit_cw](maps_icons/maneuver_roundabout_exit_cw.svg) | `maneuver_roundabout_exit_cw` | `0x7f080933` | Dual-Tone | **Parcial / Sem saída** | `roundaboutExit = 0` — Rotatória genérica (`enter`/`exit`/`enter_and_exit` sem direção) depende 100% do texto |
| ![maneuver_straight](maps_icons/maneuver_straight.svg) | `maneuver_straight` | `0x7f080934` | Single-Tone | **Mapeado** | `ARROW_STRAIGHT_SOLID` (`'G'`) — Texto/Bitmap OK |
| ![maneuver_turn_normal_left](maps_icons/maneuver_turn_normal_left.svg) | `maneuver_turn_normal_left` | `0x7f080935` | Single-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_turn_normal_right](maps_icons/maneuver_turn_normal_right.svg) | `maneuver_turn_normal_right` | `0x7f080936` | Single-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_turn_sharp_left](maps_icons/maneuver_turn_sharp_left.svg) | `maneuver_turn_sharp_left` | `0x7f080937` | Single-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_turn_sharp_right](maps_icons/maneuver_turn_sharp_right.svg) | `maneuver_turn_sharp_right` | `0x7f080938` | Single-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_turn_slight_left](maps_icons/maneuver_turn_slight_left.svg) | `maneuver_turn_slight_left` | `0x7f080939` | Single-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_turn_slight_right](maps_icons/maneuver_turn_slight_right.svg) | `maneuver_turn_slight_right` | `0x7f08093a` | Single-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_u_turn_left](maps_icons/maneuver_u_turn_left.svg) | `maneuver_u_turn_left` | `0x7f08093b` | Single-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![maneuver_u_turn_right](maps_icons/maneuver_u_turn_right.svg) | `maneuver_u_turn_right` | `0x7f08093c` | Single-Tone | **Mapeado** | Seta correspondente — Bitmap + Texto mapeados |
| ![quantum_gm_ic_directions_boat_vd_theme_24](maps_icons/quantum_gm_ic_directions_boat_vd_theme_24.svg) | `quantum_gm_ic_directions_boat_vd_theme_24` | `0x7f080b60` | Single-Tone | **Não Mapeado no Bitmap** | `ARROW_FERRY_SOLID` (`'Y'`) só por texto — `IconShapeClassifier` não tem detector/template de balsa/barco |

---

## 4. Ícones Auxiliares de Navegação, Saída e Transporte (19 ícones)

| Preview | Recurso no APK | ID Hex | Tipo | Status no RideNav Link | Observação |
|---|---|---|---|---|---|
| ![arrive_left](maps_icons/arrive_left.svg) | `arrive_left` | `0x7f080293` | XML | **Mapeado (com ressalva)** | Acima de 45 m o parser força `'G'` (`ARROW_STRAIGHT_SOLID`) |
| ![da_generic_exit_left](maps_icons/da_generic_exit_left.png) | `da_generic_exit_left` | `0x7f080396` | PNG | **Não Mapeado** | Ícone de saída genérica não possui regra no `GoogleMapsIconParser`/`IconShapeClassifier` |
| ![da_generic_exit_right](maps_icons/da_generic_exit_right.png) | `da_generic_exit_right` | `0x7f080397` | PNG | **Não Mapeado** | Ícone de saída genérica não possui regra no `GoogleMapsIconParser`/`IconShapeClassifier` |
| ![da_generic_exit_unknown](maps_icons/da_generic_exit_unknown.png) | `da_generic_exit_unknown` | `0x7f080398` | PNG | **Não Mapeado** | Ícone de saída genérica não possui regra no `GoogleMapsIconParser`/`IconShapeClassifier` |
| ![destination_pin](maps_icons/destination_pin.png) | `destination_pin` | `0x7f0803a4` | PNG | **Mapeado (com ressalva)** | Acima de 45 m o parser força `'G'` (`ARROW_STRAIGHT_SOLID`) |
| ![generic_exit_left](maps_icons/generic_exit_left.png) | `generic_exit_left` | `0x7f080451` | PNG | **Não Mapeado** | Ícone de saída genérica não possui regra no `GoogleMapsIconParser`/`IconShapeClassifier` |
| ![generic_exit_right](maps_icons/generic_exit_right.png) | `generic_exit_right` | `0x7f080452` | PNG | **Não Mapeado** | Ícone de saída genérica não possui regra no `GoogleMapsIconParser`/`IconShapeClassifier` |
| ![generic_exit_unknown](maps_icons/generic_exit_unknown.png) | `generic_exit_unknown` | `0x7f080453` | PNG | **Não Mapeado** | Ícone de saída genérica não possui regra no `GoogleMapsIconParser`/`IconShapeClassifier` |
| ![gs_directions_boat_vd_theme_24](maps_icons/gs_directions_boat_vd_theme_24.svg) | `gs_directions_boat_vd_theme_24` | `0x7f08050d` | XML | **Não Mapeado no Bitmap** | `IconShapeClassifier` não tem detector/template de balsa/barco |
| ![gs_train_vd_theme_24](maps_icons/gs_train_vd_theme_24.svg) | `gs_train_vd_theme_24` | `0x7f0805f0` | XML | **Não Mapeado no Bitmap** | `IconShapeClassifier` não tem detector/template de trem |
| ![ic_arrive_left](maps_icons/ic_arrive_left.svg) | `ic_arrive_left` | `0x7f080642` | XML | **Mapeado (com ressalva)** | Acima de 45 m o parser força `'G'` (`ARROW_STRAIGHT_SOLID`) |
| ![ic_arrive_pin](maps_icons/ic_arrive_pin.png) | `ic_arrive_pin` | `0x7f080643` | PNG | **Mapeado (com ressalva)** | Acima de 45 m o parser força `'G'` (`ARROW_STRAIGHT_SOLID`) |
| ![ic_arrive_right](maps_icons/ic_arrive_right.svg) | `ic_arrive_right` | `0x7f080644` | XML | **Mapeado (com ressalva)** | Acima de 45 m o parser força `'G'` (`ARROW_STRAIGHT_SOLID`) |
| ![ic_qu_ferry](maps_icons/ic_qu_ferry.png) | `ic_qu_ferry` | `0x7f08078d` | PNG | **Não Mapeado no Bitmap** | `IconShapeClassifier` não tem detector/template de balsa/barco |
| ![nav_notification_icon](maps_icons/nav_notification_icon.png) | `nav_notification_icon` | `0x7f0809fe` | PNG | **Ignorado propositalmente** | Small icon fixo do Maps; não representa manobra |
| ![quantum_gm_ic_train_black_24](maps_icons/quantum_gm_ic_train_black_24.png) | `quantum_gm_ic_train_black_24` | `0x7f080c8c` | PNG | **Não Mapeado no Bitmap** | `IconShapeClassifier` não tem detector/template de trem |
| ![quantum_gm_ic_turn_left_white_48](maps_icons/quantum_gm_ic_turn_left_white_48.png) | `quantum_gm_ic_turn_left_white_48` | `0x7f080c92` | PNG | **Não Mapeado** | Sem regra correspondente |
| ![quantum_gm_ic_turn_right_white_48](maps_icons/quantum_gm_ic_turn_right_white_48.png) | `quantum_gm_ic_turn_right_white_48` | `0x7f080c93` | PNG | **Não Mapeado** | Sem regra correspondente |
| ![streetview_destination_pin](maps_icons/streetview_destination_pin.svg) | `streetview_destination_pin` | `0x7f080f47` | XML | **Não Mapeado** | Sem regra correspondente |

---

## 5. Ícones de Alertas Viários e Trânsito (11 ícones)

| Preview | Recurso no APK | ID Hex | Tipo | Status no RideNav Link | Observação |
|---|---|---|---|---|---|
| ![car_only_callout_ic_speed_camera_blue_28dp](maps_icons/car_only_callout_ic_speed_camera_blue_28dp.svg) | `car_only_callout_ic_speed_camera_blue_28dp` | `0x7f0802fc` | XML | **Alerta Viário (só texto)** | Detectado apenas por texto em `detectRoadAlert`, não por ícone |
| ![car_only_callout_ic_speed_camera_blue_night_28dp](maps_icons/car_only_callout_ic_speed_camera_blue_night_28dp.svg) | `car_only_callout_ic_speed_camera_blue_night_28dp` | `0x7f0802fd` | XML | **Alerta Viário (só texto)** | Detectado apenas por texto em `detectRoadAlert`, não por ícone |
| ![car_only_callout_ic_speed_camera_default_28dp](maps_icons/car_only_callout_ic_speed_camera_default_28dp.svg) | `car_only_callout_ic_speed_camera_default_28dp` | `0x7f0802fe` | XML | **Alerta Viário (só texto)** | Detectado apenas por texto em `detectRoadAlert`, não por ícone |
| ![car_only_ic_speed_camera_france](maps_icons/car_only_ic_speed_camera_france.svg) | `car_only_ic_speed_camera_france` | `0x7f080326` | XML | **Alerta Viário (só texto)** | Detectado apenas por texto em `detectRoadAlert`, não por ícone |
| ![gs_car_crash_vd_theme_24](maps_icons/gs_car_crash_vd_theme_24.svg) | `gs_car_crash_vd_theme_24` | `0x7f0804ea` | XML | **Alerta Viário (só texto)** | Detectado apenas por texto em `detectRoadAlert`, não por ícone |
| ![gs_traffic_jam_vd_theme_24](maps_icons/gs_traffic_jam_vd_theme_24.svg) | `gs_traffic_jam_vd_theme_24` | `0x7f0805ef` | XML | **Alerta Viário (só texto)** | Detectado apenas por texto em `detectRoadAlert`, não por ícone |
| ![ic_qu_sb_construction](maps_icons/ic_qu_sb_construction.png) | `ic_qu_sb_construction` | `0x7f0807f8` | PNG | **Alerta Viário (só texto)** | Detectado apenas por texto em `detectRoadAlert`, não por ícone |
| ![ic_qu_sb_traffic](maps_icons/ic_qu_sb_traffic.png) | `ic_qu_sb_traffic` | `0x7f0807f9` | PNG | **Alerta Viário (só texto)** | Detectado apenas por texto em `detectRoadAlert`, não por ícone |
| ![ic_triangle_report_incident_32](maps_icons/ic_triangle_report_incident_32.svg) | `ic_triangle_report_incident_32` | `0x7f08084e` | XML | **Alerta Viário (só texto)** | Detectado apenas por texto em `detectRoadAlert`, não por ícone |
| ![ic_triangle_report_incident_day_32](maps_icons/ic_triangle_report_incident_day_32.svg) | `ic_triangle_report_incident_day_32` | `0x7f08084f` | XML | **Alerta Viário (só texto)** | Detectado apenas por texto em `detectRoadAlert`, não por ícone |
| ![ic_triangle_report_incident_night_32](maps_icons/ic_triangle_report_incident_night_32.svg) | `ic_triangle_report_incident_night_32` | `0x7f080850` | XML | **Alerta Viário (só texto)** | Detectado apenas por texto em `detectRoadAlert`, não por ícone |

---

## 6. Ícones de Orientação de Faixa / Lane Guidance (12 ícones)

| Preview | Recurso no APK | ID Hex | Tipo | Observação |
|---|---|---|---|---|
| ![lane_normal](maps_icons/lane_normal.svg) | `lane_normal` | `0x7f080899` | XML | Usado na barra de faixas interna do Maps |
| ![lane_normal_short](maps_icons/lane_normal_short.svg) | `lane_normal_short` | `0x7f08089b` | XML | Usado na barra de faixas interna do Maps |
| ![lane_sharp](maps_icons/lane_sharp.svg) | `lane_sharp` | `0x7f08089e` | XML | Usado na barra de faixas interna do Maps |
| ![lane_sharp_short](maps_icons/lane_sharp_short.svg) | `lane_sharp_short` | `0x7f0808a0` | XML | Usado na barra de faixas interna do Maps |
| ![lane_slight](maps_icons/lane_slight.svg) | `lane_slight` | `0x7f0808a2` | XML | Usado na barra de faixas interna do Maps |
| ![lane_slight_tall](maps_icons/lane_slight_tall.svg) | `lane_slight_tall` | `0x7f0808a4` | XML | Usado na barra de faixas interna do Maps |
| ![lane_straight](maps_icons/lane_straight.svg) | `lane_straight` | `0x7f0808a6` | XML | Usado na barra de faixas interna do Maps |
| ![lane_straight_tall](maps_icons/lane_straight_tall.svg) | `lane_straight_tall` | `0x7f0808a8` | XML | Usado na barra de faixas interna do Maps |
| ![lane_stub](maps_icons/lane_stub.svg) | `lane_stub` | `0x7f0808aa` | XML | Usado na barra de faixas interna do Maps |
| ![lane_tick](maps_icons/lane_tick.svg) | `lane_tick` | `0x7f0808ab` | XML | Usado na barra de faixas interna do Maps |
| ![lane_uturn](maps_icons/lane_uturn.svg) | `lane_uturn` | `0x7f0808ac` | XML | Usado na barra de faixas interna do Maps |
| ![lane_uturn_short](maps_icons/lane_uturn_short.svg) | `lane_uturn_short` | `0x7f0808ae` | XML | Usado na barra de faixas interna do Maps |

---

## 7. Strings e Templates Oficiais de Notificação no APK (PT-BR / EN)

| Recurso (`string/`) | ID Hex | Padrão (EN) | Português (PT-BR) |
|---|---|---|---|
| `DA_NOTIFICATION_STEP_FORMAT` | `0x7f14091b` | `{0} - {1}` | `{0} - {1}` |
| `DA_EXPANDED_NOTIFICATION_SUBTEXT` | `0x7f140916` | `%1$s · %2$s · %3$s` | `%1$s · %2$s · %3$s` |
| `NOTIFICATION_ARRIVE_CONTENT` | `0x7f14150e` | `Arrive %1$s` | `Chegada: %1$s` |
| `DA_DESTINATION_REACHED` | `0x7f140903` | `You have arrived` | `Você chegou` |
| `DA_REROUTING` | `0x7f140921` | `Rerouting...` | `Traçando novo trajeto...` |
| `DA_EXIT_NAVIGATION` | `0x7f140914` | `Exit navigation` | `Sair da navegação` |
| `POLICE_LABEL` | `0x7f1418ae` | `Police` | `Polícia` |
| `MOBILE_SPEED_CAMERA_LABEL` | `0x7f141331` | `Mobile speed camera` | `Radar de velocidade móvel` |
| `CRASH_LABEL` | `0x7f140863` | `Crash` | `Acidente` |
| `CONSTRUCTION_LABEL` | `0x7f140811` | `Construction` | `Obra` |
| `REPORTED_ROAD_CLOSURE` | `0x7f141a03` | `Road closure reported` | `Via interditada reportada` |
| `NAVIGATION_FLOOD_WARNING_MID_TRIP_PROMPT_SUBTITLE` | `0x7f14145a` | `The road ahead may be waterlogged` | `A via à frente pode estar alagada` |

---

## 8. Resumo Acionável para Correção Futura

1. **Corrigir `parseResourceName()`:** checar `merge` antes de `left`/`right` para que `maneuver_merge_left` e `maneuver_merge_right` não virem curva comum (`I`/`J`).

2. **Expandir `IconShapeClassifier` com templates reais do APK:** gerar/validar templates diretamente a partir dos `maneuver_off_ramp_*`, `maneuver_on_ramp_*`, `maneuver_merge_left/right` e `quantum_gm_ic_directions_boat_vd_theme_24` extraídos em `docs/maps_icons/`.

3. **Revisar fallback de `ARROW_STRAIGHT_SOLID` (`'G'`):** evitar sobrescrever `maneuver_destination_left/right` por linha reta quando `> 45 m` se o ícone for claramente de destino lateral, e melhorar regex PT-BR para saídas/alças (*"pegue a saída"*, *"acesse"*, *"entre na alça"*).

