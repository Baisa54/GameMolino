# El Molino (`GameMolino`)

[![CI](https://github.com/Baisa54/GameMolino/actions/workflows/ci.yml/badge.svg)](https://github.com/Baisa54/GameMolino/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Maven](https://img.shields.io/badge/Build-Maven%20%2B%20JUnit%205-C71A36?logo=apachemaven&logoColor=white)](pom.xml)
[![Arquitectura](https://img.shields.io/badge/Arquitectura-MVC%20%2B%20RMI-2563EB)](docs/arquitectura.md)
[![Patrones](https://img.shields.io/badge/Patrones%20de%20Diseño-10%20aplicados-7C3AED)](docs/arquitectura.md)
[![Release TP_UNLu](https://img.shields.io/badge/Release-TP__UNLu-4F46E5)](https://github.com/Baisa54/GameMolino/releases/tag/TP_UNLu)

Implementación completa del clásico juego de estrategia **El Molino (*Nine Men's Morris*)**, desarrollada en **Java 21** con arquitectura **MVC distribuida mediante Java RMI**, tablero interactivo `Graphics2D`, modo solitario contra **IA (`Strategy`)**, persistencia de partidas y suite de pruebas automatizadas con **JUnit 5** y **GitHub Actions**.

> [!NOTE]
> **Historial de versiones:** el estado original de la primera entrega quedó congelado en el tag y release [**`TP_UNLu`**](https://github.com/Baisa54/GameMolino/releases/tag/TP_UNLu). La rama `master` continúa su evolución incorporando reglas completas, oponente Bot, interfaz gráfica renovada, tests unitarios y CI.

---

## Vista previa de la interfaz

![Vista Gráfica de GameMolino](docs/preview_ui.png)

---

## Características principales

- **Reglas clásicas completas:** colocación, movimiento adyacente, **protección de molinos** y **victoria por bloqueo** además de captura y rendición.
- **Modo Solitario vs IA (`Strategy`):** oponente automático con niveles **Fácil** y **Intermedio** que completa molinos, bloquea amenazas e intercepta fichas clave.
- **Multijugador distribuido (Java RMI):** servidor autoritativo (`AppServidor`) que sincroniza eventos en tiempo real entre clientes (`VistaGrafica` y `VistaConsola`).
- **UX moderna en Swing (`Graphics2D`):** tema oscuro, líneas diagonales visibles, resaltado de molinos activos, ficha seleccionada y destinos válidos adyacentes sin conmutar botones manuales.
- **Calidad y CI:** construcción con **Maven**, persistencia mediante **Memento** + **Repository** y verificación continua en **GitHub Actions** con **JUnit 5**.

---

## Documentación

| Sección | Contenido | Enlace |
| :--- | :--- | :--- |
| **Reglas del juego** | Tablero de 24 casillas, fases, protección de molinos y condiciones de victoria | [Ver `docs/reglas.md`](docs/reglas.md) |
| **Arquitectura y patrones** | MVC + RMI, los 10 patrones aplicados, diagrama UML y estructura de paquetes | [Ver `docs/arquitectura.md`](docs/arquitectura.md) |
| **Compilación, tests y ejecución** | Comandos Maven (`mvn test`), arranque RMI, juego vs Bot y consola | [Ver `docs/ejecucion.md`](docs/ejecucion.md) |

---

## Vista general de la arquitectura

![Diagrama de Clases UML - GameMolino](docs/diagrama_clases_uml.png)

---

## Autor

**Salvador Baez** — [@Baisa54](https://github.com/Baisa54)
