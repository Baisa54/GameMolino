# El Molino (`GameMolino`)

[![Jugar Online](https://img.shields.io/badge/Jugar%20Online-GitHub%20Pages-059669?logo=githubpages&logoColor=white)](https://baisa54.github.io/GameMolino-Web/)
[![CI](https://github.com/Baisa54/GameMolino/actions/workflows/ci.yml/badge.svg)](https://github.com/Baisa54/GameMolino/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F?logo=springboot&logoColor=white)](docs/arquitectura.md)
[![Patrones](https://img.shields.io/badge/Patrones%20de%20Diseño-10%20aplicados-7C3AED)](docs/arquitectura.md)
[![Release TP_UNLu](https://img.shields.io/badge/Release-TP__UNLu-4F46E5)](https://github.com/Baisa54/GameMolino/releases/tag/TP_UNLu)

Implementación completa del clásico juego de estrategia **El Molino (*Nine Men's Morris*)**, desarrollada en **Java 21** con arquitectura **MVC + API REST/SSE (Spring Boot)** y soporte clásico en **Java RMI + Swing**, modo solitario contra **IA (`Strategy`)**, persistencia de partidas y suite de **19 pruebas JUnit 5 + CI**.

> [!NOTE]
> **Historial de versiones:** el estado original de la primera entrega quedó congelado en el tag y release [**`TP_UNLu`**](https://github.com/Baisa54/GameMolino/releases/tag/TP_UNLu). La evolución arquitectónica de escritorio está en **`v2.0.0`** y la versión web full-stack en **`v3.0.0`**.

---

## Jugar en línea (Web)

- **Aplicación Web (GitHub Pages):** [**https://baisa54.github.io/GameMolino-Web/**](https://baisa54.github.io/GameMolino-Web/)
- **Repositorio Frontend (React + TypeScript + Tailwind):** [`Baisa54/GameMolino-Web`](https://github.com/Baisa54/GameMolino-Web)
- **Backend API en vivo (Render Free):** [`/api/health`](https://game-molino-api.onrender.com/api/health) *(el plan gratuito entra en reposo tras 15 min sin uso; la primera petición puede demorar ~30–50 s en despertar)*.

---

## Vista previa de la interfaz de escritorio

![Vista Gráfica de GameMolino](docs/preview_ui.png)

---

## Características principales

- **Versión Web Full-Stack (`Spring Boot` + `SSE`):** salas concurrentes aisladas (`Bot` y `PvP` con códigos de invitación y actualizaciones en tiempo real).
- **Reglas clásicas completas:** colocación, movimiento adyacente, **protección de molinos** y **victoria por bloqueo** además de captura y rendición.
- **Modo Solitario vs IA (`Strategy`):** oponente automático con niveles **Fácil** y **Intermedio** que completa molinos, bloquea amenazas e intercepta fichas clave.
- **Cliente de escritorio (Java RMI + Swing `Graphics2D`):** tema oscuro, líneas diagonales visibles, resaltado de molinos activos, selección y destinos válidos.
- **Calidad y CI:** construcción con **Maven**, persistencia mediante **Memento** + **Repository** y verificación continua en **GitHub Actions** (**19 tests JUnit 5 + MockMvc**).

---

## Documentación

| Sección | Contenido | Enlace |
| :--- | :--- | :--- |
| **Reglas del juego** | Tablero de 24 casillas, fases, protección de molinos y condiciones de victoria | [Ver `docs/reglas.md`](docs/reglas.md) |
| **Arquitectura y patrones** | MVC + RMI, capa Web REST/SSE, los 10 patrones aplicados y diagrama UML | [Ver `docs/arquitectura.md`](docs/arquitectura.md) |
| **Compilación, tests y ejecución** | Comandos Maven (`mvn test`), API Spring Boot, Docker y ejecución RMI/Swing | [Ver `docs/ejecucion.md`](docs/ejecucion.md) |

---

## Vista general de la arquitectura

![Diagrama de Clases UML - GameMolino](docs/diagrama_clases_uml.png)

---

## Autor

**Salvador Baez** — [@Baisa54](https://github.com/Baisa54)
