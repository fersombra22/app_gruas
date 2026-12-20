# App Grúas — Gestión de Servicios con Patrón Facade y Docker

Aplicación desarrollada en **Java 17** para la gestión de flota de camiones y solicitudes de servicios de grúas, implementando el **Patrón de Diseño Facade** y contenedorización con **Docker**.

---

## 🏛️ Arquitectura y Patrones (`src/`)
- `modelo/` — Entidades del dominio: `Camion.java`, `Solicitud.java`
- `patrones/` — `SistemaGruasFacade.java` (fachada unificada de operaciones), `FlotaManager.java` y `estado/`
- `main/` — Punto de entrada de la aplicación
- `data/` — Persistencia de datos en formato JSON

---

## 🐳 Ejecución con Docker (`eclipse-temurin:17-jdk`)

El `Dockerfile` copia la carpeta `data/` y el ejecutable `gruas-app.jar` dentro de `/app`:

```bash
# Construir la imagen Docker
docker build -t gruas-java-app .

# Ejecutar el contenedor
docker run gruas-java-app
```

### Ejecución local sin Docker (Java 17)
```bash
java -jar gruas-app.jar
```
