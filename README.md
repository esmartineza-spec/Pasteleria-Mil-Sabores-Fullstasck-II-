# Pastelería Mil Sabores

Aplicación web académica para la gestión y compra de productos de una pastelería. El sistema integra un frontend en React, una API REST desarrollada con Spring Boot y persistencia en MySQL. Incluye catálogo, carrito, registro e inicio de sesión, gestión de pedidos y paneles según el rol del usuario.

## Tecnologías

- **Frontend:** React, Vite, React Router y Bootstrap.
- **Backend:** Java, Spring Boot, Spring Web, Spring Data JPA, Spring Security y JWT.
- **Base de datos:** MySQL.
- **API:** endpoints REST bajo `/api/v1`, con documentación OpenAPI y Swagger UI.
- **Pruebas frontend:** Jasmine y Karma.
- **Pruebas backend:** JUnit / Spring Boot Test; revisar `backend/PRUEBAS_INTEGRACION.md` para el procedimiento de integración documentado.

## Estructura del proyecto

```text
backend/       API Spring Boot, persistencia, seguridad y pruebas
frontend/      Aplicación React y pruebas Jasmine/Karma
documentacion/ ERS, manual de usuario, documentación OpenAPI e integración
HTML/          Versión anterior de referencia
```

## Requisitos locales

- Java compatible con `backend/pom.xml`.
- MySQL Server y una base de datos local configurada para el proyecto.
- Node.js y npm.
- Variables de entorno `DB_PASSWORD` y `JWT_SECRET` disponibles para el proceso del backend. No incluyas sus valores en el repositorio ni en capturas.

## Ejecutar el proyecto

### 1. Base de datos

Inicia MySQL y confirma que la configuración del backend apunte a la base de datos local esperada. Define `DB_PASSWORD` y `JWT_SECRET` en la configuración de ejecución o en el entorno local.

### 2. Backend

Desde una terminal ubicada en `backend/`:

```powershell
.\mvnw.cmd spring-boot:run
```

El servidor utiliza el puerto `8080`. Swagger UI está disponible en:

```text
http://localhost:8080/swagger-ui/index.html
```

### 3. Frontend

Desde una terminal ubicada en `frontend/`:

```bash
npm install
npm run dev
```

Abre la dirección local que Vite indique en la terminal; normalmente `http://localhost:5173`.

## Funciones principales

- **Cliente:** explora y busca productos, administra el carrito, confirma compras y consulta sus pedidos.
- **Vendedor:** consulta el catálogo y gestiona o revisa pedidos según los permisos asignados.
- **Administrador:** administra productos, categorías, usuarios y pedidos desde el panel administrativo.
- **Seguridad:** el backend emite y valida JWT, aplica autorización por roles y protege las operaciones según el perfil.

La autorización se aplica en el backend. Ocultar una opción en la interfaz no reemplaza la validación de permisos del servidor.

## Pruebas

Frontend:

```bash
npm test
npm run build
```

Backend:

```powershell
.\mvnw.cmd test
```

Las pruebas de frontend se ejecutan con Karma en el navegador configurado. La integración y sus pasos de verificación se describen en `backend/PRUEBAS_INTEGRACION.md`.

## Documentación

- `documentacion/ERS_Mil_Sabores_EP3.md`: requisitos y alcance del sistema.
- `documentacion/Manual_Usuario_Mil_Sabores_EP3.md`: guía de uso para clientes, vendedores y administradores.
- `documentacion/Documentacion_APIs.md` y `documentacion/API_Mil_Sabores.yaml`: descripción de endpoints y contrato OpenAPI.
- `documentacion/Integracion_APIs_Mil_Sabores.md`: flujo de integración frontend, API y base de datos.
- `backend/PRUEBAS_INTEGRACION.md`: procedimiento y evidencias de integración.

## Alcance y limitaciones

El sistema registra y consulta pedidos para fines académicos. No procesa cobros bancarios reales ni integra un proveedor externo de despacho. Las cuentas, claves y secretos de desarrollo deben mantenerse fuera del control de versiones.
