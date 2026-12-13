# Compilación, Ejecución y Comandos

[← Volver al README](../README.md)

---

## Requisitos

- **Java JDK 21** o superior (`javac` y `java`).
- **`LibreriaRMIMVC.jar`** (incluida en la raíz del repositorio).

---

## 1. Compilar el proyecto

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

## 2. Iniciar servidor y clientes

Ejecutá cada proceso en una terminal independiente (en Linux/macOS reemplazá `;` por `:` en `-cp`).

1. **Levantar el servidor** (puerto por defecto `8888`):
   ```powershell
   java -Dfile.encoding=UTF-8 -cp "out;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppServidor
   ```

2. **Conectar dos clientes** (apuntando a la IP y puerto del servidor, usando puertos de cliente distintos):
   ```powershell
   # Jugador 1 — Vista Gráfica (puerto por defecto 9999)
   java -Dfile.encoding=UTF-8 -cp "out;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppVistaGrafica

   # Jugador 2 — Vista Gráfica (puerto por defecto 9998)
   java -Dfile.encoding=UTF-8 -cp "out;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppVistaGrafica2

   # Alternativa — Vista Consola Visual (puerto por defecto 9997)
   java -Dfile.encoding=UTF-8 -cp "out;LibreriaRMIMVC.jar" ar.edu.unlu.molino195157.AppVistaConsola
   ```

> [!TIP]
> Si abrís el proyecto desde VS Code / Antigravity, ya incluye tareas y configuraciones de lanzamiento listas en `.vscode/tasks.json` y `.vscode/launch.json`.

---

## 3. Comandos en `VistaConsola`

| Comando | Descripción |
| :--- | :--- |
| `registrarse <alias> <contraseña>` | Crea una nueva cuenta de jugador |
| `iniciarSesion <alias> <contraseña>` | Inicia sesión con una cuenta existente |
| `unirseBlancas` / `unirseNegras` | Elige bando y comienza la partida al completarse ambos jugadores |
| `ingresar <posicion>` | Coloca una ficha en la casilla indicada (ej. `ingresar A1`) |
| `mover <desde> <hasta>` | Mueve una ficha propia a una casilla adyacente libre |
| `eliminar <posicion>` | Elimina una ficha del rival tras formar un molino |
| `continuar` | Restaura la última partida guardada |
| `rendirse` | Da la partida por perdida y suma victoria al rival |
| `top5` | Muestra el ranking de los 5 jugadores con más victorias |
| `help` | Lista los comandos disponibles |
