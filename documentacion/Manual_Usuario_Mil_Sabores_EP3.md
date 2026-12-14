# Manual de Usuario — Pastelería Mil Sabores

**Versión:** 1.0 — Evaluación Parcial 3  
**Fecha:** 1 de diciembre de 2026  
**Estado:** borrador pendiente de incorporar capturas reales del sistema

> Antes de entregar: reemplazar cada espacio de evidencia por una captura tomada de la aplicación final. No incluir contraseñas, tokens, variables secretas ni datos personales reales.

## 1. Introducción

### Propósito
Este manual guía a clientes, vendedores y administradores en el uso de la tienda web Pastelería Mil Sabores.

### Descripción del sistema
La aplicación permite explorar productos, registrarse e iniciar sesión, administrar un carrito, enviar pedidos y consultar información según el rol. El personal autorizado dispone de vistas para consultar pedidos y gestionar productos, categorías o usuarios según sus permisos.

### Requisitos
- Navegador moderno con JavaScript habilitado.
- MySQL iniciado y base de datos configurada.
- Backend Spring Boot ejecutándose en el puerto 8080.
- Frontend React/Vite ejecutándose en el puerto 5173.
- Las variables de entorno del backend configuradas localmente. No publicar sus valores.

## 2. Inicio de la aplicación

1. Iniciar el servicio MySQL.
2. Abrir el proyecto backend en IntelliJ y ejecutar BackendApplication.
3. Confirmar en la consola que el backend inició y se conectó a MySQL.
4. Desde la carpeta frontend, ejecutar npm install la primera vez y luego npm run dev.
5. Abrir en el navegador la dirección local que informa Vite, normalmente http://localhost:5173.

**Evidencia 1 — Aplicación iniciada**  

**Nota:** mostrar la dirección local y la página cargada.

## 3. Registro e inicio de sesión

1. Seleccionar «Registrarse» para crear una cuenta cliente.
2. Completar nombre, correo y contraseña según las validaciones de la pantalla.
3. Para entrar con una cuenta existente, seleccionar «Iniciar sesión» e ingresar correo y contraseña.
4. Al cerrar sesión, seleccionar «Cerrar sesión»; la aplicación devuelve al inicio de sesión.

**Evidencia 2 — Registro o inicio de sesión**  
[Insertar captura real del formulario; ocultar datos personales y contraseña.]  
**Nota:** indicar si se muestra la validación o el ingreso exitoso.

## 4. Funciones del cliente

### Explorar y buscar productos
1. Abrir «Categorías» o el catálogo.
2. Usar el campo de búsqueda o seleccionar una categoría.
3. Abrir una tarjeta para consultar el detalle del producto.

**Evidencia 3 — Catálogo y filtros**  
[Insertar captura real del catálogo.]  
**Nota:** señalar búsqueda, filtros y productos disponibles.

### Carrito y pedido
1. En un producto disponible, seleccionar «Agregar al carrito».
2. Abrir «Carrito» para revisar productos, cantidades y totales.
3. Continuar a «Checkout» y completar los datos requeridos.
4. Confirmar el pedido y revisar la pantalla de resultado.
5. Consultar el historial o detalle de pedidos desde la opción disponible para la cuenta.

**Evidencia 4 — Carrito**  
[Insertar captura real del carrito con datos de demostración.]  
**Nota:** explicar cantidad y subtotal.

**Evidencia 5 — Checkout y resultado**  
[Insertar capturas reales del formulario y confirmación.]  
**Nota:** ocultar datos personales; aclarar que el sistema registra el pedido y no procesa un pago bancario real.

## 5. Funciones del vendedor

1. Iniciar sesión con una cuenta de rol VENDEDOR.
2. Consultar productos y pedidos y abrir sus detalles.
3. Confirmar que las vistas administrativas restringidas, como la gestión de productos, categorías y usuarios, no estén disponibles para este rol.

**Evidencia 6 — Vista de vendedor**  
[Insertar captura real de productos o pedidos en sesión de vendedor.]  
**Nota:** describir las acciones disponibles y las restricciones comprobadas.

## 6. Funciones del administrador

### Gestionar productos
1. Iniciar sesión con una cuenta de rol ADMIN.
2. Abrir la vista de administración de productos.
3. Consultar la lista o crear, editar y eliminar un producto según las opciones de la interfaz.
4. Verificar el resultado en la lista y, cuando corresponda, en MySQL.

**Evidencia 7 — Administración de productos**  
[Insertar captura real del listado y formulario.]  
**Nota:** señalar las validaciones de nombre, precio, descripción, categoría y stock.

### Consultar pedidos y gestionar usuarios/categorías
Usar las opciones administrativas para consultar pedidos y, si corresponde, administrar categorías y asignar el rol vendedor a una cuenta cliente.

**Evidencia 8 — Pedidos y administración de usuarios**  
[Insertar capturas reales de esas pantallas.]  
**Nota:** no mostrar contraseñas, tokens ni datos personales innecesarios.

## 7. Ayuda y resolución básica

- Si el catálogo no carga, confirmar que MySQL y el backend estén iniciados.
- Si aparece «Failed to fetch», revisar que el backend responda en el puerto 8080 y que el frontend use el puerto 5173.
- Si aparece 401, iniciar sesión o renovar la sesión.
- Si aparece 403, la cuenta no tiene permiso para esa operación.
- Si una operación informa validación, revisar los campos requeridos y corregirlos.

## 8. Cuidado de datos

Usar cuentas y productos de demostración. No compartir credenciales, JWT, tokens de renovación ni secretos de configuración. Para una entrega académica, ocultar correos y teléfonos personales en las capturas.

## Lista antes de entregar

- [ ] Reemplazar los ocho espacios de evidencia con capturas reales numeradas y legibles.
- [ ] Verificar el texto contra la versión final de la aplicación.
- [ ] Eliminar esta lista de trabajo si no se desea incluirla en la versión final.
- [ ] Exportar o guardar en el formato solicitado por el curso.
