# Backend — Pastelería Mil Sabores

API REST de Pastelería Mil Sabores, desarrollada con Spring Boot. Integra MySQL mediante Spring Data JPA y protege las operaciones con Spring Security y JWT.

## Requisitos

- Java compatible con backend/pom.xml.
- MySQL con la base configurada.
- Variables de entorno locales, incluidas DB_PASSWORD y JWT_SECRET. Nunca publicar sus valores.

## Inicio

1. Iniciar MySQL.
2. Configurar las variables de entorno necesarias en IntelliJ o en el entorno local.
3. Ejecutar BackendApplication en IntelliJ, o desde esta carpeta:

   .\mvnw.cmd spring-boot:run

La API inicia normalmente en el puerto 8080. Swagger UI: http://localhost:8080/swagger-ui/index.html.

## Pruebas

Desde esta carpeta, ejecutar:

    .\mvnw.cmd test

Las pruebas de integración documentadas, incluyendo su alcance y ejecución, están en PRUEBAS_INTEGRACION.md. Utilizan H2 en memoria para aislar la suite y no reemplazan la verificación manual contra MySQL.

## Paquetes principales

- controller/: endpoints REST.
- service/: reglas del negocio y coordinación de operaciones.
- repository/: acceso a datos con Spring Data JPA.
- model/: entidades persistentes.
- security/: autenticación y autorización.

La guía de API e integración se encuentra en ../frontend/docs/API_Integracion.md; los documentos académicos generales están en ../documentacion.
