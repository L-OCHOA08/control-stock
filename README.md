# Control de Stock

Aplicación inicial de gestión de inventario desarrollada con Java 21, Spring Boot 3, Spring Security, Spring Data JPA, Thymeleaf y MySQL.

## Requisitos

- JDK 21
- Maven 3.9 o superior
- MySQL 8 o superior

## Base de datos

La aplicación utiliza por defecto la base `control_stock`. Puede crearla automáticamente si el usuario de MySQL tiene permisos:

```sql
CREATE DATABASE control_stock CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## Variables de entorno

Configurar antes de iniciar la aplicación:

- `DB_URL` (opcional; por defecto `jdbc:mysql://localhost:3306/control_stock?createDatabaseIfNotExist=true&serverTimezone=UTC`)
- `DB_USERNAME` (por defecto `root`)
- `DB_PASSWORD`
- `APP_ADMIN_NAME` (opcional)
- `APP_ADMIN_EMAIL` (obligatoria)
- `APP_ADMIN_PASSWORD` (obligatoria, mínimo 12 caracteres)

No guardar contraseñas reales en `application.properties` ni subirlas al repositorio.

Ejemplo en Windows PowerShell:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="TU_PASSWORD_MYSQL"
$env:APP_ADMIN_EMAIL="admin@tuempresa.com"
$env:APP_ADMIN_PASSWORD="CAMBIAR-POR-UNA-CLAVE-LARGA"
mvn spring-boot:run
```

Abrir `http://localhost:8080/login`.

## Funcionalidades incluidas

### Autenticación
- Inicio de sesión con Spring Security.
- Contraseña almacenada con BCrypt.
- Creación del administrador inicial si el email todavía no existe.
- Roles iniciales: ADMINISTRADOR, ENCARGADO_DEPOSITO, VENDEDOR y COMPRAS.

### Productos
- Listado de productos activos.
- Búsqueda por SKU, descripción o código de barras.
- Alta de productos.
- Edición de productos.
- Validación de SKU y código de barras únicos.
- Validación de campos obligatorios y valores monetarios no negativos.
- Asociación opcional con categoría y proveedor.
- Desactivación lógica (no elimina físicamente el registro).

**Importante:** el formulario permite seleccionar categorías y proveedores que ya existan. La administración de categorías y proveedores desde la interfaz se implementará en un módulo posterior.

### Inventario
- Entidades JPA para depósitos, existencias, movimientos y transferencias.
- Servicio transaccional inicial para registrar movimientos de stock.
- La pantalla de inventario, compras, ventas y recepción de transferencias todavía no está implementada.

## Arquitectura

El proyecto utiliza un monolito modular organizado en capas:

- `controller`: recibe solicitudes HTTP y devuelve vistas.
- `service`: contiene las reglas del negocio.
- `repository`: acceso a datos mediante Spring Data JPA.
- `model`: entidades persistentes.
- `dto`: objetos utilizados para transportar datos de formularios.
- `config`: configuración de seguridad e inicialización.

## Consideraciones antes de producción

- `spring.jpa.hibernate.ddl-auto=update` está configurado para desarrollo inicial. Antes de producción incorporar migraciones con Flyway.
- Revisar permisos por rol en cada módulo.
- Incorporar pruebas automatizadas de servicios y controladores.
- Revisar concurrencia y trazabilidad en las operaciones de inventario.
- Configurar secretos mediante variables de entorno o un gestor de secretos.
