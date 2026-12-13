# Compilación, Tests y Ejecución

[← Volver al README](../README.md)

---

## Requisitos

- **Java JDK 21** o superior (`javac` y `java`).
- **Apache Maven 3.9+** (opcional para compilación manual; requerido para ejecutar la suite **JUnit 5** con `mvn test`).
- **`LibreriaRMIMVC.jar`** (incluida en la raíz del repositorio).

---

## 1. Compilar y ejecutar tests (Maven)

```powershell
# Ejecutar toda la suite de tests unitarios e integración (JUnit 5)
mvn test

# Solo compilar código principal
mvn compile
```

### Alternativa manual sin Maven (solo código principal)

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

---

## 2. Iniciar servidor y clientes (RMI)

Ejecutá cada proceso en una terminal independiente (si compilaste con Maven usá `target\classes` en lugar de `out`; en Linux/macOS reemplazá `;` por `:` en `-cp`).

1. **Levantar el servidor** (puerto por defecto `8888`):
   ```powershell
   java -Dfile.encoding=UTF-8 -cp "target\classes;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppServidor
   ```

2. **Conectar clientes** (uno solo si jugás **vs Bot**, o dos para **multijugador**):
   ```powershell
   # Jugador 1 — Vista Gráfica (puerto por defecto 9999)
   java -Dfile.encoding=UTF-8 -cp "target\classes;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppVistaGrafica

   # Jugador 2 — Vista Gráfica (puerto por defecto 9998)
   java -Dfile.encoding=UTF-8 -cp "target\classes;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppVistaGrafica2

   # Alternativa — Vista Consola Visual (puerto por defecto 9997)
   java -Dfile.encoding=UTF-8 -cp "target\classes;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppVistaConsola
   ```

> [!TIP]
> Para jugar en solitario en `VistaGrafica`, registrate o iniciá sesión y presioná **Jugar vs Bot Fácil** o **Jugar vs Bot Medio**. En tablero gráfico no necesitás alternar modos: cada clic coloca en Fase 1, selecciona/mueve en Fase 2 (mostrando en verde los destinos válidos) o elimina al rival al formar un molino.

---

## 3. Comandos en `VistaConsola`

| Comando | Descripción |
| :--- | :--- |
| `registrarse <alias> <contraseña>` | Crea una nueva cuenta de jugador |
| `iniciarSesion <alias> <contraseña>` | Inicia sesión con una cuenta existente |
| `unirseBlancas` / `unirseNegras` | Elige bando y comienza la partida al completarse ambos jugadores |
| `jugarBot <facil\|intermedio>` | Inicia una partida en solitario con Blancas contra el Bot elegido |
| `ingresar <posicion>` | Coloca una ficha en la casilla indicada (ej. `ingresar A1`) |
| `mover <desde> <hasta>` | Mueve una ficha propia a una casilla adyacente libre |
| `eliminar <posicion>` | Elimina una ficha del rival tras formar un molino |
| `continuar` | Restaura la última partida guardada |
| `rendirse` | Da la partida por perdida y suma victoria al rival |
| `top5` | Muestra el ranking de los 5 jugadores con más victorias |
| `help` | Lista los comandos disponibles |
