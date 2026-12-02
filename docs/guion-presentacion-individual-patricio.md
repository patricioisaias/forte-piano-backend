# Guión Técnico de Presentación Individual — Evaluación Fullstack II
## Forte & Piano: Demostración Funcional y Recorrido de Código Fuente

- **Alumno:** Patricio Céspedes
- **Asignatura:** Desarrollo Fullstack II (`DSY1104`)
- **Docente Evaluador:** Profesor de Cátedra
- **Duración Estimada:** 4:00 a 4:30 minutos (Límite máximo de pauta: 5 minutos)
- **Modalidad de Registro:** Video individual con pantalla dividida (Split-Screen):
  - **Lado Izquierdo:** Navegador web en `http://localhost:5173/` (Demostración funcional en vivo).
  - **Lado Derecho:** Editor de código VS Code / IntelliJ con zoom al 120% (Explicación del código fuente).

---

## Consejos de Grabación para Patricio

> [!TIP]
> **Tono y Locución:**
> - **Partes conversacionales:** Habla con soltura y seguridad, dirigiéndote directamente al profesor como si estuvieras defendiendo tu proyecto en una reunión técnica de trabajo. Evita sonar leído.
> - **Partes técnicas:** Sé sumamente preciso. Destaca los conceptos clave de la asignatura: *arquitectura desacoplada, SPA reactiva, inyección de dependencias, tipado estricto en TypeScript, custom hooks, estado global con persistencia, transacciones ACID con `@Transactional` en Spring Boot y operaciones atómicas sobre MySQL*.

---

## Checklist Previo a Grabar

- [ ] **Servicios iniciados:**
  - Backend corriendo en terminal: `.\mvnw.cmd spring-boot:run` (Puerto `8080`).
  - Frontend corriendo en terminal: `npm run dev` (Puerto `5173`).
  - MySQL activo con datos cargados por los seeders.
- [ ] **Navegador Web:**
  - Pestaña abierta en `http://localhost:5173/` (Sesión cerrada / vista cliente).
- [ ] **Editor de Código (VS Code) con pestañas ordenadas:**
  1. `src/hooks/useProductos.ts` y `src/components/common/ProductCard.tsx`
  2. `src/main/java/cl/duoc/fortepiano/controller/ProductoController.java` y `service/ProductoService.java`
  3. `src/context/CartContext.tsx`
  4. `src/components/common/PasarelaPagoModal.tsx`
  5. `src/main/java/cl/duoc/fortepiano/controller/BoletaController.java`
  6. `src/main/java/cl/duoc/fortepiano/service/BoletaService.java` (enfocando el método `checkout`)

---

## Estructura de Tiempos del Video

| Bloque | Contenido Principal | Pantalla / Código | Tiempo Estimado |
| :---: | :--- | :--- | :---: |
| **01** | Presentación, Contexto y Arquitectura Global | Home / Vista de proyectos | 0:00 - 0:40 (40s) |
| **02** | Catálogo Reactivo y Ficha de Detalle | `/productos` / `ProductCard.tsx` & `ProductoController` | 0:40 - 01:50 (1:10 min) |
| **03** | Carrito de Compras y Manejo de Estado Global | `/carrito` / `CartContext.tsx` (IVA 19% y Neto) | 01:50 - 02:40 (50s) |
| **04** | Pasarela de Pago y Transaccionalidad ACID | `/checkout` / `PasarelaPagoModal` & `BoletaService` | 02:40 - 03:55 (1:15 min) |
| **05** | Demostración de Aprendizajes y Cierre | Resumen de pantalla / Despedida | 03:55 - 04:25 (30s) |

---

# Libreto Paso a Paso

```
+-----------------------------------------------------------------------------------------+
| [00:00 - 00:40] BLOQUE 1: PRESENTACIÓN INDIVIDUAL Y ARQUITECTURA FULLSTACK              |
+-----------------------------------------------------------------------------------------+
PANTALLA: Mostrar la página de inicio de Forte & Piano en el navegador (http://localhost:5173/)
          haciendo un paneo rápido del diseño y la identidad visual de la tienda.
CÓDIGO:   Mostrar en VS Code el árbol de directorios con ambos proyectos:
          `forte-piano-react` y `forte-piano-backend`.
```

> **PATRICIO (Tono conversacional, seguro y cercano):**  
> *"Estimado profesor, muy buenas tardes. Mi nombre es **Patricio Céspedes** y en este video presentaré mi evaluación individual de la asignatura Desarrollo Fullstack II, demostrando lo aprendido a través de nuestra plataforma e-commerce de instrumentos musicales: **Forte & Piano**.*  
>  
> *(Tono técnico y estructurado)*  
> *Para este proyecto diseñamos una arquitectura completamente desacoplada basada en el estándar de la industria:*  
> *- En el frontend desarrollamos una Single Page Application con **React 18**, **TypeScript** y **Vite**, asegurando tipado estricto, componentes reutilizables y carga ultrarrápida.*  
> *- En el backend implementamos una API RESTful empresarial construida con **Spring Boot 4** y **Java 21**, estructurada bajo una arquitectura por capas: Controladores, Servicios, Repositorios con Spring Data JPA y DTOs, todo conectado a una base de datos relacional **MySQL**.*  
>  
> *A continuación, revisaremos el núcleo funcional de la tienda y cómo interactúan el cliente y el servidor en cada etapa."*

---

```
+-----------------------------------------------------------------------------------------+
| [00:40 - 01:50] BLOQUE 2: CATÁLOGO REACTIVO, BÚSQUEDA Y FICHA DE DETALLE               |
+-----------------------------------------------------------------------------------------+
PANTALLA: 1. En el navegador, ir a la sección del catálogo.
          2. Escribir en el buscador "Yamaha" (ver cómo filtra de inmediato sin recargar).
          3. Filtrar por la categoría "Pianos Digitales" y hacer clic en el Yamaha P-45.
          4. En la ficha de detalle, destacar las especificaciones, el badge de oferta
             (-15%), el precio tachado y las unidades en stock.
CÓDIGO:   1. Mostrar `src/hooks/useProductos.ts` destacando la función `filtrarProductos` con `useCallback`.
          2. Mostrar `src/components/common/ProductCard.tsx` señalando `obtenerPrecioEfectivo` y `esStockCritico`.
          3. Mostrar en backend `ProductoController.java` (@GetMapping) y `ProductoService.java`.
```

> **PATRICIO (Tono conversacional y fluido):**  
> *"Comencemos por la experiencia del usuario en el **Catálogo**. Como puede observar en pantalla, el cliente puede buscar cualquier instrumento por texto predictivo o filtrar por categorías en tiempo real. Si selecciono este piano Yamaha P-45, entramos a su ficha de detalle, donde la interfaz nos renderiza automáticamente las especificaciones técnicas, el precio con descuento ya calculado y el stock disponible en bodega.*  
>  
> *(Tono técnico profundo)*  
> *Veamos la implementación en el código:*  
> *En el frontend, creamos el custom hook `useProductos`. Este hook no maneja datos en duro; consume el endpoint `GET /api/v1/productos` mediante llamadas asíncronas con Axios a través de `useApiLista`. Además, implementé la memorización de filtros utilizando `useCallback`, lo que evita re-renderizados innecesarios del DOM cuando el usuario escribe en el buscador.*  
>  
> *En el componente `ProductCard`, la interfaz calcula en tiempo real si el producto cuenta con oferta activa y computa el precio efectivo y las alertas de stock crítico mediante funciones puras de utilidad.*  
>  
> *En el backend, `ProductoController` expone el endpoint REST asegurando que solo viajen DTOs limpios hacia el cliente. El servicio `ProductoService` consulta el `ProductoRepository`, el cual aprovecha las consultas optimizadas de Spring Data JPA sobre MySQL para devolver únicamente los productos activos con sus respectivas relaciones de categorías."*

---

```
+-----------------------------------------------------------------------------------------+
| [01:50 - 02:40] BLOQUE 3: CARRITO DE COMPRAS Y GESTIÓN DE ESTADO GLOBAL                |
+-----------------------------------------------------------------------------------------+
PANTALLA: 1. Presionar "Añadir al Carro" en el Yamaha P-45 y agregar también una banqueta/funda.
          2. Entrar a `/carrito`.
          3. Modificar cantidades con los botones [+] y [-], mostrando la actualización
             inmediata de los totales.
          4. Resaltar en pantalla el desglose tributario: Subtotal Neto, IVA (19%) y Total.
CÓDIGO:   1. Mostrar `src/context/CartContext.tsx`.
          2. Señalar el cálculo con factor 1.19f y la persistencia en `localStorage`.
```

> **PATRICIO (Tono conversacional y demostrativo):**  
> *"Ahora pasemos al módulo de **Carrito de Compras**, que es fundamental para el flujo comercial. Voy a agregar dos productos al carro e ingresar a `/carrito`. Fíjese cómo al presionar los controles para aumentar o disminuir cantidades, todos los valores se actualizan al instante y sin parpadeos.*  
>  
> *(Tono técnico enfocado en estado y normativa)*  
> *Técnicamente, este módulo se resolvió mediante el patrón Context API en `CartContext.tsx`, centralizando el estado global del carro para que sea accesible desde cualquier parte de la aplicación. Para evitar que el cliente pierda su selección si refresca el navegador o cierra la pestaña, sincronicé el estado con el `localStorage` mediante serialización JSON.*  
>  
> *Un aspecto clave fue la lógica tributaria: de acuerdo con la normativa chilena, el sistema desglosa los valores dividiendo el monto bruto por el factor `1.19f`. De esta forma obtenemos con exactitud matemática el subtotal neto de la base imponible y el 19% correspondiente al débito fiscal de IVA."*

---

```
+-----------------------------------------------------------------------------------------+
| [02:40 - 03:55] BLOQUE 4: CHECKOUT, PASARELA DE PAGO Y TRANSACCIONALIDAD ACID           |
+-----------------------------------------------------------------------------------------+
PANTALLA: 1. Presionar "Proceder al Checkout", autocompletar datos de despacho y abrir el
             modal interactivo de pasarela (`PasarelaPagoModal.tsx`).
          2. Seleccionar el escenario simulado "Aprobado (Transacción Exitosa)" y confirmar.
          3. Mostrar la alerta SweetAlert2 con la confirmación de la compra.
          4. Mostrar la boleta electrónica emitida con su número de folio oficial.
CÓDIGO:   1. Mostrar `src/components/common/PasarelaPagoModal.tsx`.
          2. Mostrar en backend `BoletaController.java` (`@PostMapping("/checkout")`).
          3. Abrir `BoletaService.java` y resaltar la anotación `@Transactional`, el método
             `validarYDescontarStock()` y la actualización de stock en la entidad `Producto`.
```

> **PATRICIO (Tono conversacional y enfático):**  
> *"Llegamos al punto culminante de la aplicación: el **Checkout y la Pasarela de Pago**. Al proceder a la compra, completamos los datos de envío y se despliega nuestro componente modal `PasarelaPagoModal.tsx`. Para efectos de demostración académica, esta pasarela permite simular tres resultados reales de una pasarela de pago: transacción aprobada, rechazada por fondos insuficientes o pendiente para reintento. Seleccionaré 'Aprobado', presiono pagar y, como vemos, SweetAlert2 confirma el éxito y se emite la boleta con su respectivo folio correlativo.*  
>  
> *(Tono técnico de máxima rigurosidad)*  
> *Lo más valioso de este proceso ocurre en el backend. Cuando el frontend envía el payload `CheckoutRequest` al endpoint `POST /api/v1/boletas/checkout`, entra en acción `BoletaService` bajo la anotación `@Transactional` de Spring.*  
>  
> *Esto nos garantiza **propiedades ACID completas**:*  
> *1. Primero, el método `validarYDescontarStock` verifica en la base de datos MySQL que exista inventario suficiente para cada ítem solicitado. Si no hay stock disponible, interrumpe el proceso arrojando una excepción HTTP 400.*  
> *2. Si la transacción es exitosa, muta de forma atómica el stock en la tabla `producto` restando las unidades vendidas.*  
> *3. Luego, persiste en cascada las entidades `DetalleBoleta` y la `Boleta` principal con estado 'Emitida'.*  
> *4. Si el escenario hubiese sido 'Rechazado' o 'Pendiente', la anotación transaccional asegura que no se toque el inventario físico, guardando la orden únicamente para auditoría y reintento.*  
>  
> *De este modo, garantizamos consistencia total de datos ante accesos concurrentes."*

---

```
+-----------------------------------------------------------------------------------------+
| [03:55 - 04:25] BLOQUE 5: DEMOSTRACIÓN DE APRENDIZAJES Y CIERRE                         |
+-----------------------------------------------------------------------------------------+
PANTALLA: Volver a la pantalla del navegador o enfocar la cámara web despidiendo la presentación.
CÓDIGO:   Mostrar brevemente los archivos de configuración (`pom.xml` en backend o `package.json` en frontend).
```

> **PATRICIO (Tono de cierre, profesional y reflexivo):**  
> *"Para finalizar esta presentación, quiero destacar los aprendizajes fundamentales que consolidé a lo largo de este proyecto:*  
> *- La capacidad de diseñar y conectar de forma profesional dos ecosistemas tecnológicos robustos: **React con TypeScript** en la interfaz y **Spring Boot con MySQL** en el servidor.*  
> *- El dominio del ciclo de vida de los datos, desde el manejo de estado reactivo y tipado estricto en el cliente, hasta el procesamiento transaccional seguro y modelado relacional en el backend.*  
>  
> *Considero que Forte & Piano refleja fielmente los estándares de calidad de software y las buenas prácticas enseñadas durante la asignatura.*  
>  
> *Muchas gracias por su atención, profesor, y quedo atento a su evaluación."*

---

## Resumen de Archivos y Conceptos Técnicos para Memorizar

| Componente / Archivo | Ubicación | Concepto Técnico a Mencionar |
| :--- | :--- | :--- |
| **`useProductos.ts`** | `frontend/src/hooks/` | Custom hook, llamadas asíncronas con Axios vía `useApiLista`, optimización de render con `useCallback`. |
| **`ProductCard.tsx`** | `frontend/src/components/common/` | Componente funcional con tipado TypeScript, funciones puras de cálculo de oferta (`obtenerPrecioEfectivo`) y alerta de stock crítico. |
| **`CartContext.tsx`** | `frontend/src/context/` | Context API, estado global reactivo, persistencia en `localStorage`, cálculo de IVA (19%) y Neto con factor `1.19f`. |
| **`PasarelaPagoModal.tsx`** | `frontend/src/components/common/` | Componente modal reactivo que simula estados de pasarelas de pago (Aprobado, Rechazado, Pendiente). |
| **`ProductoController.java`** | `backend/.../controller/` | Controlador REST, endpoints `@GetMapping`, inyección de dependencias, mapeo con DTOs limpios. |
| **`BoletaService.java`** | `backend/.../service/` | Lógica de negocio, anotación `@Transactional`, control de concurrencia y atomicidad ACID, validación y descuento de stock en MySQL. |
