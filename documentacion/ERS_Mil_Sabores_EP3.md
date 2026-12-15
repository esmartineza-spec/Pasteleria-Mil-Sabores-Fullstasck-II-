# ERS — Pastelería Mil Sabores

**Especificación de Requisitos del Software**  
**Evaluación:** Parcial 3 — DSY1104 Desarrollo Fullstack II  
**Versión:** 3.0  
**Fecha:** 14 de diciembre de 2026  
**Responsable:** desarrollo individual del proyecto

## 1. Introducción

### 1.1 Propósito

Este documento especifica los requisitos funcionales y de calidad de la versión integrada de Pastelería Mil Sabores. Sirve como referencia para el desarrollo, las pruebas y la revisión académica del sistema.

### 1.2 Alcance

La solución es una aplicación web de comercio para una pastelería. El frontend está construido con React y consume una API REST desarrollada con Spring Boot. La API persiste productos, categorías, usuarios y pedidos en MySQL. El sistema incluye catálogo, carrito, flujo de compra, consulta de pedidos, administración y control de acceso por roles.

El registro de pedidos no representa un cobro bancario real. No se integra una pasarela de pago ni un servicio externo de despacho.

### 1.3 Convenciones

- Cliente: persona que explora el catálogo, realiza pedidos y consulta sus pedidos.
- Vendedor: usuario autorizado para consultar productos y pedidos, incluidos sus detalles, sin acceso a las funciones administrativas restringidas.
- Administrador: usuario autorizado para gestionar productos, categorías y roles, además de consultar la información administrativa.
- JWT: token firmado utilizado para autenticar solicitudes protegidas.
- API REST: interfaz HTTP versionada bajo /api/v1.

## 2. Descripción general

### 2.1 Contexto del sistema

El navegador ejecuta el frontend React. Este realiza solicitudes HTTP al backend Spring Boot. Los controladores reciben las solicitudes, los servicios aplican reglas del negocio y los repositorios acceden a MySQL mediante JPA. Spring Security valida los tokens y las autorizaciones por rol.

### 2.2 Usuarios y permisos

| Rol | Capacidades principales |
|---|---|
| Cliente | Consultar catálogo, ver detalles, administrar su carrito, confirmar pedidos y consultar su historial. |
| Vendedor | Consultar productos y pedidos y abrir sus detalles. No accede a las vistas administrativas de productos, categorías o usuarios. |
| Administrador | Gestionar productos y categorías, administrar roles y consultar pedidos e información administrativa. |

## 3. Requisitos funcionales

| ID | Requisito | Criterio de aceptación |
|---|---|---|
| RF-01 | El sistema permitirá consultar productos y categorías. | El catálogo presenta los datos devueltos por la API y permite búsqueda y filtrado. |
| RF-02 | El sistema permitirá consultar el detalle de un producto. | La vista muestra la información correspondiente al identificador elegido. |
| RF-03 | El cliente podrá administrar el carrito. | Se pueden agregar productos, cambiar cantidades y retirar productos. |
| RF-04 | El cliente podrá enviar un pedido. | El backend valida la solicitud, registra el pedido y descuenta el stock según las reglas implementadas. |
| RF-05 | El cliente podrá consultar sus pedidos. | La API devuelve únicamente el historial asociado a la cuenta autenticada. |
| RF-06 | El administrador podrá gestionar productos. | Puede consultar, crear, actualizar y eliminar productos mediante la API. |
| RF-07 | El administrador podrá gestionar categorías. | Puede consultar, crear, actualizar y eliminar categorías mediante la API. |
| RF-08 | El usuario podrá registrarse e iniciar sesión. | El registro asigna rol CLIENTE; el inicio de sesión valida las credenciales y emite un token de acceso. |
| RF-09 | El sistema permitirá renovar y cerrar una sesión. | La renovación rota el token de renovación; el cierre invalida la sesión de renovación. |
| RF-10 | El administrador podrá asignar el rol vendedor a una cuenta cliente. | El cambio queda persistido y las autorizaciones posteriores consideran el rol actualizado. |
| RF-11 | El administrador y el vendedor podrán consultar pedidos según sus permisos. | La API entrega las vistas de pedidos autorizadas para cada rol. |
| RF-12 | La interfaz restringirá las vistas según el rol. | Las rutas administrativas no quedan disponibles para clientes ni vendedores sin permiso. |

## 4. Reglas del negocio

- El código del producto debe ser único.
- El nombre del producto requiere al menos tres caracteres.
- El precio debe ser mayor que cero.
- La descripción requiere al menos cinco caracteres.
- El stock no puede ser negativo.
- Un producto debe referenciar una categoría existente.
- Una cuenta creada mediante registro recibe el rol CLIENTE.
- Las operaciones administrativas se autorizan en el backend, además de las restricciones visuales del frontend.
- El pedido debe validarse con el stock disponible antes de completar la operación.
- Los descuentos se calculan según las reglas implementadas en el sistema; no se acumulan beneficios cuando la regla selecciona solo el mejor descuento.

## 5. Requisitos no funcionales

- RNF-01 Seguridad: las contraseñas se guardan como hash; las rutas protegidas requieren autenticación y autorización.
- RNF-02 Integridad: las relaciones entre productos, categorías, pedidos y usuarios deben persistirse mediante la base de datos relacional.
- RNF-03 Interoperabilidad: el frontend y el backend se comunican mediante HTTP y datos JSON.
- RNF-04 Usabilidad: la interfaz debe comunicar el resultado de las acciones y los errores de validación al usuario.
- RNF-05 Mantenibilidad: las responsabilidades se separan entre componentes/páginas, servicios, controladores, lógica de servicio, repositorios y modelos.

## 6. Modelo de información

- Producto: identificador, nombre, precio, descripción, imagen, stock y relación con una categoría.
- Categoría: identificador y etiqueta; puede asociarse a varios productos.
- Usuario: identificador, nombre, correo, hash de contraseña, rol y datos de renovación de sesión.
- Pedido: código, datos del cliente, fecha, totales y estado, de acuerdo con el modelo implementado.
- Detalle de pedido: relaciona cada pedido con sus productos y cantidades.

Las relaciones y restricciones definitivas están definidas por las entidades JPA y el esquema MySQL del backend.

## 7. Interfaces externas

- Interfaz de usuario: aplicación web React accesible desde un navegador moderno.
- Interfaz de API: endpoints REST versionados bajo /api/v1; la documentación interactiva se publica mediante Swagger UI.
- Base de datos: MySQL mediante Spring Data JPA.
- Autenticación: JWT tipo Bearer para las solicitudes protegidas; token de renovación mediante cookie.

## 8. Supuestos y límites

- El entorno de evaluación dispone de MySQL, Java y Node.js/npm.
- La configuración local requiere las variables de entorno correspondientes; los secretos no forman parte de este documento ni deben publicarse en el repositorio.
- El proyecto es una implementación académica local; disponibilidad, rendimiento de producción, cobros reales y despacho externo quedan fuera de alcance.

## 9. Verificación

Los requisitos se verifican mediante pruebas unitarias del frontend, pruebas de integración del backend y comprobaciones manuales de los flujos y roles. El informe de pruebas debe registrar la fecha, herramienta, escenarios y resultado de la ejecución efectivamente realizada.
## 10. Trazabilidad de la evaluación

| Área | Requisitos relacionados | Evidencia de verificación |
| --- | --- | --- |
| Persistencia y reglas de negocio | RF-01 a RF-07 | Entidades, servicios, repositorios y datos almacenados en MySQL. |
| API REST y documentación | RF-01, RF-06, RF-07, RF-11 | Controladores REST, Swagger UI y especificación OpenAPI. |
| Integración frontend-backend | RF-01 a RF-05 | Cliente API del frontend, operaciones CRUD y flujo de pedido. |
| Seguridad y roles | RF-08 a RF-12; RNF-01 | AuthController, SecurityConfig, JWT y pruebas de acceso por rol. |
| Calidad y validación | RNF-02 a RNF-05 | Pruebas automatizadas del frontend/backend y comprobaciones manuales documentadas. |

## 11. Documentos relacionados

- [Manual de usuario](Manual_Usuario_Mil_Sabores_EP3.md): tareas para clientes, vendedores y administradores; incorpora evidencias visuales.
- [Documentación de APIs](Documentacion_APIs.md): rutas, autenticación, solicitudes y códigos de respuesta.
- [Integración de APIs](Integracion_APIs_Mil_Sabores.md): arquitectura y recorridos de datos entre React, Spring Boot y MySQL.
- [Especificación OpenAPI](API_Mil_Sabores.yaml): contrato para consulta/importación en herramientas compatibles.

Los nombres de rutas, respuestas y permisos deben mantenerse alineados con Swagger generado por el backend de la versión entregada.
