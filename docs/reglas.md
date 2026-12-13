# Reglas del Juego — El Molino

[← Volver al README](../README.md)

**El Molino (*Nine Men's Morris*)** es un juego de estrategia abstracta para dos jugadores (**Blancas** y **Negras**), disponible tanto en modo **multijugador en red** como **en solitario contra Bot**. Cada jugador comienza con **9 fichas** sobre un tablero de **tres cuadrados concéntricos interconectados** con **24 casillas** (`A1` a `G7`).

---

## Fases de la partida

1. **Primera fase — Colocación de fichas**
   - Los jugadores alternan turnos colocando una ficha por vez en cualquier casilla vacía del tablero.
   - Una vez que ambos jugadores colocaron sus 9 fichas, la partida pasa automáticamente a la segunda fase.

2. **Formación de molinos, captura y protección**
   - Cada vez que un jugador alinea **3 fichas propias consecutivas** en una de las 20 líneas válidas (horizontales, verticales o diagonales del tablero), forma un **molino**.
   - Al formar un molino, el jugador debe **eliminar una ficha del rival** antes de ceder el turno.
   - **Protección de molinos:** no se puede eliminar una ficha rival que forme parte de un molino activo, **salvo** que todas las fichas restantes del oponente pertenezcan a un molino.

3. **Segunda fase — Movimiento**
   - Los jugadores alternan turnos desplazando una de sus fichas hacia una **casilla adyacente libre**.
   - El objetivo sigue siendo formar nuevos molinos para capturar piezas rivales y restringir la movilidad del oponente.

---

## Condiciones de victoria

- **Eliminación:** gana el jugador que logre eliminar **7 fichas del rival** (dejándolo con 2 piezas, insuficientes para formar un molino).
- **Bloqueo total:** en segunda fase, si un jugador al iniciar su turno **no posee ningún movimiento adyacente válido**, pierde automáticamente la partida por bloqueo.
- **Rendición:** cualquiera de los jugadores humanos puede rendirse en cualquier momento de la partida activa, otorgando la victoria inmediata al oponente.
