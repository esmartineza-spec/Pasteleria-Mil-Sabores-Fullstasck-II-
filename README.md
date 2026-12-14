# Pastelería Mil Sabores — Evaluación Parcial 3

Aplicación web de comercio académico que integra un frontend React con un backend Spring Boot y una base de datos MySQL. La solución permite consultar productos y categorías, gestionar carrito y pedidos, administrar datos autorizados y aplicar autenticación/autorización por roles.

## Arquitectura

- frontend/: React, Vite y React Router; consume la API con fetch.
- backend/: Spring Boot, Spring Security, Spring Data JPA y API REST versionada.
- MySQL: persistencia relacional de productos, categorías, usuarios y pedidos.
- Swagger UI: documentación y exploración de endpoints.
- documentacion/: ERS de EP3, manual de usuario y documentación de API/integración.

## Perfiles

- CLIENTE: catálogo, carrito, pedidos propios y compra.
- VENDEDOR: consulta de productos y pedidos conforme a las autorizaciones.
- ADMIN: gestión administrativa de productos, categorías, usuarios y pedidos.

La autorización se valida en el backend además de limitar las rutas y opciones del frontend.

## Requisitos para ejecutar localmente

- Java compatible con la versión declarada en backend/pom.xml.
- MySQL y una base de datos configurada para la aplicación.
- Node.js y npm.
- Variables de entorno del backend configuradas localmente, incluyendo DB_PASSWORD y JWT_SECRET. No guardar sus valores en GitHub ni compartirlos en capturas.

## Inicio del backend

1. Iniciar MySQL.
2. Abrir backend en IntelliJ y ejecutar BackendApplication, o iniciar desde una terminal ubicada en backend con el wrapper Maven:

   .\mvnw.cmd spring-boot:run

3. Confirmar el inicio en el puerto 8080.
4. Swagger UI: http://localhost:8080/swagger-ui/index.html

## Inicio del frontend

Desde una terminal en frontend:

1. npm install (primera ejecución o cuando cambien las dependencias).
2. npm run dev.
3. Abrir http://localhost:5173, usando el puerto local permitido por la configuración CORS.

## Pruebas

- Frontend: ejecutar npm test desde frontend y conectar el navegador indicado por Karma.
- Backend: ejecutar .\mvnw.cmd test desde backend.
- Pruebas de integración documentadas: backend/PRUEBAS_INTEGRACION.md.

Los informes deben actualizarse con la fecha y los resultados de la ejecución final entregada; los porcentajes de cobertura no son un umbral declarado aquí como requisito de la pauta.

## Documentación de entrega

- documentacion/ERS_Mil_Sabores_EP3.md
- documentacion/Manual_Usuario_Mil_Sabores_EP3.md
- frontend/docs/API_Integracion.md
- backend/PRUEBAS_INTEGRACION.md

El manual debe completarse con capturas reales y sin secretos ni datos personales. Los detalles de configuración sensibles se mantienen fuera del repositorio.

## Alcance

La aplicación registra y consulta pedidos. No integra una pasarela bancaria para realizar cobros reales ni un proveedor externo de despacho.
