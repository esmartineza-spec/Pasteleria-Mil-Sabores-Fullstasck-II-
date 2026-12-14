# Informe de pruebas de integración — Mil Sabores

**Fecha:** 30 de noviembre de 2026  
**Módulo:** backend Spring Boot 4.1.2  
**Resultado de la ejecución:** 4 pruebas ejecutadas, 0 fallidas, 0 errores.

## Objetivo y alcance

Comprobar la integración entre Spring MVC, Spring Security, JWT, cookies de renovación y la persistencia de usuarios. Se usan solicitudes HTTP con MockMvc y el contexto completo de Spring Boot.

## Aislamiento de datos

Las pruebas usan H2 en memoria (`mil_sabores_test`) con `ddl-auto=create-drop`. No usan el esquema MySQL `mil_sabores` ni requieren `DB_PASSWORD` o `JWT_SECRET`. El secreto JWT configurado en la prueba es exclusivo del entorno de test.

## Casos cubiertos

| Caso | Resultado esperado | Resultado |
|---|---|---|
| GET `/api/v1/pedidos` sin sesión | HTTP 401 | Aprobado |
| Iniciar sesión con un cliente de prueba y consultar GET `/api/v1/productos` | HTTP 200 y JWT emitido | Aprobado |
| Crear producto con un token de cliente | HTTP 403 | Aprobado |
| Renovar sesión, comprobar rotación del refresh token, cerrar sesión y volver a renovar | Renovación HTTP 200; token anterior y sesión revocada HTTP 401; logout HTTP 204 | Aprobado |

El catálogo (`GET /api/v1/productos`) es público en la configuración actual. Por eso la prueba de acceso sin token usa el historial de pedidos, que sí requiere autenticación.

## Ejecución

Desde la carpeta `backend`, ejecutar:

```powershell
.\mvnw.cmd -Dtest=IntegrationFlowTest test
```

## Resultado observado

Maven terminó con `BUILD SUCCESS`. Surefire informó: `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`.

## Archivos relacionados

- `src/test/java/mil_sabores/backend/IntegrationFlowTest.java`
- `pom.xml` (dependencia H2 con alcance `test`)

## Comprobación manual del frontend

En Microsoft Edge, el inicio de sesión de demostración redirigió a `/admin`. El dashboard cargó los indicadores y los pedidos recientes. En `/admin/productos` se mostraron los 16 productos provenientes del backend/MySQL. Cerrar sesión devolvió correctamente a `/login`. No se modificaron productos ni pedidos durante esta comprobación.
