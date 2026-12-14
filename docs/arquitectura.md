# Arquitectura y Patrones de Diseño

[← Volver al README](../README.md)

**GameMolino** separa limpiamente las reglas de negocio (`Modelo`) para servir tanto al **cliente de escritorio distribuido con Java RMI** (`LibreriaRMIMVC.jar`) como al **backend web REST + Server-Sent Events (Spring Boot)** consumido desde el repositorio frontend [**`Baisa54/GameMolino-Web`**](https://github.com/Baisa54/GameMolino-Web).

---

## Patrones de diseño aplicados

| Patrón | Categoría | Ubicación en el proyecto | Responsabilidad |
| :--- | :--- | :--- | :--- |
| **MVC** | Arquitectónico | `Modelo`, `Vista`, `Controlador` | Separa reglas del juego, interfaces de usuario y coordinación remota |
| **Observer (RMI)** | Comportamiento | `Juego` (`ObservableRemoto`), `Controlador` (`IObservadorRemoto`), `Eventos` | Sincroniza a clientes RMI y suscriptores SSE de cada sala ante jugadas o transiciones |
| **Singleton** | Creacional | `Juego.getInstancia()`, `readResolve()` | Garantiza una única instancia en el servidor RMI (mientras `crearPartidaAislada()` aísla salas web) |
| **Chain of Responsibility** | Comportamiento | `Modelo/Validaciones/` (`ValidadorJugada` + 8 validadores) | Encadena validaciones de jugador activo, turno, posición, casilla libre, ficha, adyacencia y **protección de molino** |
| **State** | Comportamiento | `Modelo/Estados/` (`EstadoJuego` + 5 estados concretos) | Encapsula reglas y transiciones (`SIN_COMENZAR`, `PRIMERA_FASE`, `SEGUNDA_FASE`, `EstadoEliminandoFicha`, `FINALIZADO`) |
| **Strategy** | Comportamiento | `Modelo/Bot/` (`EstrategiaBot`, `BotFacil`, `BotIntermedio`, `DificultadBot`, `MovimientoBot`) | Encapsula niveles intercambiables de IA para partidas en solitario |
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
├── Dockerfile                               # Imagen multi-stage para despliegue Docker (Render Free)
├── render.yaml                              # Blueprint de despliegue en Render Free Web Service
├── pom.xml                                  # Configuración Maven + Spring Boot 3.4 + JUnit 5
├── LibreriaRMIMVC.jar                       # Librería MVC distribuida sobre Java RMI
├── docs/
│   ├── arquitectura.md                      # Este documento
│   ├── ejecucion.md                         # Guía de compilación, tests, Web API y RMI
│   ├── reglas.md                            # Reglas de El Molino
│   ├── preview_ui.png                       # Captura de la interfaz gráfica de escritorio
│   └── diagrama_clases_uml.png              # Diagrama de clases UML actualizado
├── src/
│   ├── main/resources/application.properties # Configuración de puerto Spring Boot (${PORT:8080})
│   └── ar/edu/unlu/molino195157/
│       ├── AppServidor.java                 # Servidor RMI clásico (puerto 8888)
│       ├── AppClienteBase.java              # Base Factory Method para clientes RMI
│       ├── AppVistaGrafica.java             # Cliente gráfico 1 (puerto por defecto 9999)
│       ├── AppVistaGrafica2.java            # Cliente gráfico 2 (puerto por defecto 9998)
│       ├── AppVistaConsola.java             # Cliente consola visual (puerto por defecto 9997)
│       ├── Controlador/
│       │   └── Controlador.java             # Controlador remoto (IControladorRemoto)
│       ├── Modelo/
│       │   ├── Bot/                         # EstrategiaBot, BotFacil, BotIntermedio, DificultadBot, MovimientoBot
│       │   ├── Clases/                      # Juego (+ crearPartidaAislada y MementoJuego), Tablero, Casilla, CombinacionDeMolino, Jugador, TransformadorDePosiciones
│       │   ├── Enums/                       # Eventos, Fase, Posicion
│       │   ├── Estados/                     # EstadoJuego + 5 estados concretos
│       │   ├── Interfaces/                  # IJuego
│       │   ├── Persistencia/                # IRepositorioJuego, RepositorioJuegoSerializado, AdministradorPartidasGuardadas, Serializador, AddableObjectOutputStream
│       │   └── Validaciones/                # SolicitudJugada, ValidadorJugada + 8 validadores
│       ├── Vista/                           # IVista, VistaBase, VistaGrafica, VistaConsola, PanelTableroGrafico
│       └── Web/                             # MolinoWebApplication, MolinoRestController, GestorSalasWeb, SalaPartida, CorsConfig, dto/
└── test/ar/edu/unlu/molino195157/           # Suite de 19 tests (Tablero, Reglas, Memento, Bot, WebApiIntegrationTest)
```
