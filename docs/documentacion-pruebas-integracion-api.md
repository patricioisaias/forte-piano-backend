# Documentación de APIs, Integración de Microservicios y Pruebas
# "Forte & Piano"

**Título:** Documentación de Integración Frontend (Axios) ↔ Microservicios Spring Cloud y Evidencias de Pruebas  
**Versión del Documento:** 3.0  
**Fecha de Actualización:** 01/12/2026  
**Asignatura:** Desarrollo Fullstack II (`DSY1104`) — Entrega Final  
**Equipo de Desarrollo:**  
- **Patricio Céspedes** (*Infraestructura Eureka/Gateway, `common-security` JWT Stateless, `ms-usuarios` y Cliente Axios*)  
- **Daniel Aedo** (*`ms-catalogo`, `ms-ventas`: Catálogo, Ofertas, Checkout Transaccional y Boletas*)  
- **Angelo Ponce** (*`ms-contenido`: Blog y Contacto, Dashboard Analítico, Swagger y QA*)  

---

## 1. Descripción General de la Arquitectura Integrada

Este documento detalla los contratos de integración, la comunicación inter-servicio y las evidencias de pruebas del sistema **Forte & Piano**, evolucionado a una arquitectura distribuida de **microservicios con Spring Boot 4.1.3 / Java 21 / Spring Cloud 2025.1.5** conectado a un frontend **React 18 + TypeScript + Vite** mediante **Axios**.

### Flujo Técnico de Peticiones
1. **Frontend React (`:5173`)**: Todas las operaciones HTTP pasan por la instancia centralizada `httpClient` de **Axios** (`src/services/api.ts`) apuntando exclusivamente al **API Gateway** (`http://localhost:8080/api/v1`).
2. **API Gateway (`:8080`, Spring Cloud Gateway WebMVC)**: Valida políticas **CORS centralizadas**, consulta el registro de **Eureka Server (`:8761`)** y enruta cada prefijo de URL hacia el microservicio correspondiente usando balanceo lógico (`lb://ms-usuarios`, `lb://ms-catalogo`, `lb://ms-ventas`, `lb://ms-contenido`).
3. **Seguridad Stateless (`common-security`)**: Cada microservicio incorpora `JwtAuthenticationFilter` y `JwtTokenService`, verificando firma HMAC-SHA256 y expiración localmente sin consultar `ms-usuarios`.
4. **Comunicación Inter-Servicio (`ms-ventas` → `ms-catalogo`)**: `CatalogoClient` emplea un `@LoadBalanced RestClient.Builder` (diferenciado del `RestClient.Builder` `@Primary` utilizado por Eureka Client) para resolver `http://ms-catalogo` vía Eureka, propagando el encabezado `Authorization: Bearer <jwt>` en los ajustes de stock.

---

## 2. Información de Acceso y Puertos

| Servicio | URL / Puerto | Propósito |
| :--- | :--- | :--- |
| **Frontend SPA (Axios)** | `http://localhost:5173` | Interfaz de tienda pública y panel administrativo |
| **API Gateway (Punto único)** | `http://localhost:8080/api/v1` | Enrutamiento `lb://` y CORS centralizado |
| **Eureka Service Registry** | `http://localhost:8761` | Panel de monitoreo de instancias registradas (`UP`) |
| **`ms-usuarios`** | `http://localhost:8081` | Auth JWT, Usuarios, Roles, Regiones, Comunas (`fortepiano_usuarios_db`) |
| **`ms-catalogo`** | `http://localhost:8082` | Productos, Categorías, Ofertas, Stock (`fortepiano_catalogo_db`) |
| **`ms-ventas`** | `http://localhost:8083` | Boletas, Checkout, Pasarela, Dashboard (`fortepiano_ventas_db`) |
| **`ms-contenido`** | `http://localhost:8084` | Noticias del Blog y Contacto (`fortepiano_contenido_db`) |

---

## 3. Integración Frontend con Axios (`src/services/api.ts`)

El cliente HTTP fue migrado completamente de `fetch` nativo a **Axios**, implementando dos interceptores centrales:

1. **Interceptor de Solicitud (`httpClient.interceptors.request`):**
   - Lee el token JWT almacenado en `localStorage` (`obtenerTokenJwt()`).
   - Adjunta automáticamente `Authorization: Bearer <token>` en todas las peticiones protegidas.
   - Agrega `Content-Type: application/json` solo cuando existe cuerpo (`config.data !== undefined`).
2. **Interceptor de Respuesta (`httpClient.interceptors.response`):**
   - Detecta caídas de red o API Gateway inactivo y lanza `ApiError(..., 0)`.
   - Ante HTTP `401` (o `403` sin token), limpia sesión y token del navegador y dispara el evento global `fortepiano_sesion_expirada`.
   - Extrae el mensaje del backend (`message` / `mensaje` / `error`) y lo normaliza en la excepción tipada `ApiError`.

---

## 4. Contratos Clave de Integración

### 4.1. Autenticación JWT (`POST /api/v1/auth/login` → `lb://ms-usuarios`)
```json
// Request
{
  "correo": "admin@gmail.com",
  "password": "admin123"
}

// Response 200 OK
{
  "exito": true,
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "mensaje": "Inicio de sesión exitoso.",
  "sesion": {
    "run": "11111111-1",
    "nombre": "Patricio",
    "apellidos": "Céspedes",
    "correo": "admin@gmail.com",
    "rolId": 1,
    "rolNombre": "Administrador"
  }
}
```

### 4.2. Checkout Inter-Servicio (`POST /api/v1/boletas/checkout` → `lb://ms-ventas` → `lb://ms-catalogo`)
1. `ms-ventas` consulta `GET http://ms-catalogo/api/v1/productos/{codigo}` para obtener precios vigentes y ofertas.
2. Si `resultadoTransaccion == "exitoso"`, `ms-ventas` invoca `POST http://ms-catalogo/api/v1/productos/stock/descontar` propagando el JWT del comprador.
3. `ms-catalogo` valida inventario completo de forma atómica (`@Transactional`) y descuenta el stock en `fortepiano_catalogo_db` (o devuelve `409 Conflict` si falta stock).
4. `ms-ventas` calcula `subtotalNeto = round(total / 1.19f)`, `iva = total - subtotalNeto`, y persiste la `Boleta` (`Emitida`) en `fortepiano_ventas_db`.

### 4.3. Dashboard Consolidado (`GET /api/v1/dashboard/resumen` → `lb://ms-ventas` → `lb://ms-catalogo`)
```json
// Response 200 OK (verificado en vivo vía API Gateway)
{
  "ventasTotales": 4864940,
  "cantidadPedidos": 5,
  "unidadesVendidas": 9,
  "totalProductos": 8,
  "productosEnOferta": 4,
  "productosStockCritico": 0,
  "conteoPorEstado": {
    "Emitida": 3,
    "Pendiente": 1,
    "Rechazada": 1,
    "Anulada": 0
  }
}
```

---

## 5. Casos de Prueba y Evidencias de Integración E2E

> **Formato de Evidencia:** Cada caso detalla flujo de microservicios, código HTTP esperado, evidencia en marco de 1px y nota técnica.

### Figura 1 — Registro de Instancias en Eureka Server (`:8761`)
```
+-----------------------------------------------------------------------------------+
|  [EUREKA DASHBOARD: http://localhost:8761]                                        |
|                                                                                   |
|  Instances currently registered with Eureka                                       |
|  +-----------------+---------------+-------------------------------------------+  |
|  | Application     | Status        | Instance                                  |  |
|  +-----------------+---------------+-------------------------------------------+  |
|  | API-GATEWAY     | UP (1)        | api-gateway:8080                          |  |
|  | MS-CATALOGO     | UP (1)        | ms-catalogo:8082                          |  |
|  | MS-CONTENIDO    | UP (1)        | ms-contenido:8084                         |  |
|  | MS-USUARIOS     | UP (1)        | ms-usuarios:8081                          |  |
|  | MS-VENTAS       | UP (1)        | ms-ventas:8083                            |  |
|  +-----------------+---------------+-------------------------------------------+  |
+-----------------------------------------------------------------------------------+
```
*Borde de imagen: 1px sólido negro.*  
**Nota (CP-01):** Todas las instancias se descubren dinámicamente sin URLs rígidas. `eureka-server` arranca primero vía `scripts/start-microservices.ps1` y registra los 5 servicios en estado `UP`.

---

### Figura 2 — Autenticación con Axios + API Gateway → `ms-usuarios`
```
+-----------------------------------------------------------------------------------+
|  [NAVEGADOR: http://localhost:5173/login  |  DevTools Network - XHR/Axios]        |
|                                                                                   |
|  Request : POST http://localhost:8080/api/v1/auth/login                           |
|  Route   : api-gateway (:8080) --[lb://ms-usuarios]--> ms-usuarios (:8081)        |
|  CORS    : Access-Control-Allow-Origin: http://localhost:5173                     |
|  Status  : 200 OK                                                                 |
|  Payload : { exito: true, token: "eyJhbGciOiJIUzI1NiJ9...",                       |
|              sesion: { nombre: "Patricio", rolId: 1, rolNombre: "Administrador" }}|
+-----------------------------------------------------------------------------------+
```
*Borde de imagen: 1px sólido negro.*  
**Nota (CP-02):** El interceptor de Axios guarda el JWT y lo adjunta automáticamente como `Authorization: Bearer <token>` en las peticiones posteriores hacia todos los microservicios.

---

### Figura 3 — Consulta de Catálogo y Ofertas vía Gateway → `ms-catalogo`
```
+-----------------------------------------------------------------------------------+
|  [TIENDA: http://localhost:5173/productos  |  DevTools Network - XHR/Axios]       |
|                                                                                   |
|  Request : GET http://localhost:8080/api/v1/productos                             |
|  Route   : api-gateway (:8080) --[lb://ms-catalogo]--> ms-catalogo (:8082)        |
|  Status  : 200 OK  |  Resultado: 8 productos (4 con oferta activa calculada)      |
|  DB      : MySQL fortepiano_catalogo_db (tablas producto, categoria)              |
+-----------------------------------------------------------------------------------+
```
*Borde de imagen: 1px sólido negro.*  
**Nota (CP-03):** Los productos y categorías se consultan desde la base de datos dedicada `fortepiano_catalogo_db`, mostrando badges de descuento y stock real.

---

### Figura 4 — Checkout con Comunicación Inter-Servicio (`ms-ventas` → `ms-catalogo`)
```
+-----------------------------------------------------------------------------------+
|  [CHECKOUT: http://localhost:5173/carrito -> Modal PasarelaPagoModal.tsx]         |
|                                                                                   |
|  1. Axios     : POST http://localhost:8080/api/v1/boletas/checkout (Bearer JWT)   |
|  2. Gateway   : Enruta a lb://ms-ventas (:8083)                                   |
|  3. ms-ventas : GET  http://ms-catalogo/api/v1/productos/PD-001 (vía Eureka)      |
|  4. ms-ventas : POST http://ms-catalogo/api/v1/productos/stock/descontar (JWT)    |
|  5. ms-ventas : Inserta Boleta + DetalleBoleta en fortepiano_ventas_db            |
|  Status       : 201 Created | Estado: "Emitida" | Stock PD-001 descontado en BD   |
+-----------------------------------------------------------------------------------+
```
*Borde de imagen: 1px sólido negro.*  
**Nota (CP-04):** Demuestra transaccionalidad y propagación de JWT entre microservicios. Si el pago es `rechazado` o `intentar_mas_tarde`, `ms-ventas` no invoca el descuento de stock.

---

### Figura 5 — Dashboard Estadístico Consolidado (`ms-ventas` + `ms-catalogo`)
```
+-----------------------------------------------------------------------------------+
|  [PANEL ADMIN: http://localhost:5173/admin  |  GET /api/v1/dashboard/resumen]     |
|                                                                                   |
|  Route  : api-gateway (:8080) -> ms-ventas (:8083) -> ms-catalogo (:8082)         |
|  Status : 200 OK                                                                  |
|  KPIs   : Ventas Totales: $4.864.940 | Pedidos: 5 | Productos: 8 | En Oferta: 4   |
|  Extra  : GET /api/v1/contactos -> ms-contenido (:8084)                           |
+-----------------------------------------------------------------------------------+
```
*Borde de imagen: 1px sólido negro.*  
**Nota (CP-05):** El panel administrativo integra en una sola vista datos de los 4 microservicios a través del API Gateway usando Axios.

---

## 6. Batería de Pruebas Automatizadas (66 Pruebas — 100% Aprobadas)

### 6.1. Pruebas Backend Multi-Módulo (`.\mvnw.cmd test` — JUnit 5 + Mockito + JaCoCo)

| Microservicio | Suite de Prueba | Pruebas | Resultado | Alcance Verificado |
| :--- | :--- | :---: | :---: | :--- |
| **`ms-usuarios`** | `RutValidatorServiceTest` | 19 | 19 / 19 OK | Algoritmo Módulo 11 (con/sin formato), rechazo sin DV y dominios permitidos. |
| **`ms-usuarios`** | `AuthServiceTest` | 6 | 6 / 6 OK | Login exitoso/fallido, registro con BCrypt, emisión con `JwtTokenService` y `/auth/me`. |
| **`ms-catalogo`** | `ProductoServiceTest` | 7 | 7 / 7 OK | Cálculo automático `precioOferta`, validación SKU/categoría, filtros, `descontarStock` (incluyendo conflicto 409) y `reponerStock`. |
| **`ms-ventas`** | `BoletaServiceTest` | 9 | 9 / 9 OK | Checkout (`exitoso`, `rechazado`, `intentar_mas_tarde`), conflicto stock, reintento y anulación mockeando `CatalogoClient`. |
| **`ms-ventas`** | `DashboardServiceTest` | 6 | 6 / 6 OK | KPIs de ventas, distribución porcentual por estado, ranking top 5, mayor stock y alertas críticas vía `CatalogoClient`. |
| **`ms-contenido`** | `ContactoServiceTest` | 7 | 7 / 7 OK | Validación de nombre, dominio de correo, longitud máxima 500 caracteres y registro. |
| **`ms-contenido`** | `NoticiaServiceTest` | 5 | 5 / 5 OK | Listado de noticias, consulta por slug y manejo de slug inexistente. |
| **SUBTOTAL BACKEND** | **7 Suites (4 Microservicios)** | **59** | **59 / 59 OK** | **0 fallos, 0 errores (`BUILD SUCCESS`).** |

### 6.2. Pruebas Frontend React + Axios (`npm test -- --run` — Karma + Jasmine + Vite)

| Suite Frontend | Categoría | Pruebas | Resultado | Alcance Verificado |
| :--- | :--- | :---: | :---: | :--- |
| `1-render.spec.tsx` | Render | 1 | 1 / 1 OK | Renderizado de `Footer` con marca y enlaces. |
| `2-props.spec.tsx` | Props | 1 | 1 / 1 OK | Propagación de props `noticia` en `NewsCard`. |
| `3-state.spec.tsx` | State | 1 | 1 / 1 OK | Cambio de estado `soloOfertas` en `Productos`. |
| `4-event.spec.tsx` | Event | 1 | 1 / 1 OK | Evento click "Añadir al carrito" y actualización de `CartContext`. |
| `5-entorno.spec.ts` | Entorno | 3 | 3 / 3 OK | Disponibilidad DOM/Storage, claves permitidas (carrito, sesión, JWT) y cero datos de dominio en `localStorage`. |
| **SUBTOTAL FRONTEND** | **5 Suites** | **7** | **7 / 7 OK** | **Compilación `tsc -b && vite build` exitosa con Axios.** |

**TOTAL GENERAL VERIFICADO: 66 de 66 pruebas automatizadas aprobadas (100%).**
