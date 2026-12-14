# Compilación, Tests y Ejecución

[← Volver al README](../README.md)

---

## Requisitos

- **Java JDK 21** o superior (`javac` y `java`).
- **Apache Maven 3.9+** (requerido para ejecutar la suite de **19 pruebas JUnit 5 / MockMvc**, compilar el JAR de Spring Boot o levantar la API).
- **`LibreriaRMIMVC.jar`** (incluida en la raíz del repositorio).

---

## 1. Compilar y ejecutar tests (Maven)

```powershell
# Ejecutar toda la suite (19 tests: modelo, Bot, persistencia y WebApiIntegrationTest)
mvn test

# Empaquetar el JAR ejecutable con Spring Boot
mvn package -DskipTests
```

---

## 2. Ejecutar la API Web (Spring Boot / Docker)

La API REST + SSE expone el motor del juego para el frontend web en [**`Baisa54/GameMolino-Web`**](https://github.com/Baisa54/GameMolino-Web).

**Local con Maven / JAR:**
```powershell
# Opción A: ejecutar directo desde Maven
mvn spring-boot:run

# Opción B: ejecutar el JAR empaquetado (opcional: restringir CORS)
$env:ALLOWED_ORIGINS = "https://baisa54.github.io"
java -Dfile.encoding=UTF-8 -jar target\game-molino-3.0.0.jar
```

**Con Docker (mismo entorno que Render):**
```bash
docker build -t game-molino-api .
docker run -p 8080:8080 -e ALLOWED_ORIGINS=https://baisa54.github.io game-molino-api
```

Verificá el estado en `http://localhost:8080/api/health`.

---

## 3. Ejecutar modo clásico de escritorio (Java RMI + Swing)

Ejecutá cada proceso en una terminal independiente (en Linux/macOS reemplazá `;` por `:` en `-cp`):

1. **Levantar el servidor RMI** (puerto por defecto `8888`):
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

## 4. Comandos en `VistaConsola`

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
