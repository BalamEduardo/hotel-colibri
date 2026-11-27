# Hotel Colibrí — Bitácora de desarrollo

## 26–27 de noviembre de 2026

**Responsable de las actividades registradas:** Balam.

### 1. Objetivo de la jornada

Implementar, probar e integrar los dos servicios SOAP que serán consumidos posteriormente por la API REST de Hotel Colibrí.

### 2. Actividades realizadas

#### Servicio SOAP de divisas

- Implementación de `soap/divisas_service.py`.
- Incorporación de las monedas MXN, USD, EUR y CAD.
- Implementación de las operaciones `listarMonedas`, `obtenerTipoCambio` y `convertir`.
- Validación de monedas y montos.
- Uso de Decimal y ROUND_HALF_UP para conservar la precisión monetaria.
- Normalización de códigos de moneda.
- Separación de la lógica de negocio y la exposición del servicio SOAP.
- Reutilización de validaciones mediante `validar_moneda()`.
- Configuración de SOAP 1.1, Spyne y validación XML mediante lxml.
- Configuración del servidor en el puerto 8001.
- Generación del contrato `divisas.wsdl`.

#### Servicio SOAP de pagos y facturación

- Implementación de `soap/pagos_service.py`.
- Implementación de las operaciones `autorizarPago`, `consultarPago`, `reembolsarPago` y `emitirFactura`.
- Almacenamiento en memoria mediante diccionarios de Python.
- Generación consecutiva de folios de pagos y facturas.
- Validación de montos, monedas, tokens y formato del RFC.
- Control de pagos y facturas duplicados.
- Administración de los estados APROBADO y REEMBOLSADO.
- Reutilización de validaciones mediante `comprobar_folio()`.
- Configuración del servidor en el puerto 8002.
- Generación del contrato `pagos.wsdl`.

### 3. Decisiones técnicas

| Decisión | Justificación |
|---|---|
| Separar la lógica de negocio de los métodos SOAP | Facilitar el mantenimiento y las pruebas independientes. |
| Utilizar funciones auxiliares | Evitar duplicación de código. |
| Utilizar Decimal | Evitar errores de precisión asociados al manejo de dinero con float. |
| Redondear únicamente el resultado final | Evitar pérdidas de precisión durante las conversiones. |
| Mantener los servicios independientes | Favorecer la autonomía y el bajo acoplamiento. |
| Conservar los pagos reembolsados | Mantener su historial y controlar reembolsos duplicados. |
| Validar el RFC mediante expresiones regulares | Cumplir el formato solicitado sin incorporar servicios externos. |
| Utilizar almacenamiento en memoria para pagos | Cumplir el alcance establecido en el enunciado. |

No se incorporaron dependencias nuevas ni se modificó la estructura de MySQL.

### 4. Pruebas realizadas

Se realizaron pruebas directas mediante Postman.

**Divisas:**

- [x] Listado de monedas.
- [x] Obtención del tipo de cambio con seis decimales.
- [x] Conversión de montos con dos decimales.
- [x] MonedaNoSoportada.
- [x] MontoInvalido.
- [x] SchemaValidationError ante datos incompatibles con el contrato XML.
- [x] Confirmar casos límite adicionales.

**Pagos:**

- [x] Autorización de pagos.
- [x] Consulta de pagos.
- [x] Emisión de facturas.
- [x] Reembolso de pagos.
- [x] Cambio de estado después del reembolso.
- [x] Control de pagos duplicados.
- [x] Control de facturas duplicadas.
- [x] Autorización posterior a un reembolso.
- [x] Pruebas de los demás SOAP Faults, según confirmación del responsable.

Las pruebas de integración con Java y las pruebas REST del enunciado todavía están pendientes.

También queda pendiente consolidar las evidencias y respuestas en la colección compartida de Postman.

### 5. Incidencia de coordinación en Git

Durante la revisión de las ramas remotas se identificó que existían dos implementaciones independientes del servicio de divisas.

Mafer había realizado una implementación en la rama `main`, registrada en el commit `3d14d7b`, mientras Balam desarrollaba el mismo servicio en `feature/soap-divisas`.

La implementación publicada inicialmente en `main` presentaba dos elementos pendientes respecto al contrato:

- Incorporar las monedas EUR y CAD.
- Exponer `convertir()` como operación SOAP.

Para evitar mantener dos implementaciones distintas y garantizar la compatibilidad con el contrato, se decidió utilizar la implementación desarrollada en `feature/soap-divisas`, que ya incluía las tres operaciones, las cuatro monedas y el WSDL correspondiente.

Se creó la rama `fix/soap-divisas`, se recuperaron los archivos de la implementación completa y se integró la corrección mediante el Pull Request #1.

Posteriormente se sincronizó `main` con `develop` y se integraron las ramas de divisas y pagos.

La corrección se realizó sin eliminar commits anteriores, sin reescribir el historial y sin utilizar force push.

#### Medidas propuestas para evitar incidencias similares

- Consultar la distribución de responsabilidades antes de comenzar una funcionalidad.
- Evitar trabajar directamente sobre `main`.
- Crear las ramas de desarrollo a partir de `develop`.
- Comunicar cualquier modificación que afecte a módulos asignados a otro integrante.
- Revisar los Pull Requests antes de fusionarlos.
- Consultar el estado del repositorio antes de iniciar nuevas tareas.

Estas medidas buscan evitar duplicación de esfuerzos y conflictos, sin limitar la posibilidad de que cualquier integrante proponga mejoras en otros módulos.

### 6. Registro de commits

| Commit | Descripción |
|---|---|
| `4225099` | Implementación del servicio de divisas y WSDL. |
| `424e4fb` | Implementación del servicio de pagos y facturación con WSDL. |
| `3d14d7b` | Implementación inicial alternativa de divisas en main. |
| `581e97a` | Corrección del servicio de divisas conforme al contrato. |
| `67194c6` | Integración del Pull Request #1. |
| `514eed3` | Sincronización de develop con main. |
| `d44e975` | Integración de feature/soap-divisas. |
| `6fc6c57` | Integración de feature/soap-pagos. |

### 7. Estado del repositorio al finalizar la jornada

La rama `develop` contiene:

- Ambos servicios SOAP.
- Ambos contratos WSDL.
- La configuración inicial de Spring Boot.
- La configuración inicial de MySQL.
- El documento de acuerdos internos.

Se verificó que las implementaciones SOAP y sus WSDL coinciden con los archivos de sus ramas originales.

Los cambios se publicaron correctamente en GitHub.

### 8. Impacto sobre los demás módulos

Los contratos SOAP ya están disponibles en:

- `api/src/main/resources/wsdl/divisas.wsdl`
- `api/src/main/resources/wsdl/pagos.wsdl`

No se han modificado las entidades, repositorios, controladores, configuración de Maven ni reglas de negocio de la API REST durante esta jornada.

Los compañeros deberán actualizar sus ramas de trabajo desde develop cuando corresponda, evitando sobrescribir modificaciones locales.

### 9. Limitaciones identificadas

El servicio de pagos almacena sus registros en memoria. Si el proceso de Python se reinicia, se pierden los pagos, facturas y contadores.

MySQL conserva los datos de las reservas, por lo que reiniciar el servicio de pagos podría generar inconsistencias entre ambos sistemas.

Esta limitación corresponde al alcance académico de la simulación y deberá explicarse en el documento final de arquitectura.

### 10. Próximas actividades

- [ ] Revisar la configuración actual de Maven.
- [ ] Incorporar las dependencias necesarias para consumir SOAP desde Java 21.
- [ ] Generar clases Java mediante wsimport.
- [ ] Implementar las interfaces y adaptadores SOAP.
- [ ] Traducir SOAP Faults a excepciones de la API REST.
- [ ] Implementar GET /api/v1/divisas.
- [ ] Configurar OpenAPI.
- [ ] Realizar pruebas de integración.
- [ ] Consolidar las evidencias de Postman.
- [ ] Revisar y aprobar los acuerdos pendientes entre los tres integrantes.
