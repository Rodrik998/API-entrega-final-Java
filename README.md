# E-Commerce Demo | Talento Tech

Proyecto final desarrollado para el curso **Java de Talento Tech**.

Consiste en una aplicación de comercio electrónico que permite consultar productos, gestionar un carrito de compras y registrar pedidos. Está compuesto por un backend desarrollado con Spring Boot y un frontend web integrado mediante una API REST.

## Tecnologías utilizadas

### Backend
- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- API REST

### Frontend
- HTML5
- CSS3
- JavaScript
- Bootstrap
- LocalStorage

## Estructura del proyecto

```text
API-entrega-final-Java/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/talentotech/api_entregafinal/
│       │       ├── config/
│       │       ├── controller/
│       │       ├── dto/
│       │       ├── model/
│       │       ├── repository/
│       │       └── service/
│       │
│       └── resources/
│
├── frontend/
│   ├── css/
│   ├── js/
│   ├── index.html
│   └── README.md
│
├── pom.xml
└── README.md
```

## Funcionalidades

### Gestión de productos
- Listar productos.
- Consultar productos por ID.
- Crear, modificar y eliminar productos.
- Buscar productos por nombre.
- Consultar productos con stock bajo.

### Gestión de pedidos
- Crear pedidos asociados a un usuario.
- Consultar pedidos y sus detalles.
- Validar disponibilidad de stock.
- Confirmar pedidos y actualizar el stock.
- Cancelar pedidos pendientes.
- Gestionar los estados del pedido: PENDIENTE, CONFIRMADO, ENVIADO, ENTREGADO y CANCELADO.

### Frontend
- Visualización del catálogo de productos.
- Carrito de compras.
- Modificación de cantidades.
- Cálculo de subtotales y total.
- Eliminación de productos del carrito.
- Registro de pedidos mediante la API REST.

## Requisitos para ejecutar el proyecto

- Java 17.
- MySQL.
- Visual Studio Code u otro editor.
- Navegador web.
- Live Server (extensión de Visual Studio Code, para ejecutar el frontend).

## Configuración de la base de datos

1. Crear una base de datos MySQL llamada `ecommerce`.
2. Configurar las credenciales de conexión en `src/main/resources/application.properties`.

Ejemplo de configuración:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce
spring.datasource.username=root
spring.datasource.password=TU_CONTRASEÑA
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

**Importante:** reemplazar `TU_CONTRASEÑA` por la contraseña local de MySQL. Este archivo contiene configuración local y no debe publicarse en GitHub.

## Cómo ejecutar el backend

Desde una terminal, ubicarse en la carpeta raíz del backend (donde se encuentra `pom.xml`) y ejecutar:

```bash
./mvnw spring-boot:run
```

En Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

La API estará disponible en:

`http://localhost:8080`

## Cómo ejecutar el frontend

1. Abrir la carpeta `frontend` con Visual Studio Code.
2. Abrir el archivo `index.html`.
3. Ejecutarlo utilizando la extensión Live Server.
4. La página se abrirá normalmente en `http://127.0.0.1:5500`.

El frontend consume la API REST del backend, por lo que este debe estar iniciado para que se carguen los productos y se puedan registrar pedidos.

## Endpoints principales

### Productos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/productos` | Listar productos |
| GET | `/api/productos/{id}` | Buscar producto |
| POST | `/api/productos` | Crear producto |
| PUT | `/api/productos/{id}` | Modificar producto |
| DELETE | `/api/productos/{id}` | Eliminar producto |
| GET | `/api/productos/stock-bajo` | Consultar stock bajo |
| GET | `/api/productos/buscar` | Buscar por nombre |

### Pedidos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/pedidos` | Listar pedidos |
| GET | `/api/pedidos/{id}` | Consultar pedido |
| POST | `/api/pedidos` | Crear pedido |
| PUT | `/api/pedidos/{id}/confirmar` | Confirmar pedido |
| PUT | `/api/pedidos/{id}/cancelar` | Cancelar pedido |
| PUT | `/api/pedidos/{id}/enviar` | Enviar pedido |
| PUT | `/api/pedidos/{id}/entregar` | Entregar pedido |

## Autor

Proyecto realizado como entrega final del curso **Java - Talento Tech**.

