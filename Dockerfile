# ── Etapa 1: Compilación ──────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copiar todo el código fuente
COPY src/ src/

# Compilar todas las clases
RUN mkdir -p out && \
    find src -name "*.java" > fuentes.txt && \
    javac -d out @fuentes.txt

# Empaquetar en JAR ejecutable
RUN jar cfe biblioteca.jar main.Main -C out .

# ── Etapa 2: Imagen final (más liviana, solo JRE) ────────────────────────────
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copiar solo el JAR desde la etapa de compilación
COPY --from=builder /app/biblioteca.jar biblioteca.jar

# Crear directorio de datos (será montado como volumen)
RUN mkdir -p /app/data

# Variable que usa la clase Persistencia para saber dónde guardar los archivos
ENV DATA_DIR=/app/data

# Ejecutar con stdin interactivo y pasar la ruta de datos al JVM
ENTRYPOINT ["java", "-Ddata.dir=/app/data", "-jar", "biblioteca.jar"]
