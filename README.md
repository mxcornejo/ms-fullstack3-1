# Microservicio Tienda en Línea

Sistema de gestión de una tienda en línea construido con **Java 21** y **Spring Boot 3.2.3**, conectado a **Oracle Autonomous Database (ATP)**. Implementa autenticación HTTP Basic con dos roles de usuario.

## Tecnologías

- Java 21 / Spring Boot 3.2.3
- Spring Data JPA + Hibernate (Oracle ATP via Wallet)
- Spring Security (HTTP Basic Auth)
- Bean Validation (Jakarta)
- SLF4J Logging

## Roles de usuario

| Rol            | Descripción                                                          |
| -------------- | -------------------------------------------------------------------- |
| `ROLE_ADMIN`   | Acceso completo a todos los microservicios                           |
| `ROLE_CLIENTE` | Acceso al catálogo (búsqueda, visualización, compra) y auto-registro |

## Usuarios de prueba (precargados)

| Usuario          | Contraseña   | Rol          |
| ---------------- | ------------ | ------------ |
| `admin`          | `admin123`   | ROLE_ADMIN   |
| `juan.perez`     | `cliente123` | ROLE_CLIENTE |
| `maria.gonzalez` | `cliente123` | ROLE_CLIENTE |

---

## Microservicio 1 — Control de Usuarios

**Base URL:** `/api/usuarios`

### Registro (público)

#### `POST /api/usuarios/registro`

Crea un nuevo usuario. No requiere autenticación.

**Request body:**

```json
{
  "username": "nuevo.usuario",
  "password": "miPassword123",
  "rol": "ROLE_CLIENTE",
  "email": "nuevo@correo.com"
}
```

**Respuestas:**
| Código | Descripción |
|---|---|
| `201 Created` | Usuario registrado exitosamente |
| `400 Bad Request` | Campos inválidos o duplicados |

---

### Gestión de usuarios (solo ADMIN)

#### `GET /api/usuarios`

Lista todos los usuarios registrados.

**Respuestas:** `200 OK` → array de usuarios

---

#### `GET /api/usuarios/{id}`

Obtiene un usuario por su ID.

**Respuestas:**
| Código | Descripción |
|---|---|
| `200 OK` | Usuario encontrado |
| `404 Not Found` | Usuario no existe |

---

#### `PUT /api/usuarios/{id}`

Actualiza los datos de un usuario.

**Request body:**

```json
{
  "username": "usuario.actualizado",
  "password": "nuevaPassword",
  "rol": "ROLE_CLIENTE",
  "email": "actualizado@correo.com"
}
```

**Respuestas:**
| Código | Descripción |
|---|---|
| `200 OK` | Usuario actualizado |
| `400 Bad Request` | Datos inválidos |
| `404 Not Found` | Usuario no existe |

---

#### `DELETE /api/usuarios/{id}`

Elimina un usuario por su ID.

**Respuestas:**
| Código | Descripción |
|---|---|
| `204 No Content` | Eliminado exitosamente |
| `404 Not Found` | Usuario no existe |

---

## Microservicio 2 — Catálogo (búsqueda, visualización y compra)

**Base URL:** `/api/catalogo`

### Búsqueda y visualización (ADMIN + CLIENTE)

#### `GET /api/catalogo`

Lista todos los productos disponibles en el catálogo.

**Respuestas:** `200 OK` → array de productos

---

#### `GET /api/catalogo/{id}`

Muestra el detalle de un producto.

**Respuestas:**
| Código | Descripción |
|---|---|
| `200 OK` | Producto encontrado |
| `404 Not Found` | Producto no existe |

---

### Compra (ADMIN + CLIENTE)

#### `POST /api/catalogo/comprar`

Realiza una compra (genera un pedido descontando stock).

**Request body:**

```json
{
  "usuarioId": 2,
  "productoId": 1,
  "cantidad": 2
}
```

**Respuestas:**
| Código | Descripción |
|---|---|
| `201 Created` | Compra registrada, devuelve el pedido |
| `400 Bad Request` | Stock insuficiente u otro error de negocio |
| `404 Not Found` | Usuario o producto no encontrado |

---

#### `GET /api/catalogo/mis-compras/{usuarioId}`

Lista todas las compras realizadas por un usuario.

**Respuestas:** `200 OK` → array de pedidos del usuario

---

### Gestión de compras (solo ADMIN)

#### `GET /api/catalogo/compras`

Lista todas las compras del sistema.

**Respuestas:** `200 OK` → array de pedidos

---

#### `PUT /api/catalogo/compras/{id}/estado`

Actualiza el estado de una compra.

**Request body:**

```json
{
  "estado": "ENVIADO"
}
```

**Estados válidos:** `PENDIENTE` | `PROCESANDO` | `ENVIADO` | `ENTREGADO` | `CANCELADO`

**Respuestas:**
| Código | Descripción |
|---|---|
| `200 OK` | Estado actualizado |
| `404 Not Found` | Pedido no existe |

---

#### `DELETE /api/catalogo/compras/{id}`

Cancela/elimina una compra.

**Respuestas:**
| Código | Descripción |
|---|---|
| `204 No Content` | Cancelada exitosamente |
| `404 Not Found` | Pedido no existe |

---

## Microservicio 3 — Gestión de Productos (solo ADMIN)

**Base URL:** `/api/productos`

#### `GET /api/productos`

Lista todos los productos del inventario.

**Respuestas:** `200 OK` → array de productos

---

#### `GET /api/productos/{id}`

Obtiene un producto por su ID.

**Respuestas:**
| Código | Descripción |
|---|---|
| `200 OK` | Producto encontrado |
| `404 Not Found` | Producto no existe |

---

#### `POST /api/productos`

Agrega un nuevo producto al inventario.

**Request body:**

```json
{
  "nombre": "Laptop Gaming ASUS ROG",
  "descripcion": "Laptop para gaming i7, 16 GB RAM, RTX 4060",
  "precio": 1299.99,
  "stock": 15,
  "categoria": "Computación"
}
```

**Validaciones:** `nombre` (obligatorio, máx 200 chars), `descripcion` (obligatorio, máx 500 chars), `precio` (> 0.01), `stock` (≥ 0), `categoria` (obligatorio, máx 100 chars)

**Respuestas:**
| Código | Descripción |
|---|---|
| `201 Created` | Producto creado |
| `400 Bad Request` | Campos inválidos |

---

#### `PUT /api/productos/{id}`

Modifica los datos de un producto existente.

**Request body:** igual al `POST /api/productos`

**Respuestas:**
| Código | Descripción |
|---|---|
| `200 OK` | Producto actualizado |
| `400 Bad Request` | Datos inválidos |
| `404 Not Found` | Producto no existe |

---

#### `DELETE /api/productos/{id}`

Elimina un producto del inventario.

**Respuestas:**
| Código | Descripción |
|---|---|
| `204 No Content` | Eliminado exitosamente |
| `404 Not Found` | Producto no existe |

---

## Formato de error estándar

Todas las respuestas de error siguen el mismo formato JSON:

```json
{
  "timestamp": "2026-03-22T10:15:30",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Producto con ID 99 no encontrado"
}
```

Para errores de validación (`400`) el campo `errores` contiene la lista de campos inválidos:

```json
{
  "timestamp": "2026-03-22T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "errores": ["El nombre no puede estar vacío", "El precio debe ser mayor a 0"]
}
```

---

## Autenticación

Todos los endpoints (excepto `POST /api/usuarios/registro`) requieren **HTTP Basic Auth**.

Ejemplo con curl:

```bash
curl -u admin:admin123 http://localhost:8080/api/productos
```

Ejemplo con Postman:

1. Pestaña **Authorization**
2. Type: **Basic Auth**
3. Ingresar usuario y contraseña

## Levantar el proyecto

```bash
mvn spring-boot:run
```

El servidor queda disponible en `http://localhost:8080`.
