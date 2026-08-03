# Manual de usuario de GYMANAGER

![Banner de GYMANAGER](src/imagenes/BANNER_GYMANAGER.png)

## 1. Introducción

GYMANAGER es una aplicación de escritorio para apoyar la administración cotidiana de un gimnasio. Desde una sola interfaz permite registrar clientes, administrar sus membresías, consultar vigencias, vender productos, revisar ingresos y generar reportes.

Este manual está dirigido al personal que utiliza el sistema. La instalación, la configuración de la base de datos y otros temas técnicos se encuentran en el [README](README.md).

## 2. Acceso al sistema

### Crear la primera cuenta

Si todavía no existe una cuenta:

1. En la pantalla de acceso, presione **Crear una cuenta**.
2. Capture el nombre, apellido y correo del usuario que administrará el sistema.
3. Escriba una contraseña de al menos 6 caracteres.
4. Presione **REGISTRAR**.
5. Cuando aparezca la confirmación, inicie sesión con el nombre y la contraseña registrados.

Todos los campos son obligatorios y el correo debe tener un formato válido.

### Iniciar sesión

1. Escriba el **Nombre** de la cuenta.
2. Escriba la **Contraseña**.
3. Presione **INGRESAR**.

Si los datos no coinciden, el sistema mostrará un aviso y permitirá intentarlo nuevamente.

### Cerrar sesión

Desde la pantalla **Inicio**, presione **Cerrar sesión**. El sistema regresará a la pantalla de acceso.

## 3. Menú principal

El menú lateral permite abrir los módulos del sistema:

| Opción | Función |
| --- | --- |
| **Inicio** | Regresa a la pantalla principal. |
| **Registro clientes** | Registra, consulta, modifica y elimina clientes. |
| **Membresías** | Asigna y administra membresías con duración, precio y vigencia. |
| **Asistencias** | Consulta clientes, membresías, días restantes y estado de vigencia. |
| **Ventas** | Administra el catálogo y registra ventas de productos. |
| **Reportes** | Consulta ingresos diarios o mensuales y genera un PDF. |
| **Ayuda** | Muestra respuestas breves a preguntas frecuentes. |

## 4. Registro de clientes

### Registrar un cliente

1. Abra **Registro clientes**.
2. Capture **Nombre**, **Apellido**, **Teléfono** y **Correo**.
3. Seleccione la opción de **Membresía**.
4. Presione **Registrar**.
5. Verifique que el nuevo cliente aparezca en la tabla.

Considere las siguientes reglas:

- Todos los campos son obligatorios.
- El nombre y el apellido solo admiten letras y espacios.
- El teléfono solo admite números.
- El correo debe incluir `@` y un punto.

> La opción elegida en esta pantalla queda como dato general del cliente. Para establecer precio, fecha de inicio, fecha de vencimiento y vigencia, realice también la asignación desde **Membresías**.

### Modificar un cliente

1. Seleccione al cliente en la tabla.
2. Sus datos aparecerán en los campos del formulario.
3. Realice los cambios necesarios.
4. Presione **Modificar**.
5. Espere el mensaje **Cliente modificado correctamente**.

### Eliminar un cliente

1. Seleccione al cliente en la tabla.
2. Presione **Eliminar**.
3. Revise el nombre mostrado en la confirmación.
4. Presione **Sí** únicamente si desea continuar.

> Al eliminar un cliente también se eliminan todas sus membresías asignadas. Esta acción debe realizarse con cuidado.

## 5. Administración de membresías

### Asignar una membresía

Antes de comenzar, el cliente debe existir en **Registro clientes**.

1. Abra **Membresías**.
2. Seleccione al **Cliente**.
3. Elija el tipo de **Membresía**:
   - **Día:** 1 día.
   - **Mes:** 30 días.
   - **Año:** 365 días.
4. Compruebe la duración mostrada automáticamente.
5. Capture el **Precio**, por ejemplo `350` o `350.50`.
6. Presione **Asignar**.

La fecha de inicio será la fecha actual y el sistema calculará la fecha final. La tabla mostrará también los días restantes y uno de estos estados:

- **Activa:** la fecha de vencimiento no ha pasado.
- **Vencida:** la fecha de vencimiento ya pasó; los días restantes se muestran como cero.

### Modificar una membresía asignada

1. Seleccione una asignación en la tabla.
2. Revise los datos que aparecen en el formulario.
3. Cambie el cliente, tipo o precio según corresponda.
4. Presione **Modificar**.

Al modificarla se conserva la fecha de inicio original y se vuelve a calcular la fecha final según la duración seleccionada.

### Eliminar una membresía asignada

1. Seleccione la asignación en la tabla.
2. Presione **Eliminar**.
3. Compruebe que aparezca el mensaje de eliminación correcta.

Esta operación elimina la asignación seleccionada, no el registro del cliente.

## 6. Consulta de vigencias

La pantalla **Asistencias** funciona actualmente como una consulta de membresías; no registra la hora de entrada ni un historial de visitas.

1. Abra **Asistencias**.
2. Consulte la tabla completa o escriba un ID o nombre en **Buscar por ID o nombre**.
3. Presione **Buscar**.
4. Revise la membresía, fechas, días restantes y estado del cliente.
5. Presione **Limpiar** para quitar el filtro y volver a mostrar todos los registros.

## 7. Ventas de productos

### Agregar un producto al catálogo

1. Abra **Ventas**.
2. Presione **Agregar producto al catálogo**.
3. Capture el nombre, una breve descripción y un precio mayor que cero.
4. Confirme el formulario.
5. Anote el ID asignado al producto si lo utilizará para ventas rápidas.

### Editar un producto

1. Seleccione el producto en la tabla del catálogo.
2. Presione **Editar seleccionado**.
3. Modifique el nombre, la descripción o el precio.
4. Confirme los cambios.

Si el producto ya estaba agregado al pedido actual, será retirado del pedido al editarlo y deberá agregarse nuevamente.

### Preparar un pedido

Puede agregar productos de dos formas:

- Escriba el ID en **Catálogo - Agregar por ID** y presione **Agregar**.
- Seleccione una fila del catálogo y presione **Agregar seleccionado**.

Cada vez que agregue el mismo producto aumentará su cantidad en una unidad. El total del pedido se actualizará automáticamente.

Para corregir el pedido:

- Seleccione una línea y presione **Quitar unidad** para disminuir su cantidad. Si solo queda una unidad, el producto será retirado.
- Presione **Cancelar pedido** para vaciar todo el pedido, y confirme la operación.

### Finalizar una venta

1. Compruebe los productos, cantidades, subtotales y total.
2. Presione **Terminar pedido**.
3. Revise el total mostrado en la confirmación.
4. Presione **Sí** para registrar la venta.

El sistema mostrará el número del pedido y el importe registrado como ingreso. Si cierra o cambia de pantalla antes de finalizar, compruebe nuevamente el contenido del pedido.

## 8. Ingresos y reportes

1. Abra **Reportes**.
2. Presione **Ingresos del día** para consultar los movimientos de la fecha actual.
3. Presione **Ingresos del mes** para consultar los movimientos del mes actual.
4. Revise la tabla y el **Total de ingresos** mostrado en la parte inferior.

Los ingresos pueden provenir de membresías y ventas de productos.

### Descargar el reporte mensual en PDF

1. En **Reportes**, presione **Descargar reporte PDF**.
2. Elija la carpeta y el nombre del archivo.
3. Presione **Guardar**.
4. Si el archivo ya existe, confirme si desea reemplazarlo.
5. Espere el mensaje que indica la ruta donde se guardó el reporte.

El PDF corresponde al mes actual, aunque antes se haya consultado la vista diaria.

## 9. Respaldo y restauración

Las opciones **Respaldar BD** y **Restaurar BD** se encuentran en **Registro clientes**. Se recomienda que estas operaciones las realice únicamente una persona autorizada.

### Crear un respaldo

1. Presione **Respaldar BD**.
2. Elija una carpeta segura y un nombre para el archivo `.backup`.
3. Presione **Guardar**.
4. Si el archivo ya existe, decida si desea reemplazarlo.
5. No cierre el sistema mientras aparezca **Creando respaldo...**.
6. Conserve el archivo en una ubicación segura, preferentemente también en una unidad externa.

### Restaurar un respaldo

1. Antes de restaurar, cree un respaldo de los datos actuales.
2. Presione **Restaurar BD**.
3. Seleccione el archivo `.backup` correcto.
4. Lea la advertencia y confirme solo si está seguro.
5. No cierre el sistema mientras aparezca **Restaurando base de datos...**.
6. Al terminar, revise los clientes, las membresías y las ventas.

> La restauración reemplaza los datos actuales por los contenidos en el respaldo seleccionado. No se debe interrumpir el proceso.

## 10. Recomendaciones de uso

- Verifique siempre el cliente seleccionado antes de modificarlo o eliminarlo.
- Capture los precios sin símbolos de moneda; use valores como `350` o `350.50`.
- Finalice el pedido para que la venta quede registrada como ingreso.
- Genere respaldos periódicos y antes de hacer cambios importantes.
- No comparta la contraseña de acceso.
- Cierre la sesión al terminar, especialmente en equipos compartidos.

## 11. Solución de problemas comunes

| Situación | Qué hacer |
| --- | --- |
| No puede iniciar sesión | Revise el nombre y la contraseña. La cuenta se crea con el nombre, no con el correo. |
| No aparece un cliente en Membresías | Regístrelo primero en **Registro clientes** y vuelva a abrir **Membresías**. |
| No se acepta el teléfono | Escriba únicamente números, sin espacios, guiones ni paréntesis. |
| No se acepta el precio | Use un número mayor que cero, con punto para los decimales y máximo dos cifras decimales. |
| No puede modificar o eliminar | Primero seleccione una fila de la tabla correspondiente. |
| Un producto no se agrega al pedido | Verifique que exista y que tenga un precio válido mayor que cero. |
| El reporte aparece vacío | Confirme que existan ingresos registrados durante el mes actual. |
| Falla el respaldo o la restauración | Informe al responsable técnico y conserve el mensaje de error mostrado por el sistema. |

## 12. Flujo recomendado de trabajo

Para una operación cotidiana ordenada:

1. Inicie sesión.
2. Registre a los clientes nuevos.
3. Asigne o renueve sus membresías.
4. Consulte su vigencia cuando sea necesario.
5. Registre las ventas de productos y finalice cada pedido.
6. Revise los ingresos del día al cierre.
7. Genere respaldos con la periodicidad definida por el gimnasio.
8. Cierre la sesión.
