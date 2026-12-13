# Arquitectura y Patrones de Diseño

[← Volver al README](../README.md)

**GameMolino** está estructurado sobre una arquitectura **MVC distribuida con Java RMI** (`LibreriaRMIMVC.jar`), donde el servidor mantiene el estado autoritativo de la partida y los clientes se suscriben de forma remota para recibir notificaciones en tiempo real.

---

## Patrones de diseño aplicados

| Patrón | Categoría | Ubicación en el proyecto | Responsabilidad |
| :--- | :--- | :--- | :--- |
| **MVC** | Arquitectónico | `Modelo`, `Vista`, `Controlador` | Separa reglas del juego, interfaces de usuario y coordinación remota |
| **Observer (RMI)** | Comportamiento | `Juego` (`ObservableRemoto`), `Controlador` (`IObservadorRemoto`), `Eventos` | Sincroniza a todos los clientes conectados ante cada jugada o transición |
| **Singleton** | Creacional | `Juego.getInstancia()`, `readResolve()` | Garantiza una única instancia sincronizada del juego y unicidad al deserializar |
| **Chain of Responsibility** | Comportamiento | `Modelo/Validaciones/` (`ValidadorJugada` + 8 validadores) | Encadena validaciones de jugador activo, turno, posición, casilla libre, ficha, adyacencia y **protección de molino** |
| **State** | Comportamiento | `Modelo/Estados/` (`EstadoJuego` + 5 estados concretos) | Encapsula reglas y transiciones (`SIN_COMENZAR`, `PRIMERA_FASE`, `SEGUNDA_FASE`, `EstadoEliminandoFicha`, `FINALIZADO`) |
| **Strategy** | Comportamiento | `Modelo/Bot/` (`EstrategiaBot`, `BotFacil`, `BotIntermedio`, `DificultadBot`, `MovimientoBot`) | Encapsula niveles intercambiables de IA para partidas en solitario contra el servidor |
| **Memento** | Comportamiento | `Juego.MementoJuego`, `AdministradorPartidasGuardadas` | Captura y restaura copias profundas del estado de partida sin romper el encapsulamiento |
| **Template Method** | Comportamiento | `VistaBase` (`VistaGrafica`, `VistaConsola`), `PanelTableroGrafico` | Unifica el lienzo del tablero `Graphics2D` y el flujo base delegando interactividad y clics |
| **Factory Method** | Creacional | `AppClienteBase` (`AppVistaGrafica`, `AppVistaGrafica2`, `AppVistaConsola`) | Centraliza el arranque RMI y diálogos de conexión delegando `crearVista()` y hooks |
| **Repository** | Persistencia | `IRepositorioJuego`, `RepositorioJuegoSerializado` | Abstrae la lectura y escritura de `Juego` desacoplando `AppServidor` de `Serializador` |

---

## Diagrama de Clases UML

![Diagrama de Clases UML - GameMolino](diagrama_clases_uml.png)

---

## Estructura del proyecto

```text
GameMolino/
├── .github/workflows/ci.yml                 # Pipeline CI en GitHub Actions (JDK 21 + Maven)
├── pom.xml                                  # Configuración Maven + dependencias JUnit 5
├── LibreriaRMIMVC.jar                       # Librería MVC distribuida sobre Java RMI
├── docs/
│   ├── arquitectura.md                      # Este documento
│   ├── ejecucion.md                         # Guía de compilación, tests, ejecución y comandos
│   ├── reglas.md                            # Reglas de El Molino
│   ├── preview_ui.png                       # Captura de la interfaz gráfica moderna
│   └── diagrama_clases_uml.png              # Diagrama de clases UML actualizado
├── src/ar/edu/unlu/molino195157/
│   ├── AppServidor.java                     # Servidor RMI (puerto 8888)
│   ├── AppClienteBase.java                  # Base Factory Method para clientes RMI
│   ├── AppVistaGrafica.java                 # Cliente gráfico 1 (puerto por defecto 9999)
│   ├── AppVistaGrafica2.java                # Cliente gráfico 2 (puerto por defecto 9998)
│   ├── AppVistaConsola.java                 # Cliente consola visual (puerto por defecto 9997)
│   ├── Controlador/
│   │   └── Controlador.java                 # Controlador remoto (IControladorRemoto)
│   ├── Modelo/
│   │   ├── Bot/                             # EstrategiaBot, BotFacil, BotIntermedio, DificultadBot, MovimientoBot
│   │   ├── Clases/                          # Juego (+ MementoJuego), Tablero, Casilla, CombinacionDeMolino, Jugador, TransformadorDePosiciones
│   │   ├── Enums/                           # Eventos, Fase, Posicion
│   │   ├── Estados/                         # EstadoJuego + 5 estados concretos
│   │   ├── Interfaces/                      # IJuego
│   │   ├── Persistencia/                    # IRepositorioJuego, RepositorioJuegoSerializado, AdministradorPartidasGuardadas, Serializador, AddableObjectOutputStream
│   │   └── Validaciones/                    # SolicitudJugada, ValidadorJugada + 8 validadores (incl. ValidadorProteccionMolino)
│   └── Vista/                               # IVista, VistaBase, VistaGrafica, VistaConsola, PanelTableroGrafico
└── test/ar/edu/unlu/molino195157/           # Suite JUnit 5 (Tablero, Reglas, Memento/Persistencia, Bot)
```
