# JProvider - Sistema de Gestión de Proveedores

## Integrante
*   **Nombre:** José Pablo Ríos Brenes

## Descripción del Proyecto
JProvider es una aplicación móvil cuyo propósito es gestionar proveedores y hacer solicitudes de órdenes de compra.
Se centra en guardar la información de contacto y la ubicación de las distintas marcas y empresas proveedoras de inventario.
Para facilitar la identificación rápida en los pedidos diarios, cada proveedor se registra con una foto de su marca o logotipo,
tomada con la cámara o escogida de la galería, y su dirección se puede ver en un mapa.

Además, la aplicación permite enviar solicitudes de pedido a cada proveedor, con fecha de entrega y archivo adjunto,
y darles seguimiento según su estado (pendiente, recibido o cancelado), para tomar decisiones rápidas de reabastecimiento.

## Usuario de prueba
Para entrar a la aplicación se puede usar este usuario, que ya viene guardado en la base de datos:
*   **Usuario:** Pablo145
*   **Contraseña:** 112233

## Video demostrativo
[Ver video de la demo](https://youtu.be/4mzt68ZBxR8)

## Funcionalidades completadas
*   **Inicio de sesión:** revisa que el usuario y la contraseña estén en la base de datos. Si están mal, muestra un mensaje de error.
*   **Base de datos:** toda la información se guarda en el celular usando Room, así que no se pierde al cerrar la app.
*   **Lista de proveedores:** se muestran en tarjetas con su foto, nombre y correo.
*   **Buscar proveedor:** mientras se escribe el nombre, la lista se va filtrando sola.
*   **Agregar proveedor:** el ID se pone solo con el siguiente número y no se puede cambiar.
*   **Editar proveedor:** desde el botón Edit se abren sus datos para cambiarlos. Antes de guardar pregunta si está seguro.
*   **Eliminar proveedor:** pide confirmación antes de borrarlo.
*   **Ubicación del proveedor:** desde la pantalla del proveedor, un botón con un mapa abre la dirección en un mapa.
*   **Foto del proveedor:** se puede tomar con la cámara o escoger de la galería, y se muestra en su tarjeta.
*   **Enviar solicitud de pedido:**
    *   muestra los datos del proveedor (solo para ver);
    *   permite escoger la fecha de entrega con un calendario;
    *   permite adjuntar un archivo (PDF o imagen) desde el celular.
*   **Pedidos:** se pueden ver en una pantalla aparte, separados en Pendientes, Recibidos y Cancelados.
    *   Un pedido pendiente se puede marcar como recibido o cancelar, y siempre pide confirmación.
    *   En la lista de proveedores, un botón muestra cuántos pedidos pendientes hay.
*   **Idiomas:** la app está en inglés y en español.

## Funcionalidades pendientes
*   **Crear cuenta:** el botón existe pero todavía no registra usuarios nuevos.
*   **Recuperar contraseña:** el texto "¿Olvidaste tu contraseña?" todavía no hace nada.
*   **Escoger la ubicación en el mapa:** poder marcar el punto exacto en el mapa y guardarlo en la app.
*   **Enviar la solicitud por correo:** ahorita el pedido solo se guarda en la app, no le llega al proveedor.
*   **Abrir el archivo adjunto:** desde la lista de pedidos todavía no se puede abrir el PDF.
*   **Editar un pedido:** una vez enviado, el pedido no se puede modificar.


## Diseño de la Interfaz (Prototipo)
<p align="center">
  <img src="app/images/Login.png" width="22%" alt="Iniciar Sesión" />
  <img src="app/images/Proveedor.png" width="22%" alt="Lista de Proveedores" />
  <img src="app/images/AgregaProveedor.png" width="22%" alt="Agregar Proveedor" />
  <img src="app/images/Solicitud.png" width="22%" alt="Enviar Solicitud" />
</p>
