# GYMANAGER

![Banner de GYMANAGER](src/imagenes/BANNER_GYMANAGER.png)

GYMANAGER es una aplicación de escritorio para administrar las operaciones básicas de un gimnasio. Permite gestionar clientes y membresías, consultar su vigencia, registrar ventas de productos, visualizar ingresos y generar reportes en PDF.

## Funcionalidades

- Registro e inicio de sesión de usuarios.
- Alta, consulta, modificación y eliminación de clientes.
- Creación y asignación de membresías.
- Consulta del estado y los días restantes de cada membresía.
- Catálogo y venta de productos mediante pedidos.
- Resumen de ingresos diarios y mensuales.
- Exportación de reportes de ventas a PDF.
- Respaldo y restauración de la base de datos desde la interfaz.

## Tecnologías

- Java y Java Swing.
- Formularios de IntelliJ IDEA (`.form`).
- JDBC.
- PostgreSQL.
- Controlador JDBC PostgreSQL 42.7.7.

## Requisitos

- IntelliJ IDEA.
- JDK 17 o posterior. El proyecto está configurado actualmente con OpenJDK 26.
- PostgreSQL instalado y en ejecución.
- Controlador JDBC [`postgresql-42.7.7.jar`](https://jdbc.postgresql.org/download/).
- PostgreSQL 17 en Windows para utilizar el respaldo y la restauración sin modificar la ruta configurada.

## Instalación

1. Clona el repositorio y abre la carpeta en IntelliJ IDEA:

   ```bash
   git clone <URL_DEL_REPOSITORIO>
   cd Practica
   ```

2. Selecciona un JDK compatible en **File > Project Structure > Project SDK**.

3. Agrega el controlador de PostgreSQL al proyecto:

   - Abre **File > Project Structure > Libraries**.
   - Agrega el archivo `postgresql-42.7.7.jar`.
   - Asócialo al módulo `Practica`.

   La configuración incluida busca inicialmente el archivo en `~/Downloads/postgresql-42.7.7.jar`; si se encuentra en otra ubicación, actualiza la librería desde IntelliJ.

4. Crea la base de datos:

   ```sql
   CREATE DATABASE gym;
   ```

5. Conéctate a `gym` y crea las tablas base que no son generadas automáticamente por la aplicación:

   ```sql
   CREATE TABLE cliente (
       id SERIAL PRIMARY KEY,
       nombre VARCHAR(100) NOT NULL,
       apellido VARCHAR(100) NOT NULL,
       telefono VARCHAR(30),
       membresia VARCHAR(100),
       correo VARCHAR(160)
   );

   CREATE TABLE membresia (
       id_membresia SERIAL PRIMARY KEY,
       nombre VARCHAR(100) NOT NULL,
       duracion_dias INTEGER NOT NULL CHECK (duracion_dias > 0),
       precio NUMERIC(12, 2) NOT NULL CHECK (precio >= 0)
   );

   CREATE TABLE cliente_membresia (
       id_cliente_membresia SERIAL PRIMARY KEY,
       id_cliente INTEGER NOT NULL REFERENCES cliente(id),
       id_membresia INTEGER NOT NULL REFERENCES membresia(id_membresia),
       duracion_dias INTEGER NOT NULL,
       precio NUMERIC(12, 2) NOT NULL,
       fecha_inicio DATE NOT NULL,
       fecha_fin DATE NOT NULL
   );
   ```

   Las tablas de cuentas de usuario, productos, pedidos y detalle de pedidos se crean automáticamente al utilizar sus módulos correspondientes.

6. Configura la conexión en [`src/Controlador/Conexion.java`](src/Controlador/Conexion.java):

   ```java
   static final String HOST = "localhost";
   static final String PUERTO = "5432";
   static final String BASE_DATOS = "gym";
   static final String USUARIO = "postgres";
   static final String PASSWORD = "root";
   ```

7. Ejecuta la clase [`src/Principal.java`](src/Principal.java) desde IntelliJ IDEA.

8. En el primer inicio, selecciona la opción de registro para crear una cuenta. Las contraseñas se almacenan mediante PBKDF2 con salt; el proyecto no incluye credenciales de acceso predeterminadas.

## Respaldo y restauración

El módulo de clientes permite generar respaldos en formato personalizado de PostgreSQL y restaurarlos posteriormente. Internamente utiliza `pg_dump.exe` y `pg_restore.exe`.

La ruta configurada es:

```text
C:\Program Files\PostgreSQL\17\bin
```

Si utilizas otra versión o instalaste PostgreSQL en otra carpeta, modifica `CARPETA_POSTGRES` en [`src/Controlador/RespaldoBaseDatos.java`](src/Controlador/RespaldoBaseDatos.java).

> La restauración reemplaza los objetos existentes de la base de datos `gym`. Realiza un respaldo antes de restaurar otro archivo.

## Estructura del proyecto

```text
Practica/
├── src/
│   ├── Controlador/   # Conexión, operaciones CRUD, reportes y respaldos
│   ├── Modelo/        # Entidades utilizadas por la aplicación
│   ├── Vista/         # Ventanas y formularios Swing
│   ├── imagenes/      # Recursos gráficos
│   └── Principal.java # Punto de entrada
└── Practica.iml          # Configuración del módulo de IntelliJ IDEA
```

## Consideraciones de seguridad

La configuración actual conserva las credenciales de PostgreSQL directamente en el código para facilitar la ejecución local. Antes de desplegar o compartir una versión de producción, utiliza variables de entorno o un archivo de configuración excluido de Git y asigna a la aplicación un usuario de base de datos con permisos limitados.

