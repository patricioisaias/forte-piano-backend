# Documentación de API — FORTE & PIANO MICROSERVICES REST API

| Campo | Valor |
| :--- | :--- |
| **Versión** | 2.0.0 (Arquitectura de Microservicios + API Gateway + Eureka) |
| **Fecha** | 01/12/2026 |
| **URL Base Única (API Gateway)** | `http://localhost:8080/api/v1` |
| **Panel Eureka Service Discovery** | `http://localhost:8761` |
| **Cliente Frontend** | React 18 + TypeScript + **Axios** (`httpClient` con interceptores JWT) en `http://localhost:5173` |
| **Autenticación** | Bearer Token JWT Stateless (`Authorization: Bearer <token>`) validado vía `common-security` |
| **Swagger UI por Microservicio** | `ms-usuarios`: `:8081/swagger-ui.html` · `ms-catalogo`: `:8082/swagger-ui.html` · `ms-ventas`: `:8083/swagger-ui.html` · `ms-contenido`: `:8084/swagger-ui.html` |

---

## Tabla de Enrutamiento en API Gateway (`:8080`)

| Ruta en API Gateway | Servicio Destino (Eureka) | Puerto Directo | Base de Datos MySQL |
| :--- | :---: | :---: | :--- |
| `/api/v1/auth/**`, `/api/v1/usuarios/**`, `/api/v1/roles/**`, `/api/v1/regiones/**`, `/api/v1/comunas/**` | `lb://ms-usuarios` | `8081` | `fortepiano_usuarios_db` |
| `/api/v1/productos/**`, `/api/v1/categorias/**` | `lb://ms-catalogo` | `8082` | `fortepiano_catalogo_db` |
| `/api/v1/boletas/**`, `/api/v1/dashboard/**` | `lb://ms-ventas` | `8083` | `fortepiano_ventas_db` |
| `/api/v1/noticias/**`, `/api/v1/contactos/**` | `lb://ms-contenido` | `8084` | `fortepiano_contenido_db` |

---

## Matriz General de Endpoints (28 Endpoints)

### 1. Microservicio `ms-usuarios` (`:8081`) — Autenticación y Perfil (`/api/v1/auth`)

| Método | Ruta del Endpoint | Descripción | Datos de entrada | Respuestas | Acceso | Auth | Roles permitidos | Observaciones |
| :---: | :--- | :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| **POST** | `/auth/login` | Inicia sesión y genera token JWT de acceso | `{"correo": "admin@gmail.com", "password": "..."}` | `200: Token JWT + Sesión`<br>`401: Credenciales inválidas` | Pública | No | Todos | Token HMAC-SHA256 válido 24h con claims `run`, `correo`, `rolId`. Clave validada con BCrypt. |
| **POST** | `/auth/registro` | Registra un nuevo cliente en el sistema | `{"run": "18765432-7", "nombre": "...", "apellidos": "...", "correo": "diego@duoc.cl", "password": "...", "regionId": 13, "comunaId": 4, "direccion": "..."}` | `201: Creado (JWT + Sesión)`<br>`400: RUN o correo inválido/duplicado` | Pública | No | Todos | Valida RUN Módulo 11 y dominios `@duoc.cl`, `@profesor.duoc.cl`, `@gmail.com`. Asigna `rolId = 3`. |
| **GET** | `/auth/me` | Obtiene sesión del usuario autenticado | Header `Authorization: Bearer <token>` | `200: Sesión actual`<br>`401: No autenticado`<br>`404: No encontrado` | Privada | Sí | Admin, Vendedor, Cliente | Recupera sesión en React tras recargas (`F5`). |
| **PUT** | `/auth/perfil` | Actualiza datos personales y dirección | `{"nombre": "...", "apellidos": "...", "correo": "...", "regionId": 13, "comunaId": 4, "direccion": "..."}` | `200: Perfil actualizado`<br>`400: Datos inválidos`<br>`401: No autenticado` | Privada | Sí | Admin, Vendedor, Cliente | Valida dominio si el correo cambia. |

---

### 2. Microservicio `ms-usuarios` (`:8081`) — Gestión de Usuarios y Tablas Maestras

| Método | Ruta del Endpoint | Descripción | Datos de entrada | Respuestas | Acceso | Auth | Roles permitidos | Observaciones |
| :---: | :--- | :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| **GET** | `/usuarios` | Lista todos los usuarios registrados | `N/A` | `200: Lista de usuarios`<br>`401/403: Sin permisos` | Privada | Sí | Admin | Mantenedor administrativo de cuentas. |
| **GET** | `/usuarios/{run}` | Busca un usuario específico por RUN | Path `{run}` *(ej. `11111111-1`)* | `200: Usuario`<br>`404: No encontrado` | Privada | Sí | Admin | Consulta puntual por identificador nacional. |
| **POST** | `/usuarios` | Crea usuario administrativo, vendedor o cliente | `{"run": "...", "nombre": "...", "correo": "...", "password": "...", "rolId": 2, "estado": "Activo"}` | `201: Creado`<br>`400: RUN/correo inválido` | Privada | Sí | Admin | Cifra contraseña con BCrypt y valida Módulo 11. |
| **PUT** | `/usuarios/{run}` | Actualiza perfil, rol o estado de cuenta | `{"nombre": "...", "rolId": 2, "estado": "Inactivo"}` | `200: Actualizado`<br>`400/404: Error` | Privada | Sí | Admin | Permite desactivar cuentas o cambiar privilegios. |
| **DELETE** | `/usuarios/{run}` | Elimina físicamente un usuario | Path `{run}` | `204: Eliminado`<br>`404: No encontrado` | Privada | Sí | Admin | Eliminación en `fortepiano_usuarios_db`. |
| **GET** | `/roles` | Lista roles del sistema (1, 2, 3) | `N/A` | `200: Lista de roles` | Pública | No | Todos | Pobla selectores de rol en formularios. |
| **GET** | `/regiones` | Lista regiones de Chile configuradas | `N/A` | `200: Lista de regiones` | Pública | No | Todos | Selector geográfico en Registro y Checkout. |
| **GET** | `/comunas` | Lista comunas con filtro opcional | Query `?regionId={id}` | `200: Lista de comunas` | Pública | No | Todos | Cascada dependiente de la región seleccionada. |

---

### 3. Microservicio `ms-catalogo` (`:8082`) — Productos, Categorías y Stock

| Método | Ruta del Endpoint | Descripción | Datos de entrada | Respuestas | Acceso | Auth | Roles permitidos | Observaciones |
| :---: | :--- | :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| **GET** | `/categorias` | Lista categorías de instrumentos | `N/A` | `200: Lista de categorías` | Pública | No | Todos | Filtros del catálogo y menú de tienda. |
| **GET** | `/categorias/{id}` | Obtiene categoría por ID | Path `{id}` | `200: Categoría`<br>`404: No encontrada` | Pública | No | Todos | Consulta puntual de categoría. |
| **POST** | `/categorias` | Crea nueva categoría | `{"nombre": "Amplificadores"}` | `201: Creada`<br>`400/409: Inválida o duplicada` | Privada | Sí | Admin | Mantenedor `/admin/categorias`. |
| **DELETE** | `/categorias/{id}` | Elimina categoría sin productos asociados | Path `{id}` | `204: Eliminada`<br>`400/404: En uso o inexistente` | Privada | Sí | Admin | Protege integridad referencial en `fortepiano_catalogo_db`. |
| **GET** | `/productos` | Lista catálogo con filtros dinámicos | Query `?texto=&categoriaId=&enOferta=` | `200: Lista de productos` | Pública | No | Todos | Incluye ofertas activas y alertas de stock. |
| **GET** | `/productos/{codigo}` | Detalle de producto por SKU | Path `{codigo}` *(ej. `PD-001`)* | `200: Producto`<br>`404: No encontrado` | Pública | No | Todos | Usado por la tienda, el editor admin y `ms-ventas`. |
| **POST** | `/productos` | Registra nuevo producto | `{"codigo": "PD-009", "nombre": "...", "precio": 499990, "stock": 10, "categoriaId": 2, "enOferta": true, "porcentajeDescuento": 10}` | `201: Creado`<br>`400/409: Error o SKU duplicado` | Privada | Sí | Admin | Calcula `precioOferta` automáticamente. |
| **PUT** | `/productos/{codigo}` | Actualiza datos, precio, stock u oferta | Objeto `Producto` JSON | `200: Actualizado`<br>`400/404: Error` | Privada | Sí | Admin | Recalcula `precioOferta` si aplica. |
| **DELETE** | `/productos/{codigo}` | Elimina un producto del catálogo | Path `{codigo}` | `204: Eliminado`<br>`404: No encontrado` | Privada | Sí | Admin | Retiro permanente de SKU. |
| **POST** | `/productos/stock/descontar` | Valida y descuenta stock atómicamente | `{"cantidades": {"PD-001": 2}}` | `204: Descontado`<br>`404: SKU no existe`<br>`409: Stock insuficiente` | Privada *(Inter-MS)* | Sí | Cliente, Admin | Invocado por `ms-ventas` vía Eureka en Checkout/Reintento propagando el JWT. |
| **POST** | `/productos/stock/reponer` | Repone unidades al inventario | `{"cantidades": {"PD-001": 2}}` | `204: Repuesto` | Privada *(Inter-MS)* | Sí | Admin | Invocado por `ms-ventas` vía Eureka al anular boletas emitidas. |

---

### 4. Microservicio `ms-ventas` (`:8083`) — Boletas, Checkout y Dashboard

| Método | Ruta del Endpoint | Descripción | Datos de entrada | Respuestas | Acceso | Auth | Roles permitidos | Observaciones |
| :---: | :--- | :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| **POST** | `/boletas/checkout` | Procesa compra, simula pasarela y emite boleta | `{"clienteRun": "...", "clienteNombre": "...", "clienteCorreo": "...", "items": [{"codigo": "PD-001", "cantidad": 1}], "resultadoTransaccion": "exitoso", "metodoPago": "...", "datosEnvio": {...}}` | `201: Boleta creada`<br>`400: Datos inválidos`<br>`409: Stock insuficiente` | Privada | Sí | Cliente, Admin | Consulta precios a `ms-catalogo` vía Eureka; si `exitoso`, llama a `/stock/descontar`, calcula Neto/IVA (19%) y guarda `Emitida`. |
| **GET** | `/boletas/mis-boletas` | Lista historial de compras del cliente | Query `?clienteRun=...&correo=...` | `200: Lista de boletas`<br>`400/401: Error` | Privada | Sí | Cliente, Admin | Ordenadas por folio descendente. |
| **GET** | `/boletas` | Lista todas las boletas del sistema | Query opcional `?clienteRun=...` | `200: Lista de boletas`<br>`401/403: Sin permisos` | Privada | Sí | Admin, Vendedor | Panel de gestión de órdenes `/admin/boletas`. |
| **GET** | `/boletas/{id}` | Detalle de boleta con ítems y envío | Path `{id}` *(ej. `BOL-SEED-1001`)* | `200: Boleta`<br>`404: No encontrada` | Privada | Sí | Cliente, Admin, Vendedor | Comprobante imprimible oficial. |
| **PUT** | `/boletas/{id}/reintentar-pago` | Reintenta pago de orden Pendiente o Rechazada | `{"resultadoTransaccion": "exitoso", "metodoPago": "..."}` | `200: Actualizada`<br>`409: Estado inválido o sin stock` | Privada | Sí | Cliente, Admin | Al aprobarse, descuenta stock en `ms-catalogo` vía Eureka. |
| **PUT** | `/boletas/{id}/anular` | Anula boleta emitida y repone inventario | Path `{id}` | `200: Estado Anulada`<br>`409: No está Emitida` | Privada | Sí | Admin | Invoca `/stock/reponer` en `ms-catalogo` vía Eureka. |
| **GET** | `/dashboard/resumen` | Retorna KPIs consolidados en vivo | `N/A` | `200: DashboardResumenDto`<br>`401/403: Sin permisos` | Privada | Sí | Admin, Vendedor | Agrega boletas locales (`fortepiano_ventas_db`) + inventario en vivo desde `ms-catalogo` vía Eureka. |

---

### 5. Microservicio `ms-contenido` (`:8084`) — Blog Musical y Contacto

| Método | Ruta del Endpoint | Descripción | Datos de entrada | Respuestas | Acceso | Auth | Roles permitidos | Observaciones |
| :---: | :--- | :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| **GET** | `/noticias` | Lista artículos del blog musical | `N/A` | `200: Lista de noticias` | Pública | No | Todos | Vista `/blog` en React. |
| **GET** | `/noticias/{slug}` | Obtiene artículo completo por slug | Path `{slug}` *(ej. `detalle-1`)* | `200: Noticia`<br>`404: No encontrada` | Pública | No | Todos | Incluye lista ordenada de párrafos. |
| **POST** | `/contactos` | Envía consulta desde formulario de contacto | `{"nombre": "...", "correo": "ana@gmail.com", "comentario": "..."}` | `201: Registrado`<br>`400: Datos o dominio inválido` | Pública | No | Todos | Máximo 500 caracteres y dominios autorizados. |
| **GET** | `/contactos` | Lista mensajes recibidos | `N/A` | `200: Lista de mensajes`<br>`401/403: Sin permisos` | Privada | Sí | Admin, Vendedor | Bandeja de atención al cliente en Dashboard. |

---

## Códigos de Estado HTTP Utilizados

| Código HTTP | Significado | Cuándo se emite |
| :---: | :--- | :--- |
| **`200 OK`** | Petición exitosa | Consultas `GET` y actualizaciones `PUT` exitosas. |
| **`201 Created`** | Recurso creado | Altas exitosas en `POST` (`/auth/registro`, `/usuarios`, `/productos`, `/boletas/checkout`, `/contactos`). |
| **`204 No Content`** | Operación sin cuerpo | Eliminaciones `DELETE` y ajustes atómicos de stock (`/stock/descontar`, `/stock/reponer`). |
| **`400 Bad Request`** | Error de validación | RUN inválido (Módulo 11), correo fuera de lista blanca, campos vacíos o categoría inexistente. |
| **`401 Unauthorized`** | No autenticado | Token JWT ausente, expirado o credenciales de login incorrectas. |
| **`403 Forbidden`** | Acceso denegado (RBAC) | Usuario autenticado sin el rol requerido por el microservicio. |
| **`404 Not Found`** | Recurso inexistente | RUN, SKU, ID de boleta o slug no encontrados. |
| **`409 Conflict`** | Conflicto de negocio | SKU duplicado, stock insuficiente en checkout/reintento o boleta en estado no operable. |
| **`503 Service Unavailable`** | Servicio no disponible | Instancia de microservicio aún no registrada o detenida en Eureka / API Gateway. |
