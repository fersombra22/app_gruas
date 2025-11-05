# 1. IMAGEN BASE: Utilizamos una imagen con el JRE (Java Runtime Environment) 17.
# 'openjdk:17-jdk-slim' es una imagen ligera que ya tiene todo lo necesario para correr Java.
FROM eclipse-temurin:17-jdk

# 2. DIRECTORIO DE TRABAJO: Define el directorio de la aplicación dentro del contenedor.
WORKDIR /app

# 3. COPIA DE DATOS: Copia la carpeta 'data' (nuestra simulación de base de datos JSON).
# Es CRUCIAL que tu carpeta 'data' esté al mismo nivel que el Dockerfile.
COPY data /app/data

# 4. COPIA DEL JAR: Copia el archivo JAR ejecutable de tu aplicación.
# IMPORTANTE: Debes asegurarte de que tu JAR compilado se llame EXACTAMENTE 'gruas-app.jar'.
COPY gruas-app.jar /app/gruas-app.jar

# 5. COMANDO DE EJECUCIÓN: Define el comando que se ejecuta cuando el contenedor inicia.
# Aquí es donde se lanza tu programa Java principal usando el JAR.
CMD ["java", "-jar", "gruas-app.jar"]