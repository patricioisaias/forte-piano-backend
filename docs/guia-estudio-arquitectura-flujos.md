# Guía de Estudio Técnica Completa — Forte & Piano
## Arquitectura Fullstack, Flujos End-to-End y Mapa del Código Fuente

- **Asignatura:** Desarrollo Fullstack II (`DSY1104`) — Duoc UC
- **Propósito:** Entender con precisión técnica cómo interactúan el **Frontend (React + TypeScript + React-Bootstrap + Axios)**, la **Infraestructura Spring Cloud (Eureka + API Gateway)** y los **4 Microservicios Backend (Spring Boot 4 + JWT Stateless + Spring Data JPA + MySQL)**, sabiendo exactamente **qué hace cada pieza y en qué archivo del repositorio está**.

---

## 1. Visión Global: ¿Cómo Viaja una Petición?

```mermaid
flowchart LR
    U["Usuario en Navegador\nReact + React-Bootstrap\nhttp://localhost:5173"] --> AX["Axios (httpClient)\nsrc/services/api.ts\n+ Interceptor JWT"]
    AX -->|"HTTP REST\nAuthorization: Bearer ..."| GW["API Gateway (:8080)\nSpring Cloud Gateway WebMVC\n+ CORS Centralizado"]
    GW -.->|"Resuelve lb://nombre"| EU["Eureka Server (:8761)\nService Registry"]

    GW -->|"lb://ms-usuarios"| MSU["ms-usuarios (:8081)\nfortepiano_usuarios_db"]
    GW -->|"lb://ms-catalogo"| MSC["ms-catalogo (:8082)\nfortepiano_catalogo_db"]
    GW -->|"lb://ms-ventas"| MSV["ms-ventas (:8083)\nfortepiano_ventas_db"]
    GW -->|"lb://ms-contenido"| MSN["ms-contenido (:8084)\nfortepiano_contenido_db"]

    MSV -->|"@LoadBalanced RestClient\n(Eureka + JWT)"| MSC
```

### Las 6 Capas Fundamentales que Debes Dominar

| Capa | Tecnología | Qué hace exactamente | Dónde vive |
| :--- | :--- | :--- | :--- |
| **1. UI y Rutas** | React 18 + TypeScript + React Router v6 + React-Bootstrap | Renderiza pantallas, formularios con validación visual (`isValid`/`isInvalid`), modales (`Modal`), tarjetas (`Card`) y rutas protegidas por rol. | `forte-piano-react/src/pages/` y `src/components/` |
| **2. Estado Global y Hooks** | Context API (`AuthContext`, `CartContext`) + Custom Hooks | Comparte la sesión autenticada y el carrito en toda la app; encapsula llamadas a la API (`useProductos`, `useBoletas`, `useNoticias`, `useTablasMaestras`). | `forte-piano-react/src/context/` y `src/hooks/` |
| **3. Cliente HTTP** | **Axios** (`axios.create`) + Interceptores | Centraliza la URL base (`http://localhost:8080/api/v1`), adjunta el JWT automáticamente en cada request y maneja errores `401`/`403` globalmente. | `forte-piano-react/src/services/api.ts` |
| **4. Discovery y Gateway** | Netflix Eureka (`:8761`) + Spring Cloud Gateway WebMVC (`:8080`) | Eureka registra dónde corre cada microservicio; el Gateway es la **puerta única** que aplica **CORS** y redirige cada ruta `lb://` al microservicio correcto. | `forte-piano-backend/eureka-server/` y `api-gateway/` |
| **5. Seguridad Stateless** | Spring Security 7 + JJWT (`0.12.6`) + BCrypt | `ms-usuarios` verifica contraseñas con **BCrypt** y firma el **JWT** (HMAC-SHA256). Los demás microservicios usan `common-security` para validar la firma y reconstruir el rol (`ROLE_ADMIN`, `ROLE_VENDEDOR`, `ROLE_CLIENTE`) **sin consultar la BD de usuarios**. | `common-security/` y `*/security/SecurityConfig.java` |
| **6. Negocio y Datos** | Spring Boot 4.1.3 (`@RestController` → `@Service` → `JpaRepository`) + MySQL | Cada microservicio tiene su propia base de datos (*Database-per-Service*), reglas de negocio con `@Transactional` (ACID) y seeders automáticos al arrancar. | `ms-usuarios/`, `ms-catalogo/`, `ms-ventas/`, `ms-contenido/` |

---

## 2. Anatomía Rápida de Ambos Repositorios

### 2.1. Frontend (`forte-piano-react` — rama `feat/migracion-axios`)
```text
src/
├── App.tsx                         # Árbol de rutas (públicas + RutaProtegida roles [1,2] y [1])
├── context/
│   ├── AuthContext.tsx             # Estado global de sesión, login(), registro(), logout(), /auth/me en F5
│   └── CartContext.tsx             # Carrito persistido en localStorage, cálculo IVA 19% y procesarPagoPasarela()
├── services/
│   └── api.ts                      # Instancia Axios (httpClient), interceptores request/response y objetos *Api
├── hooks/
│   ├── useApiLista.ts              # Hook genérico que ejecuta un fetcher async y maneja datos/cargando/error
│   ├── useProductos.ts             # Lista, busca, filtra, crea/edita (PUT/POST) y elimina productos
│   ├── useBoletas.ts               # Consulta boletas y ejecuta reintentar/anular
│   ├── useNoticias.ts              # Consulta artículos del blog
│   ├── useTablasMaestras.ts        # Carga categorías, regiones, comunas y roles
│   └── useUsuarios.ts              # CRUD de usuarios (solo Admin)
├── components/
│   ├── common/
│   │   ├── ProductCard.tsx         # Tarjeta Bootstrap de instrumento (badges de oferta, stock crítico y botón añadir)
│   │   ├── NewsCard.tsx            # Tarjeta Bootstrap de artículo del blog
│   │   ├── PasarelaPagoModal.tsx   # Modal Bootstrap que simula Webpay (exitoso / rechazado / intentar_mas_tarde)
│   │   ├── DataTable.tsx           # Tabla reutilizable con búsqueda y ordenamiento para Backoffice
│   │   └── RutaProtegida.tsx       # Guard de React Router que verifica sesion.rolId contra rolesPermitidos
│   └── layout/
│       ├── Layout.tsx              # Envoltorio tienda pública (Navbar + Outlet + Footer)
│       ├── Navbar.tsx              # Barra de navegación dinámica según rol y contador del carrito
│       └── AdminLayout.tsx         # Envoltorio backoffice (AdminSidebar + AdminOffcanvas + Outlet)
├── pages/                          # Pantallas públicas: Home, Productos, ProductoDetalle, Carrito, Login, Registro, MisBoletas, Blog, BlogDetalle, Contacto
├── pages/admin/                    # Pantallas backoffice: AdminDashboard, AdminProductos, AdminProductoForm, AdminCategorias, AdminBoletas, AdminUsuarios, AdminUsuarioForm, AdminReportes
└── utils/
    ├── validaciones.ts             # validarRun (Módulo 11), validarCorreo (dominios), validarPassword
    ├── formato.ts                  # formatearPrecio CLP, tieneOfertaActiva, obtenerPrecioEfectivo
    ├── impresion.ts                # Genera comprobante HTML imprimible de boleta con desglose IVA
    └── alertas.ts                  # Wrappers de SweetAlert2 (alertaExito, alertaError, confirmarAccion)
```

### 2.2. Backend (`forte-piano-backend` — rama `feat/arquitectura-microservicios`)
```text
forte-piano-backend/
├── pom.xml                         # POM padre multi-módulo (Spring Boot 4.1.3 + Spring Cloud 2025.1.5 + Java 21)
├── eureka-server/    (:8761)       # EurekaServerApplication (@EnableEurekaServer)
├── api-gateway/      (:8080)       # Spring Cloud Gateway WebMVC + CorsConfig + Swagger UI unificado (/swagger-ui.html)
├── common-security/  (librería)    # JwtTokenService + JwtAuthenticationFilter + ApiErrorDto
├── ms-usuarios/      (:8081)       # AuthController, UsuarioController, UbicacionRolController, AuthService, RutValidatorService, UsuariosSeeder
├── ms-catalogo/      (:8082)       # ProductoController (+ /stock/descontar y /stock/reponer), CategoriaController, ProductoService, CatalogoSeeder
├── ms-ventas/        (:8083)       # BoletaController, DashboardController, BoletaService, DashboardService, CatalogoClient, BoletasSeeder
├── ms-contenido/     (:8084)       # NoticiaController, ContactoController, NoticiaService, ContactoService, ContenidoSeeder
└── scripts/                        # start-microservices.ps1 y stop-microservices.ps1
```

---

## 3. ¿Cómo Funcionan Axios, CORS y JWT Juntos? (Clave de Quiz)

### 3.1. Axios y sus dos interceptores (`forte-piano-react/src/services/api.ts`)
En lugar de repetir `headers: { Authorization: ... }` y `try/catch` en cada pantalla, `api.ts` crea una sola instancia `httpClient = axios.create({ baseURL: 'http://localhost:8080/api/v1' })`:
1. **Interceptor de Request (`httpClient.interceptors.request.use`):**
   - Antes de que salga cualquier petición HTTP, lee `localStorage.getItem('fortepiano_jwt')`.
   - Si existe token, inyecta automáticamente `Authorization: Bearer <token>`.
   - Si la petición lleva cuerpo (`POST`/`PUT`), añade `Content-Type: application/json`.
2. **Interceptor de Response (`httpClient.interceptors.response.use`):**
   - Si no hay `error.response` (Gateway apagado o sin red) → rechaza con `ApiError("No se pudo conectar con el API Gateway...", 0)`.
   - Si el servidor devuelve `401` (token expirado/inválido) o `403` sin token → borra token y sesión del `localStorage` y dispara `window.dispatchEvent(new CustomEvent('fortepiano_sesion_expirada'))`, el cual es escuchado por `AuthContext` para cerrar la sesión automáticamente en toda la UI.
   - Normaliza cualquier JSON de error del backend (`ApiErrorDto.message`) dentro de la clase tipada `ApiError`.

### 3.2. CORS Centralizado en `api-gateway`
- **Archivo:** `api-gateway/src/main/java/cl/duoc/fortepiano/gateway/config/CorsConfig.java`.
- Registra un `CorsFilter` con `Ordered.HIGHEST_PRECEDENCE` permitiendo exclusivamente los orígenes `http://localhost:5173` y `http://127.0.0.1:5173` con `allowCredentials(true)`.
- **¿Por qué los 4 microservicios tienen `.cors(AbstractHttpConfigurer::disable)`?** Porque si el Gateway Y el microservicio agregaran `Access-Control-Allow-Origin`, el navegador recibiría el header duplicado y bloquearía la respuesta. En microservicios, **CORS vive únicamente en el API Gateway**.

### 3.3. Seguridad JWT Stateless (`common-security`)
- **Emisión (`ms-usuarios`):** `JwtTokenService.generarToken(...)` crea un token firmado con clave simétrica `HMAC-SHA256` (`jwt.secret`, expiración 24h) que guarda adentro los *claims*: `sub` (correo), `run`, `nombre`, `apellidos` y **`rolId` (`1`, `2` o `3`)**.
- **Validación en cualquier microservicio (`common-security/.../JwtAuthenticationFilter.java`):**
  1. Extiende `OncePerRequestFilter` y corre **antes** de `UsernamePasswordAuthenticationFilter`.
  2. Lee el header `Authorization: Bearer <jwt>`.
  3. Llama a `jwtTokenService.esTokenValido(jwt)` (verifica firma criptográfica + fecha de expiración).
  4. Extrae `correo` y `rolId`, convierte `rolId` a autoridad (`1 -> ROLE_ADMIN`, `2 -> ROLE_VENDEDOR`, `3 -> ROLE_CLIENTE`) y crea un `UsernamePasswordAuthenticationToken` en `SecurityContextHolder`.
  5. Luego `SecurityConfig` de ese microservicio decide si esa autoridad tiene permiso para la URL (ej. `.requestMatchers("/api/v1/usuarios/**").hasRole("ADMIN")`).
  - **Ventaja clave:** `ms-catalogo`, `ms-ventas` y `ms-contenido` **nunca necesitan llamar a `ms-usuarios` ni acceder a la tabla `usuario`** para validar permisos.

---

## 4. Recorridos End-to-End (Caso por Caso)

### Caso 1: Crear una Cuenta Nueva (Registro de Cliente)

```mermaid
sequenceDiagram
    actor U as Usuario
    participant R as Registro.tsx (React-Bootstrap)
    participant AC as AuthContext.tsx
    participant AX as Axios (api.ts)
    participant GW as API Gateway (:8080)
    participant MSU as ms-usuarios (:8081)
    participant DB as MySQL fortepiano_usuarios_db

    U->>R: Llena formulario (RUN, correo, clave, región/comuna)
    R->>R: Valida en cliente (validaciones.ts: Módulo 11, dominio, largo)
    R->>AC: registro(datos)
    AC->>AX: authApi.registro(datos) -> POST /auth/registro
    AX->>GW: POST http://localhost:8080/api/v1/auth/registro
    GW->>MSU: lb://ms-usuarios -> AuthController.registro()
    MSU->>MSU: AuthService.registro(): RutValidatorService (Módulo 11 + dominio) + BCrypt.encode()
    MSU->>DB: INSERT INTO usuario (rol_id = 3, estado = 'Activo')
    MSU->>MSU: JwtTokenService.generarToken(...)
    MSU-->>AX: 201 Created { exito: true, token, sesion }
    AX-->>AC: Guarda JWT y sesión en localStorage + setSesion()
    AC-->>R: SweetAlert2 éxito -> navigate('/')
```

**Paso a paso técnico y dónde verlo:**
1. **Formulario Bootstrap (`forte-piano-react/src/pages/Registro.tsx`):**
   - Al montar, `useTablasMaestras()` dispara `GET /api/v1/regiones` y `GET /api/v1/comunas` hacia `ms-usuarios` (`UbicacionRolController`) para poblar los `<Form.Select>` en cascada (al cambiar `regionId`, se resetea `comunaId` y se filtran las comunas de esa región).
   - Cada `<Form.Control>` muestra feedback verde/rojo de Bootstrap mediante `isValid` / `isInvalid` y `<Form.Control.Feedback type="invalid">`.
   - Antes de llamar al backend, `handleSubmit` valida en cliente usando `src/utils/validaciones.ts` (`validarRun` con algoritmo **Módulo 11**, `validarCorreo` solo `@duoc.cl`, `@profesor.duoc.cl`, `@gmail.com`, y `validarPassword`).
2. **Contexto + Axios (`AuthContext.tsx` → `services/api.ts`):**
   - `registro()` llama a `authApi.registro(datos)` → `httpClient.post('/auth/registro', datos)`.
3. **Gateway → `ms-usuarios`:**
   - `api-gateway` (`application.yml`, ruta `ms-usuarios-route`) reenvía `/api/v1/auth/**` a `lb://ms-usuarios`.
   - En `ms-usuarios/security/SecurityConfig.java`, `POST /api/v1/auth/registro` es `.permitAll()` (público).
   - `AuthController.registro()` recibe `@Valid @RequestBody RegistroRequest` y delega en `AuthService.registro()` (`@Transactional`).
4. **Doble Validación + BCrypt + JWT (`ms-usuarios/.../service/AuthService.java`):**
   - **Nunca se confía solo en el frontend:** vuelve a validar el RUN con `RutValidatorService.validarRun()` (Módulo 11) y `validarDominioCorreo()`, verifica que no exista `run` ni `correo` en `UsuarioRepository`, encripta la contraseña con `passwordEncoder.encode()` (**BCrypt**), fuerza `rolId = 3` (Cliente) y guarda en MySQL (`fortepiano_usuarios_db.usuario`).
   - Genera un JWT con `JwtTokenService.generarToken()` y retorna `201 Created` (`AuthResponse`).
5. **Auto-login en Frontend:** `AuthContext` guarda el token (`guardarTokenJwt`) y la sesión (`guardarSesion`), actualiza el estado React y el `Navbar` muestra inmediatamente el nombre del usuario.

---

### Caso 2: Iniciar Sesión y Mantener la Sesión tras Recargar (`F5`)

1. **Login (`forte-piano-react/src/pages/Login.tsx`):**
   - El usuario ingresa correo y contraseña en `<Form.Control>` y presiona enviar.
   - `AuthContext.login(correo, password)` llama `authApi.login()` → `POST http://localhost:8080/api/v1/auth/login`.
   - `ms-usuarios` (`AuthService.login`) busca el correo con `usuarioRepository.findByCorreoIgnoreCase()`, compara el hash con `passwordEncoder.matches(passwordPlano, hashBCrypt)`, verifica que `estado == "Activo"` y devuelve `200 OK` con `{ token, sesion }`.
   - Si el rol es `1` (Admin) o `2` (Vendedor), `Login.tsx` redirige a `/admin`; si es `3` (Cliente), a `/`.
2. **Persistencia segura al apretar `F5` (`forte-piano-react/src/context/AuthContext.tsx`, líneas 69–92):**
   - Al recargar el navegador, `AuthProvider` revisa si existe un JWT en `localStorage`.
   - **No confía ciegamente en `localStorage`:** ejecuta `authApi.me()` (`GET /api/v1/auth/me`).
   - El **interceptor de Axios** adjunta `Authorization: Bearer <token>`.
   - `JwtAuthenticationFilter` (`common-security`) valida el token y coloca el `correo` como `authentication.getName()`.
   - `AuthController.obtenerMiSesion(Authentication)` consulta la BD actualizada y devuelve el `SesionDto`. Si el token expiró o fue adulterado, el backend devuelve `401`, el interceptor de Axios borra `localStorage` y dispara `fortepiano_sesion_expirada`.

---

### Caso 3: Ver el Catálogo, Filtrar Ofertas y Abrir Detalle de un Producto

1. **Carga de datos (`forte-piano-react/src/hooks/useProductos.ts` + `useApiLista.ts`):**
   - Al entrar a `/` (`Home.tsx`) o `/productos` (`Productos.tsx`), `useProductos()` llama a `productosApi.listar()` → Axios envía `GET http://localhost:8080/api/v1/productos`.
   - `api-gateway` enruta `/api/v1/productos/**` a `lb://ms-catalogo` (`:8082`).
   - En `ms-catalogo`, `SecurityConfig` permite `GET /api/v1/productos/**` como público (`permitAll()`).
   - `ProductoController.listar()` llama a `ProductoService.listar()`, que consulta `ProductoRepository.findAll()` en MySQL (`fortepiano_catalogo_db.producto`).
2. **Filtros y Render Bootstrap (`Productos.tsx` + `components/common/ProductCard.tsx`):**
   - `useProductos` expone `filtrarProductos(texto, categoriaId)` memorizado con `useCallback`, filtrando solo productos con `estado === 'Activo'`.
   - Cada instrumento se renderiza en una `<Card>` de React-Bootstrap (`ProductCard.tsx`), usando funciones puras de `src/utils/formato.ts`:
     - `tieneOfertaActiva(producto)` → muestra `<Badge>` de porcentaje de descuento y precio normal tachado (`<del>`).
     - `obtenerPrecioEfectivo(producto)` → muestra el precio promocional si hay oferta.
     - `stock <= stockCritico` → marca alerta visual de pocas unidades o agotado.
3. **Detalle (`ProductoDetalle.tsx`):**
   - Al hacer clic en un producto, navega a `/producto-detalle?codigo=PD-001`. Lee el query param con `useSearchParams()` de React Router y muestra ficha técnica, breadcrumb (`<Breadcrumb>`), selector de cantidad y botón "Añadir al carrito".

---

### Caso 4: Agregar un Producto al Carrito y Calcular IVA (19%)

1. **Disparo del evento (`ProductCard.tsx` / `ProductoDetalle.tsx`):**
   - Al hacer clic en **"Añadir al carrito"**, se invoca `agregar(producto.codigo, cantidad)` desde `useCart()`.
2. **Gestión de Estado Global (`forte-piano-react/src/context/CartContext.tsx`):**
   - El carrito NO guarda el objeto completo ni precios en `localStorage`: solo persiste `{ codigo, cantidad }` bajo la clave `fortepiano_carrito`.
   - `itemsConDetalle` cruza en memoria cada código del carrito con los productos reales traídos desde `ms-catalogo` (`GET /api/v1/productos`), calculando siempre el `subtotal = obtenerPrecioEfectivo(producto) * cantidad` con precios frescos del backend (impidiendo manipulación de precios desde `localStorage`).
   - También valida que `cantidad` no supere `producto.stock`.
   - **Cálculo tributario chileno (IVA 19%):**
     - `total` = suma de subtotales (precio bruto con IVA incluido).
     - `subtotalNeto = Math.round(total / 1.19)`
     - `iva = total - subtotalNeto`
3. **Interfaz (`/carrito` — `forte-piano-react/src/pages/Carrito.tsx`):**
   - Renderiza tabla responsiva de Bootstrap con botones `[-]` / `[+]` (`cambiarCantidad`), botón eliminar (`eliminar` con confirmación SweetAlert2) y el resumen con Subtotal Neto, IVA (19%) y Total.

---

### Caso 5: Comprar un Producto (Checkout, Pasarela Simulada y Descuento de Stock Inter-Servicio)

> **¡Este es el flujo estrella para explicar microservicios en el examen o video!** Involucra React + Axios + API Gateway + Eureka + **`ms-ventas` comunicándose con `ms-catalogo`**.

```mermaid
sequenceDiagram
    actor C as Cliente
    participant CA as Carrito.tsx + PasarelaPagoModal.tsx
    participant CC as CartContext.tsx + Axios
    participant GW as API Gateway (:8080)
    participant MSV as ms-ventas (:8083)
    participant EU as Eureka (:8761)
    participant MSC as ms-catalogo (:8082)

    C->>CA: Confirma datos de envío y elige escenario en Modal (Aprobado / Rechazado / Pendiente)
    CA->>CC: procesarPagoPasarela(datosCheckout, 'exitoso')
    CC->>GW: POST /api/v1/boletas/checkout (+ Header Authorization: Bearer JWT)
    GW->>MSV: lb://ms-ventas -> BoletaController.checkout()
    MSV->>MSV: JwtAuthenticationFilter valida JWT -> ROLE_CLIENTE / ROLE_ADMIN
    MSV->>EU: CatalogoClient resuelve http://ms-catalogo
    MSV->>MSC: GET /api/v1/productos/{codigo} (obtiene precio vigente y stock)
    MSC-->>MSV: ProductoResumenDto
    MSV->>MSV: Calcula total, subtotalNeto (total/1.19f) e IVA
    MSV->>MSC: POST /api/v1/productos/stock/descontar (propagando Header Authorization JWT)
    MSC->>MSC: ProductoService.descontarStock() @Transactional -> valida todo y resta stock en MySQL
    MSC-->>MSV: 204 No Content (o 409 Conflict si falta stock)
    MSV->>MSV: Guarda Boleta (estado='Emitida') + DetalleBoleta en fortepiano_ventas_db
    MSV-->>CC: 201 Created (BoletaResponseDto con folio correlativo)
    CC->>CC: Vacía el carrito y recarga stock de productos
    CA-->>C: Muestra boleta emitida y botón Imprimir
```

**Detalles técnicos clave que debes recordar:**
1. **Modal de Pasarela (`src/components/common/PasarelaPagoModal.tsx`):**
   - Usa `<Modal backdrop="static" centered size="lg">` de React-Bootstrap.
   - Permite elegir entre 3 escenarios: `'exitoso'`, `'rechazado'` e `'intentar_mas_tarde'`.
   - Llama al callback `onProcesarResultado`, conectado a `CartContext.procesarPagoPasarela()`, que envía `boletasApi.checkout(payload)` vía Axios.
2. **Backend `ms-ventas` (`BoletaService.checkout` con `@Transactional`):**
   - Archivo: `ms-ventas/src/main/java/cl/duoc/fortepiano/service/BoletaService.java`.
   - Consulta precios y stock real a `ms-catalogo` usando **`CatalogoClient`** (`ms-ventas/.../client/CatalogoClient.java`).
   - **¿Cómo funciona `CatalogoClient`?** Inyecta `@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder` (definido en `MsVentasApplication.java` separado del `RestClient.Builder` `@Primary` que usa Eureka internamente). Gracias a `@LoadBalanced`, `http://ms-catalogo` se traduce automáticamente a la IP/puerto real desde Eureka.
   - **Propagación del JWT:** `CatalogoClient.obtenerAuthorizationActual()` lee el header `Authorization` del `HttpServletRequest` entrante (vía `RequestContextHolder`) y lo reenvía a `ms-catalogo`.
   - **Comportamiento por escenario:**
     - `exitoso`: llama a `POST /api/v1/productos/stock/descontar` en `ms-catalogo` (atómico con `@Transactional`: primero valida que TODOS los productos tengan stock suficiente; si alguno falla lanza `409 Conflict` y no descuenta nada) y guarda la boleta en estado **`Emitida`**.
     - `rechazado` / `intentar_mas_tarde`: **NO** descuenta stock y guarda la boleta como **`Rechazada`** o **`Pendiente`**.

---

### Caso 6: Ver "Mis Boletas", Imprimir, Reintentar Pago y Anular Boleta

1. **Historial del Cliente (`/mis-boletas` — `MisBoletas.tsx`):**
   - Usa `useBoletas()` → `boletasApi.misBoletas(sesion.run, sesion.correo)` → `GET /api/v1/boletas/mis-boletas`.
   - `ms-ventas` (`SecurityConfig`) autoriza a `ROLE_CLIENTE` y `ROLE_ADMIN`, y `BoletaService.misBoletas()` devuelve las órdenes ordenadas por folio descendente.
2. **Comprobante Imprimible (`src/utils/impresion.ts`):**
   - Genera un documento HTML limpio con el desglose tributario (Neto, IVA 19%, Total), ítems y datos de despacho listo para imprimir o guardar como PDF desde el navegador.
3. **Reintentar Pago (`PUT /api/v1/boletas/{id}/reintentar-pago`):**
   - Solo permitido si la boleta está `Pendiente` o `Rechazada` (si ya está `Emitida` o `Anulada`, `BoletaService` responde `409 Conflict`).
   - Al resultar `exitoso`, llama a `catalogoClient.descontarStock(...)` y pasa el estado a `Emitida`.
4. **Anular Boleta (`AdminBoletas.tsx` → `PUT /api/v1/boletas/{id}/anular`):**
   - Exclusivo de **`ROLE_ADMIN`**.
   - Verifica que la boleta esté `Emitida`, llama a `catalogoClient.reponerStock(cantidades)` (`POST /api/v1/productos/stock/reponer` en `ms-catalogo`) para **devolver las unidades al inventario** y marca la boleta como `Anulada`.

---

### Caso 7: Leer el Blog Musical y Enviar Mensaje de Contacto

1. **Leer el Blog (`Blog.tsx` y `BlogDetalle.tsx` → `ms-contenido`):**
   - `Blog.tsx` usa `useNoticias()` → `noticiasApi.listar()` → `GET /api/v1/noticias` → Gateway → `lb://ms-contenido` (`:8084`).
   - `NoticiaController` consulta `NoticiaService` → `NoticiaRepository` (`fortepiano_contenido_db.noticia`).
   - Cada artículo se muestra en `<NewsCard>` (React-Bootstrap `<Card>`). Al hacer clic en "Leer más", navega a `/blog/:slug` (`BlogDetalle.tsx`), que consulta `GET /api/v1/noticias/{slug}` y renderiza la lista ordenada de párrafos (`@ElementCollection` en `Noticia.java`).
2. **Enviar Mensaje de Contacto (`Contacto.tsx` → `ms-contenido`):**
   - Formulario React-Bootstrap (`<Form noValidate>`) con validación cliente (`nombre <= 100`, `correo` con dominio válido, `comentario <= 500`).
   - Al enviar, llama `contactosApi.enviar(...)` → `POST /api/v1/contactos` (público en `ms-contenido/SecurityConfig`).
   - `ContactoService.registrarContacto()` revalida dominio y longitud en backend, asigna fecha y guarda en `fortepiano_contenido_db.mensaje_contacto` retornando `201 Created`.
   - En la bandeja administrativa (`GET /api/v1/contactos`), solo pueden leer los mensajes los roles `ROLE_ADMIN` y `ROLE_VENDEDOR`.

---

### Caso 8: Panel Administrativo (RBAC, Dashboard y Editar Producto)

1. **Doble Protección por Roles (Frontend + Backend):**
   - **Frontend (`src/App.tsx` + `src/components/common/RutaProtegida.tsx`):**
     - Rutas compartidas Admin + Vendedor (`/admin`, `/admin/productos`, `/admin/boletas`): `<RutaProtegida rolesPermitidos={[1, 2]} />`.
     - Rutas exclusivas Admin (`/admin/productos/form`, `/admin/categorias`, `/admin/reportes`, `/admin/usuarios`, `/admin/usuarios/form`): `<RutaProtegida rolesPermitidos={[1]} />`.
     - Si el usuario no tiene el rol, muestra SweetAlert2 `"Acceso restringido"` y redirige.
   - **Backend (Seguridad real en cada microservicio):**
     - Aunque alguien intente saltarse React y usar Postman/curl, cada `SecurityConfig` verifica el rol del JWT en el servidor y devuelve `403 Forbidden` si no corresponde.
2. **Dashboard Estadístico (`AdminDashboard.tsx` → `GET /api/v1/dashboard/resumen`):**
   - `DashboardController` en `ms-ventas` llama a `DashboardService.obtenerResumen()`.
   - **Consolidación entre microservicios:** combina `boletaRepository.findAll()` (de `fortepiano_ventas_db`) con `catalogoClient.listarProductos()` (llamada en vivo vía Eureka a `ms-catalogo`).
   - Calcula: `ventasTotales` (solo boletas `Emitida`), `cantidadPedidos`, `unidadesVendidas`, porcentajes por estado, Top 5 productos más vendidos, Top 6 mayor stock y alertas de stock crítico (`CRITICO` si `stock <= stockCritico`, `AGOTADO` si `stock == 0`).
3. **Editar un Producto (`AdminProductos.tsx` → `AdminProductoForm.tsx` → `ms-catalogo`):**
   - Al hacer clic en el botón editar, navega a `/admin/productos/form?codigo=PD-001`.
   - `AdminProductoForm.tsx` lee `codigoParam`, muestra `<Spinner>` mientras carga el producto desde memoria o directamente vía `productosApi.obtener(codigoParam)` (`GET /api/v1/productos/PD-001`).
   - Al guardar, llama a `guardarProducto(productoGuardar, esEdicion)` → Axios envía `PUT /api/v1/productos/PD-001` con el JWT de Admin.
   - `ms-catalogo` (`ProductoService.actualizar`) valida que la categoría exista, recalcula `precioOferta` si hay descuento y guarda en `fortepiano_catalogo_db`.

---

## 5. Mapa Rápido: ¿Dónde Está Cada Cosa?

| Si te preguntan por... | Frontend (`forte-piano-react`) | Backend (`forte-piano-backend`) |
| :--- | :--- | :--- |
| **Configuración de Axios e interceptores** | `src/services/api.ts` | — |
| **Rutas de React y protección por roles** | `src/App.tsx`, `src/components/common/RutaProtegida.tsx` | `*/security/SecurityConfig.java` |
| **Generación y validación JWT Stateless** | `src/context/AuthContext.tsx` | `common-security/.../JwtTokenService.java`, `JwtAuthenticationFilter.java` |
| **Encriptación de contraseñas (BCrypt)** | — *(nunca en cliente)* | `ms-usuarios/.../SecurityConfig.java` (`BCryptPasswordEncoder`), `AuthService.java` |
| **Validación RUN Módulo 11** | `src/utils/validaciones.ts` | `ms-usuarios/.../service/RutValidatorService.java` |
| **Registro de servicios (Eureka)** | — | `eureka-server/.../EurekaServerApplication.java`, `application.yml` |
| **Enrutamiento y CORS del API Gateway** | — | `api-gateway/src/main/resources/application.yml`, `gateway/config/CorsConfig.java` |
| **Swagger UI unificado (los 4 MS)** | — | `api-gateway/src/main/resources/application.yml` (`http://localhost:8080/swagger-ui.html`) |
| **Carrito y cálculo IVA 19% (`1.19f`)** | `src/context/CartContext.tsx`, `src/pages/Carrito.tsx` | `ms-ventas/.../service/BoletaService.java` |
| **Pasarela simulada (3 estados)** | `src/components/common/PasarelaPagoModal.tsx` | `ms-ventas/.../service/BoletaService.java` |
| **Comunicación `ms-ventas` → `ms-catalogo`** | — | `ms-ventas/.../client/CatalogoClient.java`, `MsVentasApplication.java` |
| **Descuento y reposición atómica de stock** | — | `ms-catalogo/.../service/ProductoService.java` (`descontarStock`, `reponerStock`) |
| **Dashboard KPIs en tiempo real** | `src/pages/admin/AdminDashboard.tsx` | `ms-ventas/.../service/DashboardService.java` |
| **Blog y Contacto** | `src/pages/Blog.tsx`, `BlogDetalle.tsx`, `Contacto.tsx` | `ms-contenido/.../NoticiaController.java`, `ContactoController.java` |
| **Datos iniciales (Seeders)** | — *(prohibido en localStorage)* | `UsuariosSeeder`, `CatalogoSeeder`, `BoletasSeeder`, `ContenidoSeeder` |
| **Pruebas automatizadas (66 tests)** | `src/__tests__/*.spec.tsx` (7 tests Karma/Jasmine) | `ms-*/src/test/java/.../*Test.java` (59 tests JUnit 5 + Mockito) |

---

## 6. Banco de Preguntas Típicas de Quiz / Defensa Oral

1. **¿Por qué usamos Axios en lugar de `fetch`?**  
   Porque Axios permite crear una instancia centralizada (`axios.create`) con **interceptores de request y response** para inyectar el JWT automáticamente, parsear JSON sin llamadas manuales a `.json()`, lanzar errores automáticamente en códigos HTTP 4xx/5xx y manejar la expiración de sesión (`401`) en un solo lugar.

2. **¿Qué función cumple el API Gateway (`:8080`)?**  
   Es el punto de entrada único para el frontend. Oculta los puertos internos (`8081`–`8084`), enruta dinámicamente mediante `lb://<nombre-servicio>` consultando a Eureka, centraliza **CORS** (evitando encabezados duplicados) y expone **Swagger UI unificado** para los 4 microservicios.

3. **¿Para qué sirve Eureka Server (`:8761`)?**  
   Es el servidor de *Service Discovery*. Cada microservicio se registra al arrancar con su nombre lógico (`ms-usuarios`, `ms-catalogo`, `ms-ventas`, `ms-contenido`). Así ni el Gateway ni `ms-ventas` necesitan IP/puertos fijos en duro y pueden balancear carga automáticamente.

4. **¿Cómo valida el rol un microservicio como `ms-catalogo` si no tiene acceso a la tabla `usuario`?**  
   Mediante **JWT Stateless** en el módulo compartido `common-security`. Cuando `ms-usuarios` emite el token, incluye `rolId` en los claims firmados con `jwt.secret`. `JwtAuthenticationFilter` verifica la firma criptográfica y reconstruye `ROLE_ADMIN`, `ROLE_VENDEDOR` o `ROLE_CLIENTE` directamente en memoria.

5. **¿Qué ocurre si falla la compra por falta de stock cuando hay 2 productos en el carrito?**  
   En `ms-catalogo`, `ProductoService.descontarStock()` está anotado con `@Transactional` y valida el stock de **todos** los ítems antes de descontar cualquiera. Si uno no tiene stock suficiente, lanza `409 Conflict` (`ResponseStatusException`), no se descuenta ningún producto y `ms-ventas` no emite la boleta.

6. **¿Por qué `MsVentasApplication` define dos beans de `RestClient.Builder` (`@Primary` y `@LoadBalanced`)?**  
   Porque en Spring Boot 4 el cliente de Eureka usa `RestClient.Builder` internamente para hablar con `http://localhost:8761/eureka/`. Si el único bean fuera `@LoadBalanced`, Eureka intentaría buscar un microservicio llamado `"localhost"` y fallaría. Con `@Primary` (normal) para Eureka y `@Qualifier("loadBalancedRestClientBuilder")` para `CatalogoClient`, ambos conviven sin conflictos.

7. **¿Por qué `localStorage` solo guarda carrito, sesión y JWT y no los productos o boletas?**  
   Por arquitectura Fullstack y *Database-per-Service*: la fuente de verdad son las 4 bases de datos MySQL. De hecho, el test `5-entorno.spec.ts` en el frontend verifica automáticamente que no existan datos de dominio sembrados en `localStorage`.

8. **¿Qué diferencia hay entre `401 Unauthorized` y `403 Forbidden` en nuestra API?**  
   - `401`: el cliente no está autenticado (falta token, token expirado o credenciales de login erróneas).
   - `403`: el cliente sí está autenticado con un JWT válido, pero su rol no tiene permiso para esa operación (ej. un Cliente o Vendedor intentando llamar a `GET /api/v1/usuarios` o `PUT /api/v1/boletas/{id}/anular`).

9. **¿Qué pasa si se anula una boleta emitida?**  
   Solo un `ADMIN` puede llamar a `PUT /api/v1/boletas/{id}/anular`. `ms-ventas` verifica que el estado actual sea `Emitida`, llama por Eureka a `POST /api/v1/productos/stock/reponer` en `ms-catalogo` (propagando su JWT de Admin) para restaurar las unidades en MySQL y cambia el estado de la boleta a `Anulada`.

10. **¿Cómo se calcula el IVA en Chile dentro de la aplicación?**  
    Los precios publicados incluyen IVA (19%). Por eso tanto en `CartContext.tsx` como en `BoletaService.java` se calcula `subtotalNeto = Math.round(total / 1.19f)` y `iva = total - subtotalNeto`, garantizando que `subtotalNeto + iva === total` sin errores de redondeo.
