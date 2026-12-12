# sf_backpacks_portable_pc — "Sophisticated Backpacks: Portable PC"

Idea nº 6 de RECOMENDACIONES.md, pedida por el usuario el 2026-11-12.

## Qué hace
- Mejora "PC portátil" para Sophisticated Backpacks (una por mochila, no entra en cofres de Storage).
- **Pestaña "PC"** en la mochila con un botón "Abrir PC" → abre el PC de Cobblemon (cierra antes la pantalla de la mochila).
- **Tecla "Abrir PC portátil"** (Opciones → Controles → Sophisticated Backpacks). **Sin asignar por defecto** (en los
  modpacks de Cobblemon casi todas las letras ya están cogidas). Funciona si llevas encima una mochila con la mejora:
  inventario, mano, armadura o huecos de Curios/Trinkets/Accessories (lo que recorre `PlayerInventoryProvider.runOnBackpacks`).
- Si la mejora está desactivada con el interruptor de Sophisticated, no cuenta.
- Receta: ` P ` / `RUR` / ` E ` (P = PC de Cobblemon, R = redstone, U = base de mejora, E = perla de ender).

## Cómo abre el PC (leído del /pc de Cobblemon 1.7.3, `PcCommand`)
Igual que el comando: `PCLinkManager.addLink(link)` + `OpenPCPacket(pc).sendToPlayer` + sonido `PC_ON`. La diferencia es el
enlace: `PortablePcLink` (subclase de `PCLink`) cuyo `isPermitted` Cobblemon vuelve a consultar en **cada acción** del PC
(`PCLinkManager.getPC`). Con la tecla = "sigues llevando la mochila con la mejora"; si la sueltas con el PC abierto, el
servidor deniega los movimientos. Desde una mochila colocada en el suelo = "sigues a ≤ 8 bloques de donde la abriste".
No usa el permiso `cobblemon.command.pc` (la mejora es el permiso). Durante un combate no abre (como /pc).

## Config `config/sf_backpacks_portable_pc.json`
`allowInBattle` (false), `allowFromPlacedBackpack` (true), `placedBackpackRange` (8.0).

## Red
Paquete C2S `sf_backpacks_portable_pc:open_pc` sin datos (el servidor comprueba todo). El cliente solo lo envía si el
servidor tiene el canal (Fabric `canSend`, NeoForge `hasChannel`; registro NF `optional()`), así que no te echa de un
servidor sin el mod. El botón de la pestaña usa el canal de Sophisticated (`sendBooleanToServer` → `handlePacket`).

## Pruebas (2026-11-12)
- **Fabric de producción** (`_fabric_test_server`, versiones de CobbleTaka, sección "Portable PC" de `_fabric_selftest`):
  sin mochila no hay enlace; receta registrada; la mejora entra; con mochila → `PortablePcLink` y Cobblemon permite el PC;
  quitando la mochila → Cobblemon lo deniega. Batería completa 58/58 OK.
- **Cliente NeoForge real** (`_neoforge_clienttest`, `SFTEST_MODE=pc ./gradlew runClient`, guion `PcTest.java`): tecla P
  asignada; sin mochila no abre nada; con mochila la tecla abre `PCGUI`; quitar la mochila → `getPC` DENEGADO; abrir la
  mochila → 1 pestaña `PortablePcUpgradeTab`, clic en "Abrir PC" → `PCGUI` con el equipo. Capturas revisadas a ojo.
- No comprobado a ojo: el mensaje de la barra de acción "Necesitas llevar una mochila..." (en la captura lo tapa el
  aviso de vanilla "Social Interactions..." del mundo de un jugador).
- Fabric no probado con cliente (la parte de cliente es casi igual: KeyBindingHelper + ClientTickEvents).
