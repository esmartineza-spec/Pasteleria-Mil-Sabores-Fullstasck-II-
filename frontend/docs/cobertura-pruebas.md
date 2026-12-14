# Informe de pruebas y cobertura — Pastelería Mil Sabores

**Evaluación:** Parcial 3 — DSY1104 Desarrollo Fullstack II  
**Actualización del documento:** 1 de diciembre de 2026

## 1. Propósito y alcance

Este informe separa las pruebas unitarias del frontend, las pruebas de integración del backend y las comprobaciones manuales. Los porcentajes de cobertura se refieren únicamente al código instrumentado por la herramienta correspondiente; no son un porcentaje global de calidad ni una medición de pruebas de carga.

## 2. Frontend — Jasmine y Karma

### Último resultado informado

En una ejecución anterior reportada por el estudiante se registraron:

- 92 pruebas exitosas.
- Statements: 97,28 % (466/479).
- Branches: 89,39 % (295/330).
- Functions: 95,31 % (122/128).
- Lines: 98,15 % (425/433).

**Estado de vigencia:** estos valores son históricos y corresponden a una ejecución anterior a los cambios finales de integración/autenticación. No se afirma aquí que representen una ejecución sobre el estado actual del repositorio. Repetir las pruebas antes de presentar el paquete final y reemplazar estos valores si cambian.

### Áreas cubiertas en la suite

Las especificaciones Jasmine del frontend incluyen, entre otras, componentes de producto, catálogo, administración y servicios de persistencia/autenticación/carrito/pedidos. Revisar la carpeta frontend/src/tests para el inventario exacto de archivos y escenarios vigentes.

### Ejecución

Desde la carpeta frontend, ejecutar npm test. Si Karma indica que no hay navegador capturado, abrir la dirección que muestra Karma en Microsoft Edge/Chrome y conectar el navegador. Registrar el resultado final completo, incluido el resumen de cobertura.

## 3. Backend — pruebas de integración

El informe backend/PRUEBAS_INTEGRACION.md registra cuatro pruebas con MockMvc y contexto Spring Boot:

| Escenario | Resultado documentado |
|---|---|
| GET de pedidos sin autenticación | 401 esperado y aprobado. |
| Login de cliente y consulta del catálogo | 200 y token emitido; aprobado. |
| Intento de crear producto con rol cliente | 403 esperado y aprobado. |
| Renovación, rotación, logout y rechazo de sesión revocada | Aprobado. |

**Resultado registrado:** BUILD SUCCESS; 4 pruebas ejecutadas, 0 fallidas, 0 errores, 0 omitidas. La ejecución usa H2 en memoria, aislada de la base MySQL de desarrollo. No confundir este resultado con cobertura de líneas ni con una prueba de carga.

### Ejecución

Desde la carpeta backend, ejecutar:

    .\mvnw.cmd -Dtest=IntegrationFlowTest test

## 4. Comprobaciones manuales registradas

- Swagger respondió 200 en GET /api/v1/productos y devolvió datos JSON.
- El estudiante comprobó creación y eliminación de producto desde la interfaz con cambios reflejados en MySQL.
- Se comprobó inicio de sesión administrativo y visualización del catálogo desde el backend.
- Se comprobó que un vendedor no ingresa a /admin y puede consultar las vistas de productos y pedidos permitidas.

Las capturas de evidencia deben añadirse a la entrega final, sin credenciales, JWT ni datos personales visibles.

## 5. Verificación final pendiente

Antes de cerrar esta versión, ejecutar de nuevo las pruebas frontend y backend sobre el código exacto que se entregará; guardar la fecha, resultados y cobertura final. Si se realizan cambios posteriores, volver a correr las pruebas afectadas y actualizar este informe.
