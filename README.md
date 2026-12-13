# Forte & Piano — Backend en Arquitectura de Microservicios (Spring Boot + Spring Cloud)

Plataforma e-commerce de instrumentos musicales **Forte & Piano** (Duoc UC — `DSY1104` Desarrollo Fullstack II), implementada bajo una **arquitectura de microservicios** con **Spring Boot 4.1.3**, **Java 21**, **Spring Cloud 2025.1.5** (**Netflix Eureka Server** + **Spring Cloud Gateway WebMVC**), **JWT Stateless** y bases de datos dedicadas en **MySQL** (*Database-per-Service*).

---

## Arquitectura del Ecosistema

| Módulo | Puerto | Base de Datos MySQL | Rutas expuestas en API Gateway (`:8080`) | Responsabilidad |
| :--- | :---: | :--- | :--- | :--- |
| **`eureka-server`** | `8761` | — | Panel en `http://localhost:8761` | Service Registry & Discovery (`@EnableEurekaServer`). |
| **`api-gateway`** | `8080` | — | Punto único `/api/v1/**` | Enrutamiento dinámico `lb://` vía Eureka y **CORS centralizado** para el frontend React (`:5173`). |
| **`common-security`** | *(lib)* | — | — | Librería compartida de validación **JWT stateless** (`JwtTokenService`, `JwtAuthenticationFilter`) y `ApiErrorDto`. |
| **`ms-usuarios`** | `8081` | `fortepiano_usuarios_db` | `/api/v1/auth/**`, `/api/v1/usuarios/**`, `/api/v1/roles/**`, `/api/v1/regiones/**`, `/api/v1/comunas/**` | Login/Registro, RUN Módulo 11, emisión de JWT, CRUD de usuarios y tablas maestras. |
| **`ms-catalogo`** | `8082` | `fortepiano_catalogo_db` | `/api/v1/productos/**`, `/api/v1/categorias/**` | Catálogo de productos, categorías, ofertas y ajuste atómico de stock (`/stock/descontar`, `/stock/reponer`). |
| **`ms-ventas`** | `8083` | `fortepiano_ventas_db` | `/api/v1/boletas/**`, `/api/v1/dashboard/**` | Checkout con pasarela simulada, mis boletas, reintento/anulación y Dashboard KPIs. Se comunica con `ms-catalogo` vía Eureka (`@LoadBalanced RestClient`). |
| **`ms-contenido`** | `8084` | `fortepiano_contenido_db` | `/api/v1/noticias/**`, `/api/v1/contactos/**` | Blog musical y mensajes de contacto. |

---

## Requisitos Previos

- **Java 21 JDK**
- **MySQL 8.x** activo en `localhost:3306` (usuario `root`, sin contraseña por defecto; cada microservicio crea automáticamente su esquema con `createDatabaseIfNotExist=true`).
- **Archivo `.env` con `JWT_SECRET`:** copia `.env.example` a `.env` y genera una clave segura de al menos 256 bits (`openssl rand -base64 32`). El archivo `.env` está ignorado por Git.
- **Frontend React** (`forte-piano-react`, rama `feat/migracion-axios`) usando **Axios** apuntando al API Gateway en `http://localhost:8080/api/v1`.

---

## Ejecución Rápida (Todos los Microservicios)

### 1. Compilar y ejecutar todas las pruebas unitarias
```powershell
.\mvnw.cmd test
```

### 2. Empaquetar y levantar el ecosistema completo (Eureka + 4 Microservicios + API Gateway)
```powershell
.\scripts\start-microservices.ps1 -Rebuild
```
- Panel de Eureka: `http://localhost:8761`
- Punto de entrada para el Frontend (Axios): `http://localhost:8080/api/v1`
- Swagger UI unificado (4 microservicios): `http://localhost:8080/swagger-ui.html`

### 3. Detener todos los microservicios
```powershell
.\scripts\stop-microservices.ps1
```

### Ejecución manual individual (opcional)
Si deseas correr un módulo específico con Maven:
```powershell
.\mvnw.cmd -pl eureka-server spring-boot:run
.\mvnw.cmd -pl ms-usuarios spring-boot:run
.\mvnw.cmd -pl ms-catalogo spring-boot:run
.\mvnw.cmd -pl ms-ventas spring-boot:run
.\mvnw.cmd -pl ms-contenido spring-boot:run
.\mvnw.cmd -pl api-gateway spring-boot:run
```

---

## Cuentas Semilla de Prueba

| Perfil | Correo | Contraseña | RUN |
| :--- | :--- | :--- | :--- |
| **Administrador** | `admin@gmail.com` | `admin123` | `11111111-1` |
| **Vendedor** | `vendedor@gmail.com` | `vend1234` | `22222222-2` |
| **Cliente 1** | `camila@gmail.com` | `cliente1` | `12345678-5` |
| **Cliente 2** | `diego@duoc.cl` | `diego123` | `18765432-7` |
