# Frontend — Pastelería Mil Sabores

Aplicación React para la tienda Pastelería Mil Sabores. Se comunica con el backend Spring Boot mediante la API REST y presenta las funciones según la sesión y el rol.

## Requisitos

- Node.js y npm.
- Backend ejecutándose en http://localhost:8080.
- MySQL iniciado y backend configurado con las variables de entorno requeridas.

## Ejecución local

Desde esta carpeta:

    npm install
    npm run dev

Abrir la dirección que informa Vite, normalmente http://localhost:5173. El backend permite el origen local 5173 mediante CORS.

## Verificación

    npm test
    npm run build
    npm run lint

Karma puede requerir abrir en un navegador la dirección que muestra la terminal para ejecutar las pruebas.

## Estructura

- src/pages/: páginas del catálogo, autenticación, carrito, checkout y administración.
- src/components/: componentes de interfaz reutilizables.
- src/services/api.js: comunicación HTTP con el backend.
- src/tests/: pruebas Jasmine/Karma.
- docs/API_Integracion.md: integración, rutas y resultados de verificación.
- docs/cobertura-pruebas.md: resultados registrados y estado de vigencia.

Para arquitectura general, requisitos y manual de usuario, revisar la carpeta documentacion en la raíz del proyecto.
