# El Molino (`GameMolino`)

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Arquitectura](https://img.shields.io/badge/Arquitectura-MVC%20%2B%20RMI-2563EB)](#arquitectura-y-patrones-de-diseño)
[![Patrones](https://img.shields.io/badge/Patrones%20de%20Diseño-9%20aplicados-7C3AED)](#arquitectura-y-patrones-de-diseño)
[![UNLu POO](https://img.shields.io/badge/UNLu-POO%20(195157)-059669)](#autor)
[![Release TP_UNLu](https://img.shields.io/badge/Release-TP__UNLu-4F46E5)](https://github.com/Baisa54/GameMolino/releases/tag/TP_UNLu)

Implementación multijugador en red del clásico juego de estrategia **El Molino (*Nine Men's Morris*)**, desarrollada en **Java** con arquitectura **MVC distribuida mediante Java RMI** (`LibreriaRMIMVC.jar`), doble interfaz de usuario (**Swing gráfica** y **consola visual**) y persistencia de estado.

> [!NOTE]
> **Entrega académica vs. versión actual:** el código exacto presentado para el Trabajo Práctico de *Programación Orientada a Objetos (UNLu)* se conserva intacto en el tag y release [**`TP_UNLu`**](https://github.com/Baisa54/GameMolino/releases/tag/TP_UNLu). La rama `master` evoluciona sobre esa base aplicando patrones de diseño orientados a objetos para mejorar modularidad, mantenibilidad y encapsulamiento.

---

## Descripción del juego

**El Molino** enfrenta a dos jugadores (**Blancas** y **Negras**) con **9 fichas** cada uno sobre un tablero formado por **tres cuadrados concéntricos interconectados** con **24 casillas** (`A1` a `G7`).

### Fases de la partida

1. **Primera fase — Colocación de fichas:** los jugadores alternan turnos colocando una ficha por vez en cualquier casilla libre del tablero.
2. **Formación de molinos:** cada vez que un jugador alinea **3 fichas propias consecutivas** (horizontal, vertical o diagonalmente), forma un *molino* y debe **eliminar una ficha del rival** antes de ceder el turno.
3. **Segunda fase — Movimiento:** cuando ambos jugadores colocaron sus 9 fichas, comienzan a desplazar sus piezas hacia **casillas adyacentes libres** con el objetivo de formar nuevos molinos y bloquear al oponente.

### Condición de victoria

Gana la partida quien logre eliminar **7 fichas del rival** (dejándolo con menos de 3 piezas en juego) o cuando el oponente decide **rendirse**.

---

## Características principales

- **Multijugador en red con Java RMI:** servidor centralizado (`AppServidor`) que expone el modelo remoto `IJuego` y notifica eventos en tiempo real a los clientes conectados.
- **Vistas intercambiables (`IVista`):** soporte simultáneo para clientes con interfaz gráfica interactiva (`VistaGrafica`) o línea de comandos visual (`VistaConsola`).
- **Gestión de jugadores y ranking:** registro, inicio de sesión y listado **Top 5** ordenado por partidas ganadas.
- **Persistencia y reanudación de partidas:** guardado de instantáneas internas de partida (`continuarPartida` / `guardarPartida`) y serialización automática del servidor al cerrarse (`juego.dat`).

---

## Arquitectura y Patrones de Diseño

El sistema separa estrictamente la lógica de dominio, la presentación y el control remoto bajo **MVC**, incorporando los siguientes patrones orientados a objetos:

| Patrón | Categoría | Ubicación en el proyecto | Responsabilidad |
| :--- | :--- | :--- | :--- |
| **MVC** | Arquitectónico | `Modelo`, `Vista`, `Controlador` | Desacopla reglas del juego, interfaces de usuario y coordinación de acciones |
| **Observer (RMI)** | Comportamiento | `Juego` (`ObservableRemoto`), `Controlador` (`IObservadorRemoto`), `Eventos` | Sincroniza en tiempo real a todos los clientes ante cada jugada o cambio de fase |
| **Singleton** | Creacional | `Juego.getInstancia()`, `readResolve()` | Garantiza una única instancia sincronizada del juego y preserva unicidad al deserializar |
| **Chain of Responsibility** | Comportamiento | `Modelo/Validaciones/` (`ValidadorJugada` y 7 validadores) | Encadena validaciones de jugador activo, turno, posición, casilla libre, ficha y adyacencia |
| **State** | Comportamiento | `Modelo/Estados/` (`EstadoJuego` y 5 estados concretos) | Encapsula reglas y transiciones (`SIN_COMENZAR`, `PRIMERA_FASE`, `SEGUNDA_FASE`, `EstadoEliminandoFicha`, `FINALIZADO`) |
| **Memento** | Comportamiento | `Juego.MementoJuego`, `AdministradorPartidasGuardadas` | Captura y restaura copias profundas del estado de partida sin romper el encapsulamiento |
| **Template Method** | Comportamiento | `VistaBase` (`VistaGrafica`, `VistaConsola`) | Unifica la construcción del tablero `7×7` y operaciones visuales comunes delegando la configuración de casillas |
| **Factory Method** | Creacional | `AppClienteBase` (`AppVistaGrafica`, `AppVistaGrafica2`, `AppVistaConsola`) | Centraliza el arranque RMI y diálogos de conexión delegando `crearVista()` y hooks |
| **Repository** | Persistencia | `IRepositorioJuego`, `RepositorioJuegoSerializado` | Abstrae la lectura y escritura de `Juego` desacoplando `AppServidor` de `Serializador` |

---

## Diagrama de Clases UML

![Diagrama de Clases UML - GameMolino](docs/diagrama_clases_uml.png)

---

## Estructura del proyecto

```text
GameMolino/
├── LibreriaRMIMVC.jar                       # Librería MVC distribuida sobre Java RMI
├── docs/
│   └── diagrama_clases_uml.png              # Diagrama de clases UML actualizado
└── src/ar/edu/unlu/molino195157/
    ├── AppServidor.java                     # Punto de entrada del servidor RMI (puerto 8888)
    ├── AppClienteBase.java                  # Base Factory Method para clientes RMI
    ├── AppVistaGrafica.java                 # Cliente gráfico 1 (puerto por defecto 9999)
    ├── AppVistaGrafica2.java                # Cliente gráfico 2 (puerto por defecto 9998)
    ├── AppVistaConsola.java                 # Cliente consola visual (puerto por defecto 9997)
    ├── Controlador/
    │   └── Controlador.java                 # Controlador remoto (IControladorRemoto)
    ├── Modelo/
    │   ├── Clases/                          # Juego (+ MementoJuego), Tablero, Casilla, CombinacionDeMolino, Jugador, TransformadorDePosiciones
    │   ├── Enums/                           # Eventos, Fase, Posicion
    │   ├── Estados/                         # EstadoJuego + 5 estados concretos (State)
    │   ├── Interfaces/                      # IJuego
    │   ├── Persistencia/                    # IRepositorioJuego, RepositorioJuegoSerializado, AdministradorPartidasGuardadas, Serializador, AddableObjectOutputStream
    │   └── Validaciones/                    # SolicitudJugada, ValidadorJugada + 7 validadores (Chain of Responsibility)
    └── Vista/                               # IVista, VistaBase, VistaGrafica, VistaConsola, PanelLinea
```

---

## Compilación y ejecución

### Requisitos

- **Java JDK 21** o superior (`javac` y `java`).
- **`LibreriaRMIMVC.jar`** (incluida en la raíz del repositorio).

### 1. Compilar el proyecto

**Windows (PowerShell):**
```powershell
if (!(Test-Path out)) { New-Item -ItemType Directory -Path out | Out-Null }
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp "LibreriaRMIMVC.jar" -d out $sources
```

**Linux / macOS (Bash):**
```bash
mkdir -p out
javac -encoding UTF-8 -cp LibreriaRMIMVC.jar -d out $(find src -name "*.java")
```

### 2. Iniciar servidor y clientes (en terminales separadas)

1. **Levantar el servidor** (escucha por defecto en el puerto `8888`):
   ```powershell
   java -Dfile.encoding=UTF-8 -cp "out;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppServidor
   ```
   *(En Linux/macOS reemplazar `;` por `:` en `-cp`.)*

2. **Conectar dos clientes** (uno por cada jugador, usando la misma IP del servidor y puertos de cliente distintos, por ejemplo `9999` y `9998`):
   ```powershell
   # Jugador 1 (Vista Gráfica)
   java -Dfile.encoding=UTF-8 -cp "out;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppVistaGrafica

   # Jugador 2 (Vista Gráfica)
   java -Dfile.encoding=UTF-8 -cp "out;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppVistaGrafica2

   # Alternativa: Cliente con Consola Visual (puerto por defecto 9997)
   java -Dfile.encoding=UTF-8 -cp "out;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppVistaConsola
   ```

### Comandos en `VistaConsola`

| Comando | Descripción |
| :--- | :--- |
| `registrarse <alias> <contraseña>` | Registra un nuevo jugador |
| `iniciarSesion <alias> <contraseña>` | Inicia sesión con una cuenta existente |
| `unirseBlancas` / `unirseNegras` | Asigna el bando para comenzar la partida |
| `ingresar <posicion>` | Coloca una ficha en la casilla indicada (ej. `ingresar A1`) |
| `mover <desde> <hasta>` | Mueve una ficha propia a una casilla adyacente libre |
| `eliminar <posicion>` | Elimina una ficha del oponente tras formar un molino |
| `continuar` / `rendirse` / `top5` / `help` | Reanuda partida guardada, se rinde, lista Top 5 o muestra ayuda |

---

## Autor

- **Salvador Baez** — Legajo `195157`
- **Materia:** Programación Orientada a Objetos — Universidad Nacional de Luján (UNLu)
