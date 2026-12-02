# Duoc UC — Escuela de Informática y Telecomunicaciones
## Especificación de Requisitos de Software (ERS)

**Proyecto:** Forte & Piano — Plataforma E-Commerce de Instrumentos Musicales  
**Estándar:** Conforme a IEEE 830-1998  
**Revisión:** 3.0 (Arquitectura de Microservicios Spring Cloud + Eureka + API Gateway + Axios)  
**Fecha:** Diciembre 2026  
**Asignatura:** Desarrollo Fullstack II (`DSY1104`) — Entrega Final  

---

### Ficha del Documento

| Fecha | Revisión | Autor | Modificación |
| :--- | :---: | :--- | :--- |
| 07/09/2026 | 1.0 | Equipo de Desarrollo Duoc UC | Creación inicial del documento ERS bajo estándar IEEE 830 (Frontend HTML5/JS/localStorage). |
| 22/11/2026 | 2.0 | Patricio Céspedes, Daniel Aedo, Angelo Ponce | Migración hacia arquitectura Fullstack monolítica con Spring Boot 4, Java 21, MySQL, Spring Security + JWT y React + TypeScript. |
| 01/12/2026 | 3.0 | Patricio Céspedes, Daniel Aedo, Angelo Ponce | **Evolución a Arquitectura de Microservicios**: Refactorización a proyecto **Maven Multi-Módulo** con **Netflix Eureka Server (`:8761`)**, **Spring Cloud Gateway WebMVC (`:8080`)** con CORS centralizado, librería **`common-security`** (JWT Stateless), **4 microservicios independientes** (`ms-usuarios`, `ms-catalogo`, `ms-ventas`, `ms-contenido`) con patrón *Database-per-Service* en MySQL, comunicación inter-servicio balanceada (`@LoadBalanced RestClient`) y migración del frontend React de `fetch` a **Axios** con interceptores HTTP. |

**Documento validado por las partes:**

| Por el Cliente / Docente Evaluador | Por el Equipo Suministrador / Desarrolladores |
| :--- | :--- |
| **Firma:** ___________________________<br>**Nombre:** Docente Evaluador DSY1104<br>**Institución:** Duoc UC | **Firma:** ___________________________<br>**Nombre:** Patricio Céspedes (`ms-usuarios`, `common-security`, `eureka-server`, `api-gateway`, Axios)<br>**Nombre:** Daniel Aedo (`ms-catalogo`, `ms-ventas`: Catálogo, Ofertas, Checkout y Boletas)<br>**Nombre:** Angelo Ponce (`ms-contenido`, Dashboard Estadístico, Swagger y QA) |

---

## 1. Introducción

El presente documento formaliza la **Especificación de Requisitos de Software (ERS) Versión 3.0** para la plataforma de comercio electrónico **Forte & Piano**, elaborada conforme al estándar **IEEE 830-1998**. Define los requisitos funcionales, no funcionales, reglas de negocio, topología de microservicios e interfaces técnicas de la solución distribuida.

### 1.1. Propósito
Establecer de manera formal, trazable y sin ambigüedades los requerimientos que rigen la plataforma **Forte & Piano** bajo una arquitectura distribuida de microservicios (Frontend SPA en **React + TypeScript + Axios**, **API Gateway + Eureka Server** y **4 Microservicios Spring Boot 4 / Java 21** con bases de datos MySQL dedicadas).

Dirigido a:
- **Docentes y evaluadores de la asignatura DSY1104:** Verificación de cumplimiento funcional, arquitectónico y de integración.
- **Equipo de desarrollo Fullstack:** Referencia normativa de contratos REST, seguridad stateless y persistencia.
- **Administradores del sistema:** Operación del ecosistema de microservicios, descubrimiento en Eureka y control de inventario/ventas.

### 1.2. Ámbito del Sistema
**Nombre del Sistema:** Forte & Piano — E-Commerce de Pianos, Teclados y Accesorios Musicales.

#### Lo que el sistema HACE:
- Implementa un **ecosistema de microservicios desacoplados** gestionado como proyecto Maven Multi-Módulo con **Spring Boot 4.1.3**, **Java 21** y **Spring Cloud 2025.1.5**.
- Registra y descubre dinámicamente todas las instancias mediante **Netflix Eureka Server** (`http://localhost:8761`).
- Centraliza el acceso externo del frontend en un **API Gateway** (**Spring Cloud Gateway WebMVC** en `http://localhost:8080`) con balanceo lógico `lb://` y políticas **CORS centralizadas** exclusivamente para `http://localhost:5173`.
- Implementa el patrón **Database-per-Service** en MySQL 8.x con 4 esquemas independientes creados automáticamente (`fortepiano_usuarios_db`, `fortepiano_catalogo_db`, `fortepiano_ventas_db`, `fortepiano_contenido_db`).
- Provee seguridad **JWT Stateless** compartida (`common-security`): `ms-usuarios` autentica con **BCrypt** y emite tokens firmados HMAC-SHA256 incluyendo el claim `rolId`; cada microservicio valida el token localmente y reconstruye el perfil **RBAC** (`ROLE_ADMIN`, `ROLE_VENDEDOR`, `ROLE_CLIENTE`) sin acoplarse a la BD de usuarios.
- Conecta el frontend **React 18 + TypeScript + Vite** exclusivamente mediante **Axios** (`httpClient`) con interceptores de solicitud (inyección automática del header `Authorization: Bearer`) y respuesta (normalización de errores y control de expiración de sesión).
- Gestiona comunicación inter-servicio balanceada vía Eureka (`ms-ventas` → `ms-catalogo` mediante `@LoadBalanced RestClient` con propagación de JWT) para consultar precios, descontar stock atómicamente en checkout/reintento, reponer stock en anulaciones y alimentar el Dashboard estadístico.
- Valida el **RUN chileno mediante algoritmo Módulo 11** y restringe correos a dominios autorizados (`@duoc.cl`, `@profesor.duoc.cl`, `@gmail.com`).
- Expone documentación **OpenAPI 3 / Swagger UI** en cada microservicio de dominio.

#### Lo que el sistema NO HACE:
- No procesa cargos monetarios reales en pasarelas bancarias externas de producción; emplea una pasarela bancaria simulada transaccional (`exitoso`, `rechazado`, `intentar_mas_tarde`).
- No ejecuta logística física real de despacho (registra modalidad y dirección de entrega para trazabilidad comercial).

### 1.3. Definiciones, Acrónimos y Abreviaturas
- **ERS:** Especificación de Requisitos de Software (IEEE 830).
- **API Gateway:** Puerta de enlace única que recibe las peticiones del cliente, aplica CORS y enruta hacia los microservicios internos vía `lb://`.
- **Service Discovery (Eureka):** Servidor de registro dinámico que mantiene la ubicación y estado (`UP`/`DOWN`) de cada microservicio.
- **Database-per-Service:** Patrón donde cada microservicio es dueño exclusivo de su esquema de base de datos.
- **JWT Stateless:** Token RFC 7519 autofirmado cuya verificación de identidad y rol ocurre en memoria sin sesiones de servidor ni consultas a otros servicios.
- **Axios:** Cliente HTTP basado en promesas utilizado en React con soporte nativo para interceptores de request/response.
- **RBAC:** Role-Based Access Control (`1: Administrador`, `2: Vendedor`, `3: Cliente`).
- **RUN / Módulo 11:** Identificador nacional chileno validado matemáticamente con dígito verificador.
- **ACID:** Atomicidad, Consistencia, Aislamiento y Durabilidad en transacciones `@Transactional`.

### 1.4. Referencias
- Estándar IEEE 830-1998: *IEEE Recommended Practice for Software Requirements Specifications*.
- Pauta de Evaluación `DSY1104`: *Desarrollo Fullstack II — Duoc UC*.
- Spring Boot `4.1.3`, Spring Security `7`, Spring Cloud `2025.1.5` (Netflix Eureka + Gateway WebMVC).
- Documentación oficial de Axios y OpenAPI 3 / SpringDoc.

### 1.5. Visión General del Documento
La **Sección 1** establece propósito y alcance; la **Sección 2** describe la arquitectura distribuida de microservicios, perfiles de usuario y restricciones; y la **Sección 3** especifica interfaces, requisitos funcionales (`RF01`–`RF18`), requisitos no funcionales y matriz de trazabilidad.

---

## 2. Descripción General

### 2.1. Perspectiva del Producto (Arquitectura de Microservicios)
**Forte & Piano** opera bajo una arquitectura distribuida de microservicios con registro centralizado y puerta de enlace única:

```mermaid
flowchart LR
    FE["Frontend SPA\nReact 18 + TypeScript\nCliente HTTP Axios\n:5173"] -->|HTTP REST + JWT Bearer| GW["API Gateway\nSpring Cloud Gateway WebMVC\nCORS Centralizado\n:8080"]
    GW -.->|Discovery| EU["Eureka Server\nService Registry\n:8761"]

    GW -->|lb://ms-usuarios| MSU["ms-usuarios (:8081)\nAuth JWT, Usuarios,\nRoles, Regiones, Comunas"]
    GW -->|lb://ms-catalogo| MSC["ms-catalogo (:8082)\nProductos, Categorías,\nOfertas y Stock"]
    GW -->|lb://ms-ventas| MSV["ms-ventas (:8083)\nBoletas, Checkout,\nPasarela y Dashboard"]
    GW -->|lb://ms-contenido| MSN["ms-contenido (:8084)\nBlog Musical y\nContacto"]

    MSV -->|"@LoadBalanced RestClient\n(Eureka + JWT)"| MSC

    MSU --> DBU[("MySQL\nfortepiano_usuarios_db")]
    MSC --> DBC[("MySQL\nfortepiano_catalogo_db")]
    MSV --> DBV[("MySQL\nfortepiano_ventas_db")]
    MSN --> DBN[("MySQL\nfortepiano_contenido_db")]
```

### 2.2. Topología de Módulos del Backend

| Módulo Maven | Puerto | Base de Datos MySQL | Prefijos Enrutados en Gateway (`:8080`) | Responsabilidad Principal |
| :--- | :---: | :--- | :--- | :--- |
| **`eureka-server`** | `8761` | — | Panel en `http://localhost:8761` | Registro y descubrimiento dinámico de microservicios. |
| **`api-gateway`** | `8080` | — | `/api/v1/**` | Enrutamiento balanceado `lb://` y CORS centralizado. |
| **`common-security`** | *(lib)* | — | — | `JwtTokenService`, `JwtAuthenticationFilter` stateless y `ApiErrorDto`. |
| **`ms-usuarios`** | `8081` | `fortepiano_usuarios_db` | `/api/v1/auth/**`, `/usuarios/**`, `/roles/**`, `/regiones/**`, `/comunas/**` | Identidad, BCrypt, emisión JWT, validación RUN Módulo 11, CRUD usuarios y tablas maestras. |
| **`ms-catalogo`** | `8082` | `fortepiano_catalogo_db` | `/api/v1/productos/**`, `/categorias/**` | Catálogo de instrumentos, categorías, ofertas y ajuste atómico de stock. |
| **`ms-ventas`** | `8083` | `fortepiano_ventas_db` | `/api/v1/boletas/**`, `/dashboard/**` | Checkout con pasarela simulada, historial de boletas, reintento/anulación y KPIs. |
| **`ms-contenido`** | `8084` | `fortepiano_contenido_db` | `/api/v1/noticias/**`, `/contactos/**` | Blog musical y bandeja de contacto. |

### 2.3. Características de los Usuarios y Roles (RBAC)

| Rol / Perfil | Nivel Técnico | Permisos y Responsabilidades |
| :--- | :--- | :--- |
| **Administrador (`rolId=1`)** | Técnico / Gestión integral | Acceso total: CRUD de usuarios (`ms-usuarios`), CRUD de productos y categorías (`ms-catalogo`), anulación de boletas con reposición de stock (`ms-ventas` → `ms-catalogo`), bandeja de contactos (`ms-contenido`) y Dashboard analítico. |
| **Vendedor (`rolId=2`)** | Comercial / Operativo | Consulta de catálogo/stock, seguimiento de todas las boletas, bandeja de contactos y acceso al Dashboard estadístico. Restringido para crear/editar/eliminar productos, categorías, usuarios o anular boletas. |
| **Cliente (`rolId=3`)** | Usuario final | Exploración de tienda, carrito persistente, ejecución de Checkout, consulta de historial propio (`/boletas/mis-boletas`), reintento de pago y actualización de perfil. |
| **Público / Invitado** | Sin autenticar | Exploración de catálogo y ofertas, lectura de blog, envío de formulario de contacto, inicio de sesión y registro. |

### 2.4. Restricciones del Sistema
- **Stack Tecnológico:** Java 21 LTS, Spring Boot `4.1.3`, Spring Cloud `2025.1.5`, React 18, TypeScript, Vite y **Axios**.
- **Persistencia Desacoplada:** Datos de negocio almacenados exclusivamente en 4 esquemas MySQL (sin sembrar entidades de negocio en `localStorage`, el cual solo almacena el carrito local, la sesión y el JWT).
- **Seguridad Stateless:** Sin estado de sesión en servidor (`SessionCreationPolicy.STATELESS`); toda ruta protegida requiere `Authorization: Bearer <jwt>`.
- **CORS Único:** Declarado únicamente en `api-gateway` (orígenes `http://localhost:5173` y `http://127.0.0.1:5173`) para prevenir duplicación de cabeceras.

### 2.5. Suposiciones y Dependencias
- Servidor MySQL 8.x activo en `localhost:3306` con permisos de creación automática de esquemas (`createDatabaseIfNotExist=true`).
- Entorno Java 21+ JDK y Node.js 18+ disponibles para compilación y ejecución local.

---

## 3. Requisitos Específicos

### 3.1. Requisitos Comunes de las Interfaces
- **Frontend SPA:** Interfaz responsiva (Bootstrap 5 + React Bootstrap + SweetAlert2) conectada al API Gateway mediante instancia centralizada `httpClient` de **Axios** (`src/services/api.ts`) con interceptores de JWT y normalización de errores (`ApiError`).
- **Protocolos Backend:** HTTP/1.1 RESTful con payloads JSON UTF-8, descubrimiento Eureka, balanceo Spring Cloud LoadBalancer y documentación OpenAPI 3 / Swagger UI.

### 3.2. Requisitos Funcionales Detallados

#### RF01: Inicialización y Sembrado Autónomo de Datos (Seeders por Microservicio)
Cada microservicio siembra automáticamente sus datos iniciales si su base de datos está vacía:
- `ms-usuarios` (`UsuariosSeeder`): 3 Roles, 3 Regiones, 7 Comunas y 4 usuarios semilla (`admin@gmail.com`, `vendedor@gmail.com`, `camila@gmail.com`, `diego@duoc.cl`) con hash BCrypt.
- `ms-catalogo` (`CatalogoSeeder`): 6 Categorías y 8 Productos (4 con oferta activa).
- `ms-ventas` (`BoletasSeeder`): 5 Boletas históricas (`Emitida`, `Pendiente`, `Rechazada`) con sus ítems.
- `ms-contenido` (`ContenidoSeeder`): 3 Artículos completos del blog musical.

#### RF02: Registro de Nuevos Clientes (`ms-usuarios`)
`POST /api/v1/auth/registro` crea cuentas con `rolId = 3`, validando RUN chileno con **algoritmo Módulo 11**, lista blanca de dominios (`@duoc.cl`, `@profesor.duoc.cl`, `@gmail.com`), unicidad de RUN/correo y cifrado BCrypt. Retorna `201 Created` con token JWT y sesión.

#### RF03: Autenticación y Emisión de JWT (`ms-usuarios`)
`POST /api/v1/auth/login` verifica correo, estado `Activo` y hash BCrypt. Emite token JWT HMAC-SHA256 válido por 24 horas con claims `sub` (correo), `run`, `nombre`, `apellidos` y `rolId`.

#### RF04: Recuperación de Sesión Activa (`ms-usuarios`)
`GET /api/v1/auth/me` retorna los datos actualizados del usuario autenticado desde su token Bearer para mantener sesión ante recargas (`F5`).

#### RF05: Actualización de Perfil (`ms-usuarios`)
`PUT /api/v1/auth/perfil` permite al usuario autenticado actualizar nombre, apellidos, correo, región, comuna y dirección.

#### RF06: Mantenimiento CRUD de Usuarios (`ms-usuarios` — Exclusivo Admin)
Endpoints `/api/v1/usuarios` (`GET`, `GET /{run}`, `POST`, `PUT /{run}`, `DELETE /{run}`) restringidos a `ROLE_ADMIN`, con validación Módulo 11 y encriptación BCrypt.

#### RF07: Consulta de Catálogo y Ofertas Dinámicas (`ms-catalogo`)
`GET /api/v1/productos` (con filtros `?texto=`, `?categoriaId=`, `?enOferta=`) y `GET /api/v1/productos/{codigo}` permiten consultar instrumentos activos y sus precios promocionales calculados con `precioOferta = round(precio * (1 - porcentajeDescuento / 100))`.

#### RF08: Mantenimiento CRUD de Productos, Categorías y Stock (`ms-catalogo`)
- `POST/DELETE /api/v1/categorias` y `POST/PUT/DELETE /api/v1/productos` exclusivos de `ROLE_ADMIN`.
- Endpoints de inventario atómico `POST /api/v1/productos/stock/descontar` (`ROLE_CLIENTE`/`ROLE_ADMIN`) y `POST /api/v1/productos/stock/reponer` (`ROLE_ADMIN`) invocados por `ms-ventas`.

#### RF09: Checkout Transaccional y Pasarela Simulada (`ms-ventas` → `ms-catalogo`)
`POST /api/v1/boletas/checkout` consulta productos vigentes a `ms-catalogo`, calcula desglose tributario chileno (`subtotalNeto = round(total / 1.19f)` e `iva = total - subtotalNeto`) y procesa los 3 escenarios:
1. `exitoso`: valida stock, invoca `ms-catalogo` (`/stock/descontar`) propagando el JWT y emite boleta en estado `Emitida`.
2. `rechazado`: registra boleta en estado `Rechazada` sin descontar inventario.
3. `intentar_mas_tarde`: registra boleta en estado `Pendiente` sin descontar inventario.

#### RF10: Historial y Supervisión de Boletas (`ms-ventas`)
`GET /api/v1/boletas/mis-boletas` (Cliente/Admin), `GET /api/v1/boletas` (Admin/Vendedor) y `GET /api/v1/boletas/{id}` con detalle de ítems y datos de envío.

#### RF11: Reintento de Pago (`ms-ventas` → `ms-catalogo`)
`PUT /api/v1/boletas/{id}/reintentar-pago` permite reintentar boletas en estado `Pendiente` o `Rechazada`. Al aprobarse, descuenta stock en `ms-catalogo` y cambia estado a `Emitida`.

#### RF12: Anulación de Boletas con Reposición de Stock (`ms-ventas` → `ms-catalogo`)
`PUT /api/v1/boletas/{id}/anular` (exclusivo `ROLE_ADMIN`) anula boletas `Emitida` e invoca `POST /api/v1/productos/stock/reponer` en `ms-catalogo` para devolver el inventario.

#### RF13: Blog de Noticias Musicales (`ms-contenido`)
`GET /api/v1/noticias` y `GET /api/v1/noticias/{slug}` entregan artículos públicos con sus párrafos ordenados.

#### RF14: Formulario y Bandeja de Contacto (`ms-contenido`)
`POST /api/v1/contactos` (público, valida dominio de correo y máximo 500 caracteres) y `GET /api/v1/contactos` (restringido a `ROLE_ADMIN`/`ROLE_VENDEDOR`).

#### RF15: Dashboard Estadístico Consolidado (`ms-ventas` → `ms-catalogo`)
`GET /api/v1/dashboard/resumen` (Admin/Vendedor) combina las boletas de `fortepiano_ventas_db` con el inventario en vivo obtenido vía Eureka desde `ms-catalogo`, calculando ventas totales, total de pedidos, unidades vendidas, distribución porcentual por estado, top 5 más vendidos, top 6 mayor stock y alertas de stock crítico (`CRITICO` / `AGOTADO`).

#### RF16: Documentación Interactiva OpenAPI 3 / Swagger UI
Cada microservicio expone `/v3/api-docs` y `/swagger-ui.html` con soporte de autenticación Bearer JWT.

#### RF17: Service Discovery (Eureka) y API Gateway Centralizado
`eureka-server` (`:8761`) mantiene el registro de las instancias activas; `api-gateway` (`:8080`) resuelve dinámicamente `lb://ms-usuarios`, `lb://ms-catalogo`, `lb://ms-ventas` y `lb://ms-contenido`, centralizando CORS y encabezados de autorización.

#### RF18: Comunicación Inter-Servicio Balanceada con Propagación de Seguridad
`ms-ventas` utiliza `CatalogoClient` respaldado por `@LoadBalanced RestClient.Builder` (diferenciado del `RestClient.Builder` `@Primary` de Eureka) para resolver `http://ms-catalogo` vía Eureka propagando el encabezado `Authorization: Bearer <jwt>` de la solicitud original.

---

### 3.3. Requisitos No Funcionales (Atributos de Calidad)

- **Rendimiento:** Lecturas vía Gateway `< 150 ms`; transacciones compuestas inter-servicio (`checkout` / `anular`) `< 350 ms`; pool de conexiones **HikariCP** dedicado por microservicio.
- **Seguridad:** Hash **BCrypt**, JWT firmado HMAC-SHA256 validado stateless en `common-security`, autorización RBAC por microservicio, CORS centralizado en `api-gateway` y consultas parametrizadas Spring Data JPA contra SQL Injection.
- **Fiabilidad y Pruebas:** Transacciones `@Transactional` ACID en cada servicio y batería automatizada de **66 pruebas aprobadas (0 fallos)**: **59 pruebas JUnit 5 + Mockito** en los 4 microservicios (con reporte JaCoCo) + **7 pruebas Karma/Jasmine** en React.
- **Escalabilidad y Mantenibilidad:** Proyecto Maven Multi-Módulo con separación estricta de dominios, bases de datos independientes y balanceo de carga cliente vía Spring Cloud LoadBalancer.
- **Portabilidad:** Ejecutable en cualquier sistema con Java 21+ JDK y scripts PowerShell de orquestación (`scripts/start-microservices.ps1` y `scripts/stop-microservices.ps1`).

---

### 3.4. Matriz de Trazabilidad: Requisitos vs. Microservicio vs. Endpoints vs. Roles

| ID Req. | Microservicio | Endpoint(s) en API Gateway (`:8080`) | Método(s) | Rol Permitido |
| :---: | :--- | :--- | :---: | :--- |
| **RF01** | Todos | *Seeders automáticos al arrancar* | — | Sistema |
| **RF02** | `ms-usuarios` | `/api/v1/auth/registro` | POST | Público |
| **RF03** | `ms-usuarios` | `/api/v1/auth/login` | POST | Público |
| **RF04** | `ms-usuarios` | `/api/v1/auth/me` | GET | Admin, Vendedor, Cliente |
| **RF05** | `ms-usuarios` | `/api/v1/auth/perfil` | PUT | Admin, Vendedor, Cliente |
| **RF06** | `ms-usuarios` | `/api/v1/usuarios/**` | GET/POST/PUT/DELETE | Administrador |
| **RF07** | `ms-catalogo` | `/api/v1/productos/**`, `/api/v1/categorias/**` | GET | Público |
| **RF08** | `ms-catalogo` | `/api/v1/productos/**`, `/api/v1/categorias/**` | POST/PUT/DELETE | Administrador |
| **RF08** | `ms-catalogo` | `/api/v1/productos/stock/descontar`, `/reponer` | POST | Cliente/Admin (descontar), Admin (reponer) |
| **RF09** | `ms-ventas` → `ms-catalogo` | `/api/v1/boletas/checkout` | POST | Cliente, Administrador |
| **RF10** | `ms-ventas` | `/api/v1/boletas/mis-boletas`, `/api/v1/boletas/**` | GET | Cliente (propias), Admin/Vendedor (todas) |
| **RF11** | `ms-ventas` → `ms-catalogo` | `/api/v1/boletas/{id}/reintentar-pago` | PUT | Cliente, Administrador |
| **RF12** | `ms-ventas` → `ms-catalogo` | `/api/v1/boletas/{id}/anular` | PUT | Administrador |
| **RF13** | `ms-contenido` | `/api/v1/noticias/**` | GET | Público |
| **RF14** | `ms-contenido` | `/api/v1/contactos` | POST (Público) / GET (Admin, Vendedor) | Público / Admin, Vendedor |
| **RF15** | `ms-ventas` → `ms-catalogo` | `/api/v1/dashboard/resumen` | GET | Administrador, Vendedor |
| **RF16** | Todos los MS | `/swagger-ui.html`, `/v3/api-docs` | GET | Público / Evaluadores |
| **RF17** | `eureka-server`, `api-gateway` | `http://localhost:8761`, `http://localhost:8080/api/v1/**` | Todos | Infraestructura Cloud |
| **RF18** | `ms-ventas` → `ms-catalogo` | `http://ms-catalogo/api/v1/productos/**` | GET / POST | Inter-servicio (JWT propagado) |
