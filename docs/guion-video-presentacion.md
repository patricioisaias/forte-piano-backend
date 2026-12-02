# Guión Técnico Modular para Video de Presentación — Forte & Piano
## Grabación por Separado y Ensamble Final (Relación Pantalla vs Código Fuente)

- **Proyecto:** Plataforma E-Commerce Forte & Piano
- **Institución:** Duoc UC — Escuela de Informática y Telecomunicaciones
- **Asignatura:** Desarrollo Fullstack II (`DSY1104`)
- **Integrantes:**
  - **Parte 1:** Patricio Céspedes *(Frontend & Flujo Comercial Transaccional)*
  - **Parte 2:** Daniel Aedo *(Seguridad JWT, Módulos de Usuario y Servicios Informativos)*
  - **Parte 3:** Angelo Ponce *(Backoffice RBAC, Dashboard Estadístico, Mantenedores CRUD y Testing)*
- **Duración Total Estimada:** ~4:00 minutos (Dentro del rango ideal de 3 a 5 minutos)
  - *Parte 1 (Patricio):* ~1:25 min
  - *Parte 2 (Daniel):* ~1:15 min
  - *Parte 3 (Angelo):* ~1:20 min

---

## Guía de Grabación Individual y Ensamble

Para que el video final luzca uniforme, profesional y continuo:

1. **Configuración de Pantalla Recomendada:**
   - Grabar a **1080p (1920x1080)** con OBS Studio, Clipchamp, o software similar.
   - Usar **pantalla dividida (Split-screen 50/50)**:
     - **Mitad Izquierda:** Navegador Web (`http://localhost:5173/`).
     - **Mitad Derecha:** Editor de Código (VS Code / IntelliJ) con zoom legible (110%-120%).
2. **Pautas de Audio y Locución:**
   - Grabar con micrófono cercano y en un ambiente silencioso.
   - Hablar a un ritmo dinámico y seguro (~130 a 140 palabras por minuto).
3. **Cues de Enlace (Corte y Empalme):**
   - Cada integrante debe dejar **1 segundo de silencio al iniciar** y **1 segundo de silencio al terminar** de hablar para permitir transiciones limpias (cross-fade o corte directo) sin cortar la voz.

---

# PARTE 1: PATRICIO CÉSPEDES
### *Apertura, Tienda Pública, Carrito y Pasarela de Pago Transaccional*
**Duración Estimada:** `01:25 - 01:30 min`  
**Cue de Entrada:** Inicia la grabación con 1 segundo de silencio, respira y entra con energía y tono natural.  
**Cue de Salida:** Cierra diciendo con fluidez: *"...y con eso cerramos todo el flujo transaccional. Ahora le doy el pase a Daniel, que les va a explicar la seguridad con JWT, el registro y el seguimiento de boletas."*

> [!TIP]
> **Consejo de Modulación para Patricio:**
> - **En lo conversacional:** Habla como si le estuvieras mostrando el proyecto a un colega desarrollador: relajado, seguro, sin sonar leído ni acartonado.
> - **En lo técnico:** Acelera levemente la precisión: nombra con claridad las anotaciones (`@Transactional`, `@GetMapping`), los hooks (`useProductos`, `CartContext`), los factores de cálculo (`1.19f`) y los patrones (SPA desacoplada, ACID en MySQL).

---

#### Checklist Previo a la Grabación (Patricio):
- [ ] Navegador listo en `http://localhost:5173/` en modo pantalla dividida (izquierda).
- [ ] VS Code en la mitad derecha con las siguientes pestañas abiertas y zoom al 120%:
  - `src/pages/Home.tsx` y `src/components/common/ProductCard.tsx`
  - `src/hooks/useProductos.ts`
  - `src/context/CartContext.tsx` y `src/components/common/PasarelaPagoModal.tsx`
  - `cl/duoc/fortepiano/controller/ProductoController.java`
  - `cl/duoc/fortepiano/service/BoletaService.java` (línea donde está `@Transactional public BoletaResponseDto checkout`)
- [ ] Backend (`mvnw.cmd spring-boot:run`) y Frontend (`npm run dev`) activos en terminal.

---

#### Guión Técnico Detallado — Parte 1

```
+-----------------------------------------------------------------------------------------+
| [00:00 - 00:25] ESCENA 1: BIENVENIDA Y ARQUITECTURA GENERAL                            |
+-----------------------------------------------------------------------------------------+
PANTALLA: Mostrar Home de Forte & Piano (http://localhost:5173/), haciendo un breve scroll
          por el banner principal y los productos destacados.
CÓDIGO:   Cambiar la vista a VS Code mostrando la raíz del workspace: `forte-piano-react`
          y `forte-piano-backend`.
```

> **PATRICIO (Tono conversacional, dinámico):**  
> *"¡Hola a todos! ¿Cómo están? Bienvenidos a la presentación de **Forte & Piano**, nuestro e-commerce especializado en instrumentos musicales de teclado, desde pianos acústicos hasta sintetizadores digitales. Mi nombre es Patricio Céspedes y junto a mi equipo, Daniel Aedo y Angelo Ponce, hoy les vamos a mostrar la plataforma funcionando de punta a cabo, pero lo más importante: conectando cada pantalla directamente con el código fuente que la hace posible.*  
>  
> *(Tono técnico, enfocado en arquitectura)*  
> *Para este proyecto implementamos una arquitectura completamente desacoplada: en el frontend levantamos una SPA con **React 18**, **TypeScript** y **Vite**, asegurando tipado estricto en cada componente; y en el backend construimos una API REST empresarial sobre **Spring Boot 4** con **Java 21**, respaldada por una base de datos relacional **MySQL**."*

---

```
+-----------------------------------------------------------------------------------------+
| [00:25 - 00:55] ESCENA 2: HOME, CATÁLOGO REACTIVO Y FICHA DE PRODUCTO                   |
+-----------------------------------------------------------------------------------------+
PANTALLA: 1. En el navegador, escribir en el buscador "Yamaha", ver cómo filtra al instante.
          2. Seleccionar la categoría "Pianos Digitales" y hacer clic en el piano Yamaha P-45.
          3. En la ficha de detalle, mostrar el precio tachado, el descuento (-15%) y el stock.
CÓDIGO:   1. Mostrar `src/hooks/useProductos.ts` (función `filtrarProductos` con `useCallback`).
          2. Mostrar `src/components/common/ProductCard.tsx` (cálculo de `obtenerPrecioEfectivo`).
          3. Mostrar `ProductoController.java` (@GetMapping) y `ProductoService.java`.
```

> **PATRICIO (Tono conversacional y demostrativo):**  
> *"Partamos con lo que ve el cliente al entrar a la tienda. Miren: acá en el catálogo podemos buscar por texto predictivo o filtrar por categorías en tiempo real. Si entramos a este Yamaha P-45, la ficha de detalle nos levanta automáticamente las especificaciones técnicas, el precio con descuento ya aplicado y las unidades disponibles en bodega.*  
>  
> *(Tono técnico y analítico)*  
> *¿Cómo funciona esto por debajo? En el cliente, la vista no guarda estado en duro; consume el custom hook `useProductos`, el cual utiliza `useCallback` para memorizar los filtros y delega la carga de datos en `useApiLista` mediante peticiones asíncronas con Axios.*  
>  
> *Por su parte, el componente `ProductCard` evalúa con funciones puras si el producto tiene oferta activa y calcula el precio efectivo en caliente. Todo esto viene sincronizado desde el backend: `ProductoController` expone el endpoint `GET /api/v1/productos`, donde `ProductoService` interactúa con Spring Data JPA sobre MySQL, retornando únicamente los registros activos y optimizando la transferencia con DTOs."*

---

```
+-----------------------------------------------------------------------------------------+
| [00:55 - 01:30] ESCENA 3: CARRITO REACTIVO, CHECKOUT Y TRANSACCIONALIDAD ACID EN BACKEND |
+-----------------------------------------------------------------------------------------+
PANTALLA: 1. Presionar "Añadir al Carro" en el Yamaha y en un accesorio. Ir a `/carrito`.
          2. Subir y bajar cantidad con los botones [+] y [-], mostrando cómo se actualizan
             en vivo: Subtotal Neto, IVA (19%) y Total.
          3. Clic en "Proceder al Checkout", completar el formulario de envío rápido y abrir
             el modal de la pasarela (`PasarelaPagoModal.tsx`).
          4. Seleccionar la simulación "Aprobado", pagar y ver la confirmación SweetAlert2
             con el folio de la boleta generada.
CÓDIGO:   1. Mostrar `CartContext.tsx` (cálculos de subtotal e IVA con factor 1.19f).
          2. Mostrar `BoletaController.java` (@PostMapping("/checkout")).
          3. Resaltar en `BoletaService.java` el método `@Transactional public BoletaResponseDto checkout`
             y la llamada a `validarYDescontarStock()`.
```

> **PATRICIO (Tono conversacional, fluido):**  
> *"Ahora vamos a la parte crítica de cualquier e-commerce: la compra. Agreguemos este piano y una banqueta al carro. Miren cómo al cambiar las cantidades en `/carrito`, la interfaz recalcula instantáneamente los valores sin recargar la página. Procedemos al checkout, llenamos los datos de despacho y abrimos nuestro simulador de pasarela financiera, donde podemos probar distintos escenarios: Aprobado, Rechazado o Pendiente. Seleccionamos 'Aprobado', confirmamos y ¡listo!, compra procesada con su boleta oficial emitida.*  
>  
> *(Tono técnico de alto nivel)*  
> *La ingeniería detrás de esto es muy sólida. En React, `CartContext` maneja el estado global del carro sincronizado con `localStorage`. Aplica el estándar tributario chileno dividiendo el total por el factor `1.19f` para separar la base imponible neta del diecinueve por ciento de débito fiscal IVA.*  
>  
> *Al disparar el checkout, enviamos un payload `CheckoutRequest` a `POST /api/v1/boletas/checkout`. En el backend, `BoletaService` ejecuta este flujo bajo la anotación `@Transactional`. Esto asegura atomicidad estricta: si la pasarela responde 'exitoso', el método `validarYDescontarStock` descuenta las unidades directamente de la entidad `Producto` en MySQL y genera la relación con `DetalleBoleta` y `Boleta` en estado 'Emitida'. Si el inventario no alcanza o la transacción es rechazada, la base de datos no muta el stock y preserva la integridad ACID.*  
>  
> *(Tono conversacional de cierre y transición)*  
> *Y con eso cerramos todo el flujo transaccional. Ahora le doy el pase a Daniel, que les va a explicar la seguridad con JWT, el registro y el seguimiento de boletas."*

---

# PARTE 2: DANIEL AEDO
### *Autenticación JWT, Validaciones RUN, Mis Boletas, Blog y Contacto*
**Duración Estimada:** `01:15 min`  
**Cue de Entrada:** Inicia 1 segundo en silencio tras el pase de Patricio y arranca con: *"¡Gracias Patricio! Mi nombre es Daniel Aedo..."*  
**Cue de Salida:** Termina diciendo: *"...y ahora Angelo nos mostrará el panel administrativo, las métricas del dashboard y la gestión de usuarios."*

---

#### Checklist Previo a la Grabación (Daniel):
- [ ] Navegador con dos pestañas preparadas:
  - Formulario de Registro (`/registro`) y Login (`/login`).
  - Historial de Compras (`/mis-boletas`) habiendo iniciado sesión como `camila@gmail.com` / `cliente1`.
  - Páginas de Blog (`/blog`) y Contacto (`/contacto`).
- [ ] VS Code con las siguientes pestañas abiertas:
  - `src/utils/validaciones.ts` y `src/context/AuthContext.tsx`
  - `src/pages/MisBoletas.tsx` y `src/utils/impresion.ts`
  - `cl/duoc/fortepiano/security/SecurityConfig.java` y `JwtService.java`
  - `cl/duoc/fortepiano/service/RutValidatorService.java`
  - `cl/duoc/fortepiano/controller/ContactoController.java`

---

#### Guión Técnico Detallado — Parte 2

```
+-----------------------------------------------------------------------------------------+
| [00:00 - 00:30] ESCENA 4: REGISTRO, LOGIN Y SEGURIDAD JWT CON ROLES                     |
+-----------------------------------------------------------------------------------------+
PANTALLA: 1. Ir a `/registro`: mostrar el campo RUN y los selectores de Región y Comuna.
          2. Ir a `/login`: ingresar `camila@gmail.com`, iniciar sesión y ver el cambio en el Navbar.
CÓDIGO:   1. Mostrar `validaciones.ts` (`validarRutChileno`) y `AuthContext.tsx`.
          2. Mostrar `RutValidatorService.java`, `SecurityConfig.java` y `JwtService.java`.
```

> **DANIEL:**  
> *"¡Gracias Patricio! Mi nombre es Daniel Aedo. Continuando con la plataforma, revisemos la **Autenticación y Seguridad**.*  
>  
> *En la pantalla de **Registro**, implementamos una validación estricta del RUN chileno utilizando el algoritmo Módulo 11 tanto en frontend con `validaciones.ts` como en el backend con `RutValidatorService`. También validamos dominios de correo permitidos y carga en cascada de regiones y comunas.*  
>  
> *En la pantalla de **Login**, al enviar las credenciales a `POST /api/v1/auth/login`, Spring Security valida la contraseña encriptada con BCrypt y `JwtService` genera un token firmado. Nuestro `AuthContext` en React almacena el token en `localStorage` y configura las cabeceras `Bearer` para autenticar automáticamente cada petición HTTP."*

---

```
+-----------------------------------------------------------------------------------------+
| [00:30 - 00:55] ESCENA 5: HISTORIAL DE COMPRAS ("MIS BOLETAS") Y REINTENTO DE PAGO      |
+-----------------------------------------------------------------------------------------+
PANTALLA: 1. Ingresar a `/mis-boletas`.
          2. Mostrar la tabla con boletas en estado Emitida, Pendiente y Rechazada.
          3. Clic en "Ver Boleta" (modal imprimible con desglose de IVA y Neto).
          4. Mostrar el botón "Reintentar Pago" en órdenes no aprobadas.
CÓDIGO:   1. Mostrar `MisBoletas.tsx` y `useBoletas.ts`.
          2. Mostrar `BoletaController.java` (método misBoletas) y endpoint `reintentar-pago`.
```

> **DANIEL:**  
> *"Una vez autenticado, el cliente accede a la pantalla **Mis Boletas** en `/mis-boletas`.*  
>  
> *Esta vista consume el endpoint seguro `GET /api/v1/boletas/mis-boletas`. En el backend, el servicio extrae el RUN o correo directamente desde el token JWT, garantizando que ningún usuario acceda a compras ajenas.*  
>  
> *Desde esta interfaz, el cliente puede visualizar el comprobante con formato tributario e imprimirlo mediante nuestra utilidad `impresion.ts`, o bien hacer clic en 'Reintentar Pago' si su compra anterior quedó pendiente, reabriendo la pasarela sin tener que armar el carro nuevamente."*

---

```
+-----------------------------------------------------------------------------------------+
| [00:55 - 01:15] ESCENA 6: BLOG MUSICAL Y FORMULARIO DE CONTACTO                         |
+-----------------------------------------------------------------------------------------+
PANTALLA: 1. Ir a `/blog`: mostrar tarjetas de noticias musicales.
          2. Ir a `/contacto`: llenar nombre, correo y mensaje; enviar y ver alerta SweetAlert2.
CÓDIGO:   1. Mostrar `Blog.tsx` y `Contacto.tsx`.
          2. Mostrar `NoticiaController.java`, `ContactoController.java` y entidad `MensajeContacto.java`.
```

> **DANIEL:**  
> *"La experiencia pública se complementa con dos pantallas clave: el **Blog de Noticias Musicales**, gestionado dinámicamente desde `NoticiaController`, y la pantalla de **Contacto**, donde los usuarios pueden enviar consultas.*  
>  
> *Al enviar el formulario, el cliente React hace un `POST` a `/api/v1/contactos`, guardando el mensaje en la tabla `mensaje_contacto` de MySQL para su posterior revisión administrativa.*  
>  
> *Y ahora, Angelo nos mostrará el panel administrativo, las métricas del dashboard y la gestión de usuarios."*

---

# PARTE 3: ANGELO PONCE
### *Backoffice RBAC, Dashboard Estadístico en Vivo, Mantenedores CRUD y Testing*
**Duración Estimada:** `01:20 min`  
**Cue de Entrada:** Inicia 1 segundo en silencio tras el pase de Daniel y comienza con: *"¡Gracias Daniel! Soy Angelo Ponce..."*  
**Cue de Salida:** Cierra el video formalmente con los agradecimientos finales.

---

#### Checklist Previo a la Grabación (Angelo):
- [ ] Navegador con sesión iniciada como **Administrador** (`admin@gmail.com` / `admin123`).
  - Pantalla del Dashboard abierta en `/admin/dashboard`.
  - Pantallas de gestión listas: `/admin/productos`, `/admin/usuarios` y `/admin/categorias`.
- [ ] VS Code con las siguientes pestañas abiertas:
  - `src/components/common/RutaProtegida.tsx` y `src/pages/admin/AdminDashboard.tsx`
  - `src/pages/admin/AdminProductos.tsx` y `src/pages/admin/AdminUsuarios.tsx`
  - `cl/duoc/fortepiano/service/DashboardService.java`
  - `cl/duoc/fortepiano/controller/UsuarioController.java`
  - Breve vista a las carpetas `src/__tests__` en React y `src/test/java` en Spring Boot.

---

#### Guión Técnico Detallado — Parte 3

```
+-----------------------------------------------------------------------------------------+
| [00:00 - 00:30] ESCENA 7: CONTROL DE ACCESO RBAC Y DASHBOARD ESTADÍSTICO EN VIVO        |
+-----------------------------------------------------------------------------------------+
PANTALLA: 1. Mostrar `/admin/dashboard` con sesión de Administrador.
          2. Señalar tarjetas KPI: Ventas Totales, Pedidos y Productos en Stock Crítico.
          3. Señalar gráfico de distribución de pedidos y Top 5 de productos más vendidos.
CÓDIGO:   1. Mostrar `RutaProtegida.tsx` (validación de rolId 1:Admin, 2:Vendedor).
          2. Mostrar `DashboardService.java` (método calcularMetricas y agregaciones relacionales).
```

> **ANGELO:**  
> *"¡Gracias Daniel! Soy Angelo Ponce. A continuación les presento el **Backoffice Administrativo** de Forte & Piano.*  
>  
> *El acceso a estas rutas está protegido en el cliente por el componente `RutaProtegida.tsx`, que evalúa los roles permitidos: Rol 1 Administrador y Rol 2 Vendedor. En el backend, reforzamos la seguridad con anotaciones `@PreAuthorize` de Spring Security.*  
>  
> *En la pantalla **Dashboard**, consolidamos la inteligencia del negocio en tiempo real. En el backend, `DashboardService.java` realiza agregaciones sobre los repositorios de productos y boletas, calculando ingresos totales acumulados, porcentajes de pedidos emitidos y detectando automáticamente aquellos instrumentos cuyo stock es menor o igual a su umbral crítico."*

---

```
+-----------------------------------------------------------------------------------------+
| [00:30 - 00:55] ESCENA 8: MANTENEDORES CRUD (PRODUCTOS, CATEGORÍAS Y USUARIOS)           |
+-----------------------------------------------------------------------------------------+
PANTALLA: 1. Ir a `/admin/productos`: mostrar la tabla con badges de '¡CRÍTICO!' y '¡AGOTADO!'.
          2. Clic en '+ Nuevo Producto' para ver el formulario con validación de SKU y categoría.
          3. Ir a `/admin/usuarios`: mostrar listado de usuarios, asignación de roles y estados.
CÓDIGO:   1. Mostrar `AdminProductos.tsx` y `AdminProductoForm.tsx`.
          2. Mostrar `UsuarioController.java` y `ProductoController.java` con métodos CRUD (@PutMapping, @DeleteMapping).
```

> **ANGELO:**  
> *"Para la administración del catálogo, contamos con el mantenedor en **`/admin/productos`**.*  
>  
> *Aquí el administrador puede crear, editar, ajustar stock o deshabilitar productos. La interfaz resalta visualmente alertas automáticas cuando un artículo está por agotarse. El formulario valida el formato de SKU y la integridad de categorías.*  
>  
> *Por su parte, el mantenedor de **Usuarios** en `/admin/usuarios` es exclusivo para el Administrador, permitiendo gestionar colaboradores, asignar roles de vendedor o cliente, y activar o desactivar cuentas de acceso mediante los métodos PUT y DELETE de `UsuarioController`."*

---

```
+-----------------------------------------------------------------------------------------+
| [00:55 - 01:20] ESCENA 9: SUITES DE TESTING AUTOMATIZADO Y CIERRE FINAL                  |
+-----------------------------------------------------------------------------------------+
PANTALLA: Mostrar en la terminal o IDE la ejecución de tests aprobados:
          - Frontend: `npm test` con Vitest (5 suites pasando).
          - Backend: tests unitarios y de integración de Spring Boot.
CÓDIGO:   Mostrar brevemente `1-render.spec.tsx` en React y `FortePianoBackendApplicationTests.java`.
```

> **ANGELO:**  
> *"Finalmente, la confiabilidad de todo el sistema está respaldada por una exhaustiva suite de pruebas automatizadas: en el frontend testeamos renderizado, props, estado y eventos con Vitest y React Testing Library; y en el backend ejecutamos pruebas de integración con MockMvc y base de datos de pruebas.*  
>  
> *Con esto concluimos la demostración de **Forte & Piano**, un e-commerce robusto, modular y completamente funcional de extremo a extremo.*  
>  
> *A nombre de Patricio, Daniel y mío... ¡muchas gracias por su atención!"*

---

## Tabla Resumen de Pantallas vs Código Fuente para Ensamble

| Escena | Pantalla de la Aplicación | Responsable | Archivos Clave Frontend | Archivos Clave Backend |
| :---: | :--- | :---: | :--- | :--- |
| **01** | Inicio y Arquitectura | **Patricio** | `App.tsx`, `Layout.tsx` | `FortePianoBackendApplication.java` |
| **02** | Catálogo y Detalle Producto | **Patricio** | `Home.tsx`, `Productos.tsx`, `ProductCard.tsx`, `useProductos.ts` | `ProductoController.java`, `ProductoService.java`, `ProductoRepository.java` |
| **03** | Carrito, Checkout y Pasarela | **Patricio** | `Carrito.tsx`, `CartContext.tsx`, `PasarelaPagoModal.tsx` | `BoletaController.java`, `BoletaService.java`, `Boleta.java` |
| **04** | Registro, Login y JWT | **Daniel** | `Registro.tsx`, `Login.tsx`, `validaciones.ts`, `AuthContext.tsx` | `AuthController.java`, `AuthService.java`, `JwtService.java`, `SecurityConfig.java` |
| **05** | Mis Boletas e Impresión | **Daniel** | `MisBoletas.tsx`, `useBoletas.ts`, `impresion.ts` | `BoletaController.java` (`misBoletas`, `reintentarPago`) |
| **06** | Blog y Contacto | **Daniel** | `Blog.tsx`, `Contacto.tsx`, `NewsCard.tsx`, `alertas.ts` | `NoticiaController.java`, `ContactoController.java`, `MensajeContacto.java` |
| **07** | Dashboard Estadístico | **Angelo** | `RutaProtegida.tsx`, `AdminDashboard.tsx`, `AdminSidebar.tsx` | `DashboardController.java`, `DashboardService.java` |
| **08** | Mantenedores CRUD | **Angelo** | `AdminProductos.tsx`, `AdminProductoForm.tsx`, `AdminUsuarios.tsx` | `ProductoController.java`, `UsuarioController.java`, `CategoriaController.java` |
| **09** | Testing y Conclusiones | **Angelo** | `src/__tests__/*.spec.tsx` (Vitest) | `src/test/java/...` (MockMvc, SpringBootTest) |
