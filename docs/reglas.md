# Reglas del Juego — El Molino

[← Volver al README](../README.md)

**El Molino (*Nine Men's Morris*)** es un juego de estrategia abstracta para dos jugadores (**Blancas** y **Negras**). Cada jugador comienza con **9 fichas** sobre un tablero compuesto por **tres cuadrados concéntricos interconectados**, con un total de **24 casillas** (`A1` a `G7`).

---

## Fases de la partida

1. **Primera fase — Colocación de fichas**
   - Los jugadores alternan turnos colocando una ficha por vez en cualquier casilla vacía del tablero.
   - Una vez que ambos jugadores colocaron sus 9 fichas, la partida pasa automáticamente a la segunda fase.

2. **Formación de molinos y captura**
   - Cada vez que un jugador alinea **3 fichas propias consecutivas** (horizontal, vertical o diagonalmente en las combinaciones válidas del tablero), forma un **molino**.
   - Al formar un molino, el jugador queda habilitado (y obligado) a **eliminar una ficha del rival** antes de ceder el turno.

3. **Segunda fase — Movimiento**
   - Los jugadores alternan turnos desplazando una de sus fichas hacia una **casilla adyacente libre**.
   - El objetivo sigue siendo formar nuevos molinos para seguir capturando piezas rivales y bloquear los movimientos del oponente.

---

## Condición de victoria

- **Eliminación:** gana el jugador que logre eliminar **7 fichas del rival** (dejándolo con 2 piezas en juego, insuficientes para formar un molino).
- **Rendición:** cualquiera de los dos jugadores puede rendirse en cualquier momento de la partida activa, otorgando la victoria inmediata al oponente.
