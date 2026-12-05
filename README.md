# sibarita-api (Paso 2: datos y cargador)

Requisitos: Java 17+ y Maven (o abrir el proyecto en IntelliJ / VS Code, que usan el pom.xml).

## Cargar los datos de demo en Atlas

1. Copia `local.properties.example` como `local.properties` (raíz del proyecto, junto al pom.xml).
2. Reemplaza `<db_password>` por tu contraseña real (sin los símbolos < >; codifica caracteres especiales).
3. Ejecuta:

       mvn spring-boot:run

Verás en consola: "Datos cargados: {servicios=5, tickets=18, problemas=4, articulos=5, contadores=3}".
Con `sibarita.cargar-al-iniciar=true` cada arranque borra y recarga todo (relojes de SLA frescos).
Ponlo en `false` cuando ya no quieras recargar.

`local.properties` está en .gitignore: nunca lo subas ni lo incluyas en un zip.
Alternativa sin archivo: variable de entorno `SPRING_DATA_MONGODB_URI`.
