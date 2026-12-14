# APIs e integración — Pastelería Mil Sabores

**Evaluación:** Parcial 3 — DSY1104 Desarrollo Fullstack II  
**Versión:** 3.0  
**Fecha de actualización:** 1 de diciembre de 2026

## 1. Objetivo

Describir la comunicación entre el frontend React, la API Spring Boot y MySQL, junto con los endpoints, las reglas de autorización y las verificaciones realizadas.

## 2. Arquitectura y flujo

1. El usuario interactúa con las páginas React.
2. El módulo frontend/src/services/api.js realiza solicitudes HTTP a http://localhost:8080/api/v1.
3. Spring Security aplica las reglas de autenticación/autorización; los controladores reciben la solicitud.
4. Las clases de servicio validan y ejecutan las reglas del negocio.
5. Los repositorios Spring Data JPA leen o escriben en MySQL.
6. La API devuelve JSON y el frontend actualiza la vista.

El frontend se ejecuta normalmente en http://localhost:5173. La configuración CORS del backend permite ese origen local.

## 3. Modelo de datos

| Entidad | Datos principales | Relación relevante |
|---|---|---|
| Categoria | id, label | Una categoría puede clasificar varios productos. |
| Producto | id, name, price, description, image, stock | Cada producto pertenece a una categoría. |
| Usuario | id, nombre, email, password hash, rol y datos de renovación | Un usuario puede asociarse a sus pedidos. |
| Pedido | código, datos del cliente, fecha, totales y estado | Se asocia con uno o más detalles. |
| DetallePedido | producto y cantidad, además de los valores guardados por el modelo | Pertenece a un pedido. |

Las entidades JPA y las relaciones declaradas en backend/src/main/java/mil_sabores/backend/model definen el esquema efectivo de la base de datos.

## 4. Endpoints REST

| Método | Ruta | Acceso esperado | Función |
|---|---|---|---|
| GET | /api/v1/productos | Público | Lista productos. |
| POST | /api/v1/productos | ADMIN | Crea un producto. |
| PUT | /api/v1/productos/{id} | ADMIN | Actualiza los datos del producto indicado. |
| DELETE | /api/v1/productos/{id} | ADMIN | Elimina el producto indicado. |
| GET | /api/v1/categorias | Público | Lista categorías. |
| POST | /api/v1/categorias | ADMIN | Crea una categoría. |
| PUT | /api/v1/categorias/{id} | ADMIN | Actualiza una categoría. |
| DELETE | /api/v1/categorias/{id} | ADMIN | Elimina una categoría. |
| POST | /api/v1/auth/registro | Público | Registra una cuenta con rol CLIENTE. |
| POST | /api/v1/auth/login | Público | Valida credenciales y emite token de acceso. |
| POST | /api/v1/auth/refresh | Cookie de renovación | Emite un nuevo token de acceso y rota el token de renovación. |
| POST | /api/v1/auth/logout | Cookie de renovación | Revoca la renovación y expira su cookie. |
| GET | /api/v1/auth/usuarios | ADMIN | Lista usuarios para gestión administrativa. |
| PATCH | /api/v1/auth/usuarios/{id}/rol | ADMIN | Actualiza el rol según las reglas del backend. |
| POST | /api/v1/pedidos | CLIENTE o ADMIN | Registra un pedido autenticado. |
| GET | /api/v1/pedidos | ADMIN o VENDEDOR | Lista pedidos para uso administrativo/operativo. |
| GET | /api/v1/pedidos/mis-pedidos | CLIENTE | Lista pedidos de la cuenta autenticada. |
| GET | /api/v1/pedidos/mis-pedidos/{codigo} | CLIENTE | Busca un pedido propio por código. |

Swagger UI se encuentra en http://localhost:8080/swagger-ui/index.html. Los permisos indicados deben leerse junto con las reglas actuales de SecurityConfig.

## 5. Autenticación, sesión y autorización

El inicio de sesión se realiza por POST /api/v1/auth/login. El backend verifica las credenciales, entrega un JWT de acceso tipo Bearer con sujeto, roles y vencimiento, y establece por separado una cookie de renovación. La cookie de renovación se rota al renovar la sesión; su valor se almacena en el servidor como hash y se revoca al cerrar sesión.

Para las peticiones protegidas, el frontend agrega Authorization: Bearer <token>. Spring Security valida el JWT y convierte los roles a autoridades. La interfaz aplica restricciones de navegación, mientras que la autorización efectiva se vuelve a exigir en el backend.

El código actual deja públicos los GET de productos y categorías. Las operaciones de escritura de esos recursos requieren rol ADMIN. Las consultas y acciones de pedidos tienen permisos separados por rol.

> No incluir en este documento contraseñas, DB_PASSWORD, JWT_SECRET, JWT de acceso ni cookies de renovación.

## 6. Integración del frontend

- CategoriesPage consulta productos y categorías y presenta búsqueda/filtros.
- AdminPage ejecuta operaciones CRUD de productos.
- AdminCategoriesPage administra categorías.
- AdminUserPage consulta cuentas y solicita cambios de rol.
- CheckoutPage envía los pedidos al backend.
- AdminOrdersPage y las páginas de pedidos presentan resultados de acuerdo con la sesión y el rol.

El servicio central maneja JSON, envía el token de acceso cuando existe una sesión y convierte respuestas de error HTTP en mensajes consumibles por la interfaz.

## 7. Pruebas y resultados registrados

### Pruebas de integración del backend

El informe backend/PRUEBAS_INTEGRACION.md registra cuatro pruebas de integración exitosas con MockMvc y contexto Spring Boot, usando H2 en memoria para aislarlas de MySQL. Incluyen:

- Sin autenticación, GET /api/v1/pedidos responde 401.
- Inicio de sesión de cliente y consulta del catálogo responden 200.
- Un cliente no puede crear productos; recibe 403.
- Renovación, rotación del token de renovación, logout y rechazo posterior de la sesión revocada.

El resultado documentado fue BUILD SUCCESS, cuatro pruebas ejecutadas y cero fallidas. No equivale a una prueba de carga ni reemplaza la prueba manual del flujo completo en la base MySQL.

### Verificaciones manuales disponibles

- Swagger mostró GET /api/v1/productos con respuesta 200 y una lista JSON.
- Se comprobó desde la interfaz la creación y eliminación de un producto con cambios en MySQL.
- Se verificó el inicio de sesión administrativo y la carga del catálogo desde el backend.
- Se verificó que el vendedor no pudiera entrar a /admin y pudiera consultar los apartados autorizados de productos y pedidos.

**Capturas pendientes:** insertar evidencia real y numerada de Swagger, catálogo, CRUD/MySQL, restricción de roles y flujo de pedidos. No dejar capturas con credenciales o tokens visibles.

## 8. Limitaciones conocidas

- Swagger UI documenta los endpoints; si no aparece el control Authorize, la interfaz no está preparada para adjuntar Bearer JWT manualmente. Una operación protegida ejecutada sin token puede responder 401; con identidad válida sin permiso puede responder 403.
- Las pruebas H2 verifican el contexto del backend en base aislada y no deben describirse como pruebas directas sobre la MySQL de desarrollo.
- Los pagos bancarios reales y servicios externos de despacho están fuera del alcance de esta aplicación académica.

## 9. Referencias de implementación

- Backend: controller, service, repository, model y security bajo backend/src/main/java/mil_sabores/backend.
- Frontend: frontend/src/services/api.js y frontend/src/pages.
- Pruebas backend: backend/src/test/java/mil_sabores/backend/IntegrationFlowTest.java.
- Informe de pruebas: backend/PRUEBAS_INTEGRACION.md.
