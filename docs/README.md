# Documentación Oficial — Forte & Piano (Arquitectura de Microservicios)

Este directorio reúne la documentación técnica, arquitectónica y de pruebas de **Forte & Piano** para la asignatura **Desarrollo Fullstack II (`DSY1104`)** de **Duoc UC**.

---

## Estructura del Directorio `docs/`

```text
docs/
├── pdf/                                          # Entregables oficiales compilados en PDF
│   ├── ERS-FortePiano-v3.0.pdf                   # Especificación de Requisitos IEEE 830 (Microservicios + Axios)
│   ├── documentacion-api-fortepiano.pdf          # Matriz de Endpoints (API Gateway + 4 Microservicios)
│   └── documentacion-pruebas-integracion-api.pdf # Integración Axios/Eureka/Gateway y 66 pruebas
│
├── scripts/
│   └── generate_docs_pdf.py                      # Compilador ReportLab (genera los 3 PDFs oficiales)
│
├── ERS-FortePiano-v3.0.md                        # ERS v3.0 en Markdown
├── documentacion-api-fortepiano.md               # Matriz de Endpoints v2.0 en Markdown
├── documentacion-pruebas-integracion-api.md      # Pruebas e Integración v3.0 en Markdown
├── guia-estudio-arquitectura-flujos.md           # Guía de estudio técnica End-to-End (React/Axios + Microservicios)
├── manual-de-usuario-fortepiano.md               # Manual de Usuario (pendiente de revisión posterior)
├── guion-video-presentacion.md                   # Guión grupal de presentación
└── guion-presentacion-individual-patricio.md     # Guión individual de presentación
```

---

## Índice de Entregables Actualizados

| Documento | Descripción | Markdown | PDF |
| :--- | :--- | :---: | :---: |
| **ERS v3.0 (IEEE 830)** | Requisitos funcionales (`RF01`–`RF18`), no funcionales, arquitectura de microservicios (Eureka, API Gateway, 4 MS, Database-per-Service, JWT Stateless, Axios) y trazabilidad. | [`ERS-FortePiano-v3.0.md`](ERS-FortePiano-v3.0.md) | [`pdf/ERS-FortePiano-v3.0.pdf`](pdf/ERS-FortePiano-v3.0.pdf) |
| **Documentación API v2.0** | Enrutamiento del API Gateway (`:8080`) y matriz completa de los 28 endpoints distribuidos en `ms-usuarios`, `ms-catalogo`, `ms-ventas` y `ms-contenido`. | [`documentacion-api-fortepiano.md`](documentacion-api-fortepiano.md) | [`pdf/documentacion-api-fortepiano.pdf`](pdf/documentacion-api-fortepiano.pdf) |
| **Pruebas e Integración v3.0** | Integración Frontend React + Axios ↔ API Gateway ↔ Eureka ↔ Microservicios, comunicación inter-servicio, casos E2E (CP-01 a CP-05) y reporte de 66 pruebas aprobadas. | [`documentacion-pruebas-integracion-api.md`](documentacion-pruebas-integracion-api.md) | [`pdf/documentacion-pruebas-integracion-api.pdf`](pdf/documentacion-pruebas-integracion-api.pdf) |
| **Guía de Estudio Fullstack** | Explicación técnica paso a paso de los 8 flujos clave (Registro, Login/F5, Catálogo, Carrito/IVA, Checkout inter-servicio, Mis Boletas, Blog/Contacto y Admin), mapa de archivos y 10 preguntas de quiz. | [`guia-estudio-arquitectura-flujos.md`](guia-estudio-arquitectura-flujos.md) | — |

---

## Cómo Recompilar los PDFs

Desde la raíz del repositorio ejecuta:

```powershell
python docs/scripts/generate_docs_pdf.py
```

*(Requiere `reportlab` instalado: `pip install reportlab`).*
