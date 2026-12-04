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

---

## 27 de noviembre de 2026 — Base Java compartida

**Responsable de las actividades registradas:** Balam.

### 1. Objetivo

Preparar los contratos internos y el manejo de errores que necesitan los demás módulos de la API REST, sin depender todavía de la comunicación real con Python.

### 2. Actividades y archivos

Se crearon diez archivos Java, ya disponibles en `develop`:

| Paquete / ubicación | Archivos |
|---|---|
| `api/src/main/java/com/hotelcolibri/api/soap/` | DivisasClient.java, PagosClient.java |
| `api/src/main/java/com/hotelcolibri/api/exception/` | DatosInvalidosException.java, RecursoNoEncontradoException.java, ConflictoException.java, ReglaNegocioException.java, ServicioExternoException.java, ServicioNoDisponibleException.java, GlobalExceptionHandler.java |
| `api/src/test/java/com/hotelcolibri/api/exception/` | GlobalExceptionHandlerTest.java |

Las interfaces definen las tres operaciones de divisas y las cuatro de pagos con tipos Java (String, BigDecimal, List y boolean), sin implementar llamadas SOAP. Se conservan las firmas propuestas en ACUERDOS.md.

Las seis excepciones extienden RuntimeException y reciben un mensaje. GlobalExceptionHandler utiliza @RestControllerAdvice, @ExceptionHandler y ProblemDetail para centralizar las respuestas HTTP 400, 404, 409, 422, 502 y 503.

### 3. Decisiones técnicas

- Separar el contrato interno Java del WSDL y de las futuras clases generadas: Eduardo podrá programar contra interfaces, sin construir XML ni depender directamente de SOAP.
- Diferenciar tipos de excepción por su significado y centralizar la traducción a HTTP.
- Probar el manejador con JUnit y MockMvc, mediante un controlador exclusivo de pruebas y seis casos parametrizados. No se agrega un endpoint de prueba a producción.
- Mantener las dependencias existentes y no alterar el esquema MySQL durante esta etapa.

### 4. Pruebas y correcciones

Se ejecutó la compilación y la prueba específica desde el directorio api:

```powershell
.\mvnw.cmd compile
.\mvnw.cmd "-Dtest=GlobalExceptionHandlerTest" test
```

En la primera ejecución hubo seis errores porque las excepciones no se transformaban en respuestas HTTP. Según el responsable, se corrigió la anotación @RestController por @RestControllerAdvice. La versión publicada del test usa standaloneSetup con el manejador registrado explícitamente.

Resultado reportado el 27/11/2026 a las 12:17:

```text
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Se comprobaron el código HTTP, el campo status y el mensaje detail para las seis excepciones. No se ejecutaron todavía los 18 casos REST del sistema completo ni se probó Java contra Python. La evidencia del resultado debe conservarse junto con las demás pruebas.

### 5. Impacto e integración

Los diez archivos se verificaron en GitHub, rama develop. Eduardo puede usar las interfaces y ambos compañeros pueden utilizar las excepciones compartidas; todavía necesitan acordar sus contratos definitivos y coordinar la base de entidades y repositorios. No se agregaron dependencias ni se modificaron MySQL, los proveedores Python o los WSDL durante esta etapa.

Se publicó un diagrama general provisional de arquitectura y posteriormente se retiró por motivos de presentación visual.

### 6. Siguientes actividades

- [x] Crear interfaces Java y excepciones compartidas.
- [x] Implementar y probar GlobalExceptionHandler.
- [x] Integrar los diez archivos en develop.
- [ ] Revisar el pom.xml y configurar Maven/wsimport para Java 21.
- [ ] Generar clientes SOAP e implementar adaptadores.
- [ ] Traducir SOAP Faults y errores de conexión.
- [ ] Incorporar el tratamiento de errores automáticos de validación.
- [ ] Implementar GET /api/v1/divisas, OpenAPI y pruebas de integración.
- [ ] Consolidar evidencias y revisar los acuerdos pendientes con el equipo.

---

## 3 de diciembre de 2026 — Refactorización de los servicios SOAP

**Responsable de las actividades registradas:** Balam.

### 1. Contexto y recuperación

Se detectó que `soap/pagos_service.py` en develop había sido sustituido por una implementación incompleta, incompatible con el WSDL almacenado. Se recuperó la versión original de feature/soap-pagos mediante el commit `fc53d14`, sin modificar los demás módulos ni reescribir el historial.

Tras la revisión del profesor, se decidió mejorar la implementación interna de ambos proveedores, manteniendo la separación entre lógica de negocio y exposición SOAP, valorada positivamente durante la revisión.

### 2. Cambios y justificaciones

| Cambio | Justificación |
|---|---|
| Sustituir contadores enteros y global por itertools.count(1) y next() | Generar folios consecutivos sin reasignar variables globales ni depender del número de registros. |
| Extraer validar_monto() en ambos proveedores | Hacer explícita la validación y facilitar su reutilización. Se mantiene una función local en cada servicio, sin introducir una dependencia compartida. |
| Sustituir comprobar_folio() por obtener_pago() | Centralizar la búsqueda y validación; devolver el registro original para consultar o modificar sus datos sin repetir accesos al diccionario. |
| Conservar el retorno decimal de convertir() | Respetar el contrato SOAP estandarizado y la interfaz Java BigDecimal. La moneda se incorporará en la representación REST de cotizaciones mediante priceCurrency. |

Los diccionarios y los iteradores siguen siendo estado en memoria; reiniciar el proceso pierde los registros y reinicia las secuencias. La refactorización no incorpora persistencia ni resuelve la coordinación entre múltiples procesos concurrentes.

### 3. Pruebas y verificación

El responsable confirmó pruebas de generación de folios y regresión en Postman para pagos y divisas, incluyendo duplicados, consulta, facturación, reembolso, pagos inexistentes, montos inválidos y conversiones. Se reportó git diff --check sin incidencias. Los archivos WSDL no presentan cambios en la refactorización y se verificó que sus contenidos en develop coinciden con las ramas SOAP originales.

La rama refactor/soap-services modificó exclusivamente los dos archivos Python (32 inserciones y 27 eliminaciones), sin cambiar los demás módulos, dependencias ni contratos.

### 4. Integración

- Commit de refactorización: `853b44b`.
- Integración en develop: `6f49078`, verificada en GitHub.

### 5. Pendientes

- Incorporar las unidades monetarias en las cotizaciones REST, coordinando el cambio con Eduardo.
- Configurar Maven/wsimport y generar las clases Java desde los WSDL.
- Implementar adaptadores, traducción de errores SOAP, endpoint REST de divisas y OpenAPI.
- Realizar las pruebas de integración Java-Python y consolidar evidencias.

---

## 3 de diciembre de 2026 — Integración Java-SOAP-REST y cierre de infraestructura

**Responsable de las actividades registradas:** Balam.

### 1. Objetivo y resultado

Integrar los servicios SOAP de Python con Spring Boot, dejar disponibles los clientes internos para el módulo de reservas y centralizar la traducción de errores a HTTP. La implementación se incorporó a develop mediante el Pull Request #4.

### 2. PRIORIDAD PARA EDUARDO: unidades monetarias en cotizaciones y pagos

> **Actualización posterior (03/12):** la propuesta inicial de conservar un retorno SOAP exclusivamente decimal fue sustituida por la corrección solicitada por el profesor. Véase la entrada «Corrección del contrato de divisas y evidencias SOAP» al final de esta bitácora. Sigue pendiente verificar las unidades monetarias en REST.

> [!IMPORTANT]
> **Observación del profesor pendiente de resolver en la capa REST de reservas.** Una cantidad monetaria aislada no identifica su unidad: el consumidor debe saber si el monto corresponde a MXN, USD, EUR o CAD. Eduardo debe incorporar y verificar esta información al implementar la cotización y la composición del pago. No dar este punto por terminado hasta comprobar las respuestas REST.

La observación ya se había registrado durante la refactorización SOAP. La solución propuesta conserva el contrato existente: `convertir(monto, origen, destino)` retorna un decimal en SOAP y BigDecimal en Java. El destino de la conversión se conoce por el parámetro de entrada. No es necesario cambiar unilateralmente el WSDL ni devolver un número como texto con el símbolo de moneda.

**Acciones para Eduardo, en coordinación con Balam:**

- En `GET /api/v1/reservas/{id}/cotizacion?moneda=USD`, incluir explícitamente el monto y su moneda en la respuesta; en la representación JSON-LD propuesta, utilizar `PriceSpecification`, `price` y `priceCurrency`.
- Conservar el total de la reserva en MXN. Para cotizar o pagar en otra moneda, utilizar `DivisasClient.convertir(totalMxn, "MXN", moneda)`; mantener BigDecimal y no volver a convertir ni redondear innecesariamente el resultado.
- Normalizar y validar la moneda solicitada (MXN, USD, EUR, CAD). Usar la misma moneda validada para la conversión, la autorización mediante PagosClient y la respuesta REST.
- En un pago aprobado, almacenar el folio, la moneda efectivamente pagada y el monto pagado, sin confundirlos con totalMxn. Si falla la conversión o la autorización, no confirmar la reserva.
- En las representaciones de reserva, distinguir la moneda del total base (MXN) de la moneda del pago; acordar los nombres definitivos de los campos y documentarlos en OpenAPI.
- Comprobar con Postman las cuatro monedas y el rechazo de una moneda no soportada (400), así como la consistencia del monto y moneda de la autorización.

Ejemplo propuesto de cotización JSON-LD para una reserva de 5400 MXN:

```json
{
  "@context": "https://schema.org",
  "@type": "PriceSpecification",
  "price": 300.00,
  "priceCurrency": "USD"
}
```

| Moneda solicitada | Monto esperado |
|---|---:|
| MXN | 5400.00 |
| USD | 300.00 |
| EUR | 257.14 |
| CAD | 415.38 |

Son valores esperados con las tasas fijas actuales, no resultados de pruebas REST de reservas ya realizadas. La conversión Java-Python sí fue comprobada. Si el profesor requiere que la unidad forme parte del retorno SOAP y no solamente de la representación REST, deberá acordarse y verificarse el cambio de contrato antes de regenerar clientes. No se ha modificado ese retorno ni se ha confirmado la aprobación del profesor de esta solución.

### 3. Implementación y decisiones técnicas

| Componente | Trabajo integrado |
|---|---|
| pom.xml | Metro JAX-WS 4.0.4, plugin jaxws-maven-plugin con dos ejecuciones wsimport en generate-sources; Springdoc OpenAPI 3.2.1. Se conservó la dependencia de validación. |
| WSDL | Se eliminó exclusivamente el espacio anterior a la declaración XML de divisas.wsdl que impedía su procesamiento. No cambió el contrato funcional. |
| SoapClientFactory | Componente Spring que crea clientes generados para divisas y pagos, configura su endpoint y tiempos de espera mediante BindingProvider. |
| DivisasSoapAdapter / PagosSoapAdapter | Implementan las interfaces existentes DivisasClient y PagosClient. Los servicios de negocio no necesitan importar clases generadas ni construir XML. |
| SoapExecutor | Centraliza la ejecución, traducción de Faults conocidos, detección de respuestas nulas, Faults sin código y errores de conexión. |
| GlobalExceptionHandler | Nombres de métodos descriptivos; conserva las seis excepciones compartidas y añade tratamiento de JSON inválido, validación de cuerpos y parámetros, tipos incorrectos y parámetros ausentes. |
| DivisasController | GET /api/v1/divisas, con inyección de DivisasClient y documentación de respuestas 200, 502 y 503. |
| ApiApplication / application.properties | Metadatos OpenAPI, Swagger UI, endpoints SOAP configurables y tiempos de conexión de 3000 ms y solicitud de 5000 ms. |
| README.md | Guía de instalación, arranque, servicios y reproducción de pruebas; sin resultados parciales ni entregables inexistentes. |

Los clientes se generan en paquetes separados `com.hotelcolibri.api.soap.generated.divisas` y `com.hotelcolibri.api.soap.generated.pagos`. Los archivos generados en target no se versionan. Las seis clases de excepción conservan su diseño mínimo: identifican el tipo de error y el manejador determina la respuesta HTTP.

### 4. Mapeo de errores implementado

| HTTP | Causas SOAP traducidas |
|---|---|
| 400 | MonedaNoSoportada, MontoInvalido, RfcInvalido |
| 404 | PagoInexistente |
| 409 | PagoDuplicado, FacturaDuplicada, PagoYaReembolsado, PagoNoFacturable |
| 422 | PagoRechazado, TokenInvalido |
| 502 | Fault desconocido o sin código, respuesta nula u otro WebServiceException no identificado como error de conexión |
| 503 | Error de conexión, timeout de socket o host desconocido detectado en la cadena de causas |

El manejador REST también devuelve Problem Details para las validaciones automáticas cubiertas. Se comprobó el tipo de contenido application/problem+json en el 503 real. No se afirma cobertura de todos los errores posibles del framework ni de todas las fallas distribuidas.

### 5. Pruebas y evidencias

Ejecución conjunta reportada el 03/12/2026 a las 17:28:15, con ambos proveedores Python en ejecución:

```powershell
.\mvnw.cmd "-Dtest=DivisasSoapIT,PagosSoapIT,ServicioNoDisponibleIT,SoapExecutorTest,GlobalExceptionHandlerTest,DivisasControllerTest" test
```

| Clase de prueba | Casos exitosos |
|---|---:|
| DivisasSoapIT | 5 |
| PagosSoapIT | 9 |
| ServicioNoDisponibleIT | 2 |
| SoapExecutorTest | 4 |
| GlobalExceptionHandlerTest | 11 |
| DivisasControllerTest | 3 |
| **Total** | **34** |

```text
Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Las pruebas de indisponibilidad apuntan a puertos locales libres (19991 y 19992), de modo que no es necesario detener los proveedores reales. Las pruebas de controlador y manejador usan MockMvc; los fallos inesperados se simulan en pruebas unitarias. Se revisaron también HTTP 200 con las cuatro monedas, HTTP 503 al detener divisas y Swagger UI en una ejecución local.

Las advertencias de Mockito por carga dinámica del agente Java y de Git por LF/CRLF no impidieron la ejecución ni el commit. Las 34 pruebas no equivalen a los 18 casos funcionales REST del enunciado. Queda pendiente comprobar específicamente el vencimiento real de tiempos de espera ante un servicio lento, los casos adicionales no cubiertos y consolidar las evidencias Postman.

### 6. Incidencias y correcciones

- MySQL no estaba iniciado en el entorno local; se inició el servicio y se configuraron las credenciales mediante DB_USERNAME y DB_PASSWORD.
- Spring Data JPA no pudo crear la consulta derivada findByHuespedID, porque Huesped tiene la propiedad id. Se corrigió por findByHuesped_Id en ReservaRepository.java, en un commit separado dentro del mismo PR, para desbloquear el arranque. Eduardo debe conservar esa corrección al actualizar su rama.
- Se restauró package-info.java, se eliminaron cambios cosméticos del WSDL y POM, se protegió SoapExecutor ante códigos de Fault nulos y se renombraron los manejadores.
- Al cambiar de rama, Windows impidió reemplazar divisas.wsdl (unlink failed). No hubo pérdida de trabajo: se comprobó que el archivo local era idéntico al de origin/develop, se preparó ese archivo con git add y se realizó git merge --ff-only origin/develop sin crear otro commit. La copia local quedó limpia y sincronizada.
- Se ejecutó clean spring-boot:run desde develop; el registro compartido muestra BUILD SUCCESS y cierre ordenado de Hikari. Falta conservar las líneas de arranque de Tomcat y ApiApplication como evidencia explícita.

### 7. Integración y coordinación

| Commit | Cambio |
|---|---|
| 9ed4960 | Integración SOAP, REST, OpenAPI y pruebas. |
| 9d63695 | Corrección de consulta de reservas por identificador de huésped. |
| 0bbfc93 | Merge del Pull Request #4 hacia develop. |

Ambos adaptadores, el manejo de errores y el endpoint de divisas están disponibles en develop. Eduardo debe inyectar DivisasClient y PagosClient en su servicio de reservas; no duplicar clientes, proveedores ni lógica de conversión. Mafer puede reutilizar las excepciones y el manejo de validaciones. Los compañeros deben incorporar develop en sus ramas de trabajo, preservando sus cambios.

### 8. Próximas actividades

- [ ] **Eduardo: incorporar y comprobar las unidades monetarias en cotización y pago REST (prioridad alta, sección 2).**
- [ ] Revisar integración de habitaciones, huéspedes, reservas y composición SOAP.
- [ ] Ejecutar los 18 casos REST del enunciado, incluyendo cotizaciones, pagos, cancelación, facturación, JSON-LD y caída de servicios.
- [ ] Consolidar colección Postman, evidencias y documento final de arquitectura.
- [ ] Revisar contribuciones, acuerdos pendientes y publicación final en main.

---

## 3 de diciembre de 2026 — Corrección del contrato de divisas y evidencias SOAP

**Responsable de las actividades registradas:** Balam.

### 1. Observación del profesor y solución

El profesor solicitó identificar explícitamente la moneda de destino en la respuesta SOAP de `convertir`. Esta aclaración sustituye la propuesta anterior de conservar exclusivamente un retorno decimal en SOAP. Se conserva el importe numérico y se añade un campo independiente con la moneda normalizada; no se concatena la unidad al importe.

| Archivo | Cambio |
|---|---|
| `soap/divisas_service.py` | La función devuelve el monto redondeado a dos decimales y la moneda de destino normalizada. Spyne expone ambos valores mediante `_returns=(SpyneDecimal, Unicode)` y `_out_variable_names=("convertirResult", "monedaDestino")`. |
| `api/src/main/resources/wsdl/divisas.wsdl` | Se añade `monedaDestino` de tipo `xs:string` a `convertirResponse`, conservando `convertirResult` de tipo `xs:decimal`. |
| `api/src/main/java/com/hotelcolibri/api/soap/DivisasSoapAdapter.java` | Consume ambos parámetros de salida generados por wsimport mediante `Holder<BigDecimal>` y `Holder<String>`. Devuelve el importe a través de la interfaz interna existente. |

Respuesta comprobada en Postman para 5400 MXN a USD:

```xml
<tns:convertirResponse xmlns:tns="http://hotelcolibri.mx/divisas">
    <tns:convertirResult>300.00</tns:convertirResult>
    <tns:monedaDestino>USD</tns:monedaDestino>
</tns:convertirResponse>
```

`DivisasClient.convertir(BigDecimal, String, String)` conserva su retorno `BigDecimal`; los consumidores internos de Java no necesitan cambiar su firma. El adaptador recibe la moneda, pero actualmente no verifica su valor ni la devuelve a través de esa interfaz. No se modificaron las demás operaciones SOAP ni el proveedor de pagos. La corrección fue comprobada localmente; no se registra una aprobación posterior del profesor.

**Responsabilidad pendiente de Eduardo:** cotizaciones y pagos REST deben identificar sus unidades monetarias, mantener `totalMxn`, utilizar la misma moneda validada al convertir y autorizar, y persistir monto y moneda del pago aprobado. La representación SOAP no sustituye la representación REST (`price` y `priceCurrency` en la cotización JSON-LD propuesta).

### 2. Evidencias directas en Postman

Se confirmaron 24 capturas PNG en las carpetas correspondientes y se revisaron las respuestas de los 24 ejemplos exportados (8 HTTP 200 y 16 SOAP Fault con HTTP 500).

| Colección | Operaciones | Ejemplos | Capturas |
|---|---:|---:|---:|
| `DivisasService.postman_collection.json` | 3 | 6 | 6 |
| `PagosService.postman_collection.json` | 4 | 18 | 18 |
| **Total** | **7** | **24** | **24** |

Las colecciones se guardan en `docs/`. Evidencias: `docs/evidencias/soap-divisas/` y `docs/evidencias/soap-pagos/`.

Divisas: listado de cuatro monedas, tipo de cambio USD/EUR, conversión MXN/USD con moneda explícita, moneda no soportada en tipo de cambio y conversión, monto inválido.

Pagos: autorización, consulta de pago aprobado y reembolsado, factura, reembolso, pagos y facturas duplicados, reembolso repetido, pago no facturable, pago inexistente en tres operaciones, RFC inválido, monto inválido, moneda no soportada, token inválido y rechazo con ambos tokens de rechazo reconocidos.

El flujo histórico de pago utilizó `PAG-000013` y produjo `FAC-000005`; dichos folios no son fijos. Para reproducirlo se autoriza un nuevo pago con referencia única, se actualiza la variable `FolioPago` y se consulta, factura y reembolsa en ese orden. El estado de pagos se pierde al reiniciar Python. Los ejemplos documentan respuestas históricas; no equivalen a un conjunto automatizado de aserciones. Se indicó corregir la petición principal de reembolso para usar `FolioPago`; la última exportación corregida aún debe verificarse.

### 3. Regresión automatizada

Con ambos proveedores Python activos, se ejecutó desde `api`:

```powershell
.\mvnw.cmd clean "-Dtest=DivisasSoapIT,PagosSoapIT,ServicioNoDisponibleIT,SoapExecutorTest,GlobalExceptionHandlerTest,DivisasControllerTest" test
```

Resultado reportado el 03/12/2026 a las 20:30:22 (UTC-06:00):

```text
Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 16.879 s
```

Se comprobó la regeneración de clientes y la regresión de la infraestructura cubierta por esas pruebas. La presencia de `monedaDestino` se comprobó directamente en Postman; las 34 pruebas existentes no constituyen una nueva prueba automatizada específica del campo ni sustituyen los 18 casos REST del enunciado.

### 4. Integración y pendientes

Se incorporó el commit `49c8bd7` (`feat: habitaciones y huespedes`) mediante `git merge --ff-only origin/develop`, sin conflictos ni pérdida de cambios locales. Agrega ocho archivos de controladores, servicios, repositorios, DTO y datos iniciales de habitaciones y huéspedes. Se verificó sincronización 0/0 y los conteos de 6 y 18 capturas. Esta integración ocurrió después de la ejecución de las 34 pruebas indicada arriba; falta repetirlas sobre el código integrado y comprobar funcionalmente el módulo de Mafer.

Se prepara un único commit directo a `develop` con código SOAP, WSDL, adaptador, colecciones, capturas y documentación, según la decisión del responsable. No se registra todavía un commit ni push exitoso de esta corrección.

Pendientes: verificar la exportación final de pagos, repetir pruebas tras la integración, publicar y verificar los archivos en GitHub; completar reservas, los 18 casos REST, pruebas de los módulos de negocio y el PDF final de arquitectura. La revisión colectiva de acuerdos sigue pendiente.

---

## 4 de diciembre de 2026 — Cierre técnico e integración final

**Responsable del registro:** Balam. Las aportaciones de Mafer y Eduardo se identifican por sus commits y archivos publicados. Esta entrada actualiza los pendientes históricos; no supone una aprobación colectiva de las decisiones de integración.

### 1. Consolidación de servicios y módulos de negocio

El commit `2c94e10` publicó la corrección del contrato de divisas (`convertirResult` y `monedaDestino`), el adaptador Java, las colecciones SOAP y las 24 capturas. La integración de habitaciones y huéspedes de Mafer continuó con las validaciones de `a5acb85` y los DTOs semánticos de `edd0608`.

Ante la ausencia de una implementación publicada de reservas durante la revisión previa a la entrega, Balam creó `feature/reservas-rescate` desde `edd0608`. Se implementaron creación, consulta y filtros de reservas, disponibilidad por fechas y capacidad, cotización, pago, facturación, cancelación con reembolso y transiciones de llegada y salida. Se añadieron DTOs JSON-LD, validaciones de entrada y bloqueos pesimistas para operaciones críticas. El commit `b8026e5` incluyó el módulo, la colección REST y 22 capturas.

En `2e7010a` se completó la representación JSON-LD de habitaciones y la validación de `activa`; la actualización completa exige indicar explícitamente dicho valor. Se incorporaron nueve pruebas complementarias, sus capturas y ejemplos en la colección REST. Se conservaron los servicios y repositorios de habitaciones y huéspedes de Mafer.

### 2. Integración de las aportaciones de Eduardo

Eduardo publicó `3b71a0d` y `150d081` en develop. Su implementación alternativa incluía reservas, disponibilidad, cotizaciones, pagos, facturación, reembolso y transiciones de estado. La comparación identificó diferencias en los contratos de respuesta, validaciones, filtros de disponibilidad, JSON-LD y control de concurrencia. También incorporó build-helper-maven-plugin para registrar las fuentes generadas por wsimport y un cambio en api/mvnw.

Para conservar la implementación ya probada, Balam creó integration/entrega-final desde `2e7010a`, unió los historiales con `git merge --no-commit --no-ff -s ours 150d081` y recuperó selectivamente api/pom.xml y api/mvnw desde `150d081`. El resultado se registró en el merge `5870593`. El modelo de reservas de la base compartida y las aportaciones previas de ambos compañeros permanecen en el sistema. La implementación alternativa de Eduardo queda en el historial, pero no es la que se ejecuta en la versión integrada. No se eliminaron commits ni se empleó force push.

La decisión se adoptó para cerrar la entrega con una versión comprobada. Queda pendiente su revisión colectiva; no se registra una aceptación de los compañeros que no esté acreditada.

### 3. Pruebas y evidencias

| Verificación | Resultado |
|---|---|
| Pruebas directas SOAP en Postman | 24 ejemplos y 24 capturas: 6 de divisas y 18 de pagos |
| Pruebas REST en Postman | 22 capturas de casos obligatorios y 9 complementarias de habitaciones |
| Maven sobre la integración 5870593 | 19 pruebas, 0 fallos, 0 errores, 0 omitidas; BUILD SUCCESS |
| Regresión automatizada de aceptación sobre 5870593 | 18/18 casos aprobados; 28 peticiones registradas |

Maven terminó el 04/12 a las 02:42:43 y compiló 67 fuentes Java; se verificaron los clientes generados, MySQL y el contexto Spring. Las 34 pruebas reportadas anteriormente corresponden a otra selección de pruebas de infraestructura.

En la exportación original de Postman se detectaron metadatos HTTP incoherentes con algunos cuerpos de respuesta. Se normalizaron los metadatos y se conservaron los cuerpos; algunas capturas posteriores mostraban ejemplos guardados. Para despejar esa incertidumbre, se realizó una regresión real el 04/12 a las 02:53:56–02:53:59 en una base separada, con API en 18080 y proveedores SOAP en 18001 y 18002. El registro confirma la reserva de 5400 MXN, conversiones de 300 USD, 257.14 EUR y 415.38 CAD, pago confirmado, factura, rechazo sin cambio de estado, cancelación, reembolso verificado directamente mediante SOAP, liberación de fechas, JSON-LD y respuesta 503 sin trazas internas. Los casos 02, 10, 13 y 18 quedaron corroborados con respuestas reales.

El commit `0c543d9` publicó tests/regresion_hotel_colibri.py y docs/evidencias/regresion/resultados.json. El script exige el commit probado y una instalación limpia; el README explica cómo reproducirlo sin modificar la base original. La colección REST conserva los ejemplos históricos y la regresión aporta evidencia independiente. En total se recopilaron 55 capturas y tres colecciones Postman.

### 4. Aportaciones registradas

- **Balam:** proveedores SOAP, WSDL, integración Java-SOAP, infraestructura de errores, implementación e integración final de reservas, ampliación semántica, validaciones, colecciones, evidencias, regresión y README.
- **Mafer:** gestión de habitaciones y huéspedes, persistencia, datos iniciales, validaciones y DTOs semánticos iniciales.
- **Eduardo:** modelo y repositorio de reservas de la base compartida, implementación alternativa de reservas y composición, y configuración Maven incorporada a la versión integrada.

### 5. Alcance y pendientes de cierre

La implementación integrada cumple los 18 casos de aceptación verificados. No se ejecutaron pruebas específicas de concurrencia ni de recuperación ante un fallo de MySQL posterior a una operación SOAP exitosa. Los pagos son simulados y sus registros se pierden al reiniciar el proveedor; no existen transacciones distribuidas ni compensación automática ante un fallo de persistencia posterior a una autorización.

El README definitivo se publicó en la rama de integración. Queda pendiente incorporar el PDF de arquitectura y diseño, revisar colectivamente las decisiones, publicar la versión de entrega y realizar la defensa. Por decisión comunicada por Balam, BITACORA.md y ACUERDOS.md se conservan como documentación interna de develop y no formarán parte del árbol final de main.

---

## 4 de diciembre de 2026 — Revisión de calidad y regresión final

**Responsable del registro:** Balam.

Antes de cerrar la implementación se efectuó una revisión independiente asistida por IA contra el enunciado. Se seleccionaron mejoras concretas de bajo impacto sobre los contratos y se aplicaron en `refactor/revision-final`, commit `5c0eccd`, a partir de `integration/entrega-final`.

| Cambio | Justificación |
|---|---|
| Validación de importe y moneda en DivisasSoapAdapter | Rechazar respuestas SOAP incoherentes con 502 y tolerar la ausencia del campo opcional monedaDestino. |
| Manejo selectivo de integridad MySQL (1062) | Traducir duplicados a 409 sin clasificar otras violaciones como conflictos. |
| CrearHabitacionRequest y HuespedRequest | Separar contratos de entrada y entidades JPA, preservando los campos y validaciones. |
| Nomenclatura camelCase en Reserva y limpieza de código sin uso | Mejorar legibilidad sin cambiar columnas ni relaciones de MySQL. |
| OpenAPI y mensajes específicos de validación | Mejorar descubribilidad y claridad de respuestas HTTP. |
| Pruebas adicionales y EXPECTED_COMMIT opcional en el script de regresión | Comprobar los cambios y reproducir pruebas en versiones identificadas. |

No se modificaron los WSDL, las dependencias, las reglas de negocio, los bloqueos ni las representaciones JSON-LD. La revisión del código publicado confirmó los cambios principales.

Resultados reportados de Maven: 32/32 pruebas de clean test y 16/16 de integración SOAP seleccionadas explícitamente. La regresión de aceptación del 04/12, entre las 03:45:24 y 03:45:25 (UTC-06:00), registró 28 peticiones y 18/18 casos aprobados sobre `5c0eccd1cc1e309061f7f77f464fa2214ba191f6`. Se revisó el JSON completo, incluyendo importes, estados, HTTP 503 y reembolso confirmado por SOAP. La evidencia nueva se conserva por separado en docs/evidencias/regresion-final/resultados.json; la histórica no se sustituye. Los registros Maven se reportaron por el responsable de la ejecución, no se volvieron a ejecutar durante esta revisión.

Limitaciones: la compatibilidad con un proveedor que omita monedaDestino se probó mediante mocks, no mediante otro proveedor real; una conversión positiva que redondee a cero puede producir 502. No se realizaron pruebas reales de colisiones concurrentes de unicidad ni de recuperación distribuida. Se conserva la base original y se utilizó un esquema aislado según el registro de ejecución.

El cierre técnico queda sujeto a la publicación de la evidencia, integración de ramas y revisión documental final. Se mantienen pendientes el PDF y la revisión colectiva de decisiones internas.
