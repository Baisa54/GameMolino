# El Molino (`GameMolino`)

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Arquitectura](https://img.shields.io/badge/Arquitectura-MVC%20%2B%20RMI-2563EB)](docs/arquitectura.md)
[![Patrones](https://img.shields.io/badge/Patrones%20de%20Diseño-9%20aplicados-7C3AED)](docs/arquitectura.md)
[![Release TP_UNLu](https://img.shields.io/badge/Release-TP__UNLu-4F46E5)](https://github.com/Baisa54/GameMolino/releases/tag/TP_UNLu)

Implementación multijugador en red del clásico juego de estrategia **El Molino (*Nine Men's Morris*)**, desarrollada en **Java** con arquitectura **MVC distribuida mediante Java RMI**, doble interfaz de usuario (**Swing gráfica** y **consola visual**) y persistencia de partidas.

> [!NOTE]
> **Historial de versiones:** el estado original de la primera entrega quedó congelado en el tag y release [**`TP_UNLu`**](https://github.com/Baisa54/GameMolino/releases/tag/TP_UNLu). La rama `master` continúa su evolución aplicando patrones de diseño orientados a objetos para mejorar modularidad, mantenibilidad y encapsulamiento.

---

## Características principales

- **Multijugador distribuido (Java RMI):** servidor central (`AppServidor`) que sincroniza eventos en tiempo real entre clientes.
- **Vistas intercambiables (`IVista`):** soporte simultáneo para interfaz gráfica interactiva (`VistaGrafica`) o consola visual (`VistaConsola`).
- **Cuentas y ranking:** registro e inicio de sesión de jugadores y tabla **Top 5** de victorias.
- **Persistencia:** guardado y reanudación de partidas mediante instantáneas (*Memento*) y persistencia automática en `juego.dat`.

---

## Documentación

| Sección | Contenido | Enlace |
| :--- | :--- | :--- |
| **Reglas del juego** | Tablero de 24 casillas, fases de colocación/movimiento, molinos y victoria | [Ver `docs/reglas.md`](docs/reglas.md) |
| **Arquitectura y patrones** | MVC + RMI, los 9 patrones aplicados, diagrama UML y estructura de paquetes | [Ver `docs/arquitectura.md`](docs/arquitectura.md) |
| **Compilación y ejecución** | Requisitos, comandos de arranque en PowerShell/Bash y comandos de consola | [Ver `docs/ejecucion.md`](docs/ejecucion.md) |

---

## Vista general de la arquitectura

![Diagrama de Clases UML - GameMolino](docs/diagrama_clases_uml.png)

---

## Autor

**Salvador Baez** — [@Baisa54](https://github.com/Baisa54)
