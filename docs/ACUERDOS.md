# Hotel Colibrí — Acuerdos internos de desarrollo

**Versión:** 0.1 · **Fecha:** 26/11/2026  
**Equipo:** Balam, Eduardo y Mafer  
**Estado:** propuesta inicial, pendiente de revisión y aprobación colectiva.

> Guía interna de coordinación. No sustituye el enunciado oficial ni el PDF de arquitectura y diseño que entregaremos. Los requisitos del profesor tienen prioridad. Las decisiones propias aquí descritas son propuestas, no obligaciones definitivas ni funcionalidades ya implementadas.

## 1. Propósito y revisión colaborativa

Queremos trabajar en paralelo, reducir dependencias y conflictos de Git, mantener contratos compatibles y comprender el sistema completo.

Los tres integrantes tienen la libertad y responsabilidad de detectar fallas de diseño, errores de implementación, inconsistencias entre contratos, reglas incompletas, dependencias innecesarias, problemas de integración, incumplimientos del enunciado y oportunidades de simplificación o mejora. Cualquiera puede proponer modificaciones aunque no pertenezcan a su módulo.

Proceso: detectar → proponer y explicar el impacto → evaluar entre los tres → acordar → actualizar este documento e informar a los afectados → implementar y verificar. Mientras un acuerdo esté vigente, todos lo respetamos. Priorizamos el cumplimiento del enunciado, simplicidad, bajo acoplamiento, mantenibilidad y comprensión del código.

## 2. Alcance y arquitectura

Sistema de reservas hoteleras con API REST como fachada, dos servicios SOAP independientes y MySQL. El consumidor externo no necesita conocer WSDL, Faults ni puertos SOAP.

```mermaid
flowchart TD
    C["Cliente / Postman"] -->|"HTTP / JSON"| A["API REST · Java · 8080"]
    A -->|"JPA / JDBC"| M[("MySQL · hotel_colibri · 3306")]
    A -->|"SOAP 1.1 / XML"| D["Divisas · Python · 8001"]
    A -->|"SOAP 1.1 / XML"| P["Pagos y facturación · Python · 8002"]
```

| Componente | Responsabilidad | Consumidor |
|---|---|---|
| Divisas | Monedas, tasas y conversión | API REST |
| Pagos | Autorización, consulta, reembolso y factura simulados | API REST |
| API REST | Habitaciones, huéspedes, reservas y composición de servicios | Cliente / Postman |
| MySQL | Persistencia de los datos del hotel | API REST |

Se propone incluir huéspedes y JSON-LD por su relación con la rúbrica y las pruebas. No se propone frontend, autenticación, Docker, servicios de pago reales ni despliegue en la nube.

## 3. Tecnologías y entorno

| Tecnología | Versión / configuración |
|---|---|
| Python | 3.11; entorno virtual local en soap/.venv |
| Spyne | 2.14.0 |
| lxml | 6.1.3 |
| pytz | 2026.6 |
| Java | 21 |
| Spring Boot | 4.2.0 |
| Maven | Wrapper incluido |
| MySQL | 8.0; esquema hotel_colibri |
| Postman | Pruebas SOAP y REST |
| Git / GitHub | Repositorio privado compartido |

Dependencias iniciales: Spring Web MVC, Spring Data JPA, MySQL Connector/J. Las dependencias de integración, wsimport, OpenAPI y validación se incorporarán cuando se acuerden y se compruebe su compatibilidad. Cada integrante usa su propia base local y configura DB_USERNAME y DB_PASSWORD sin guardar credenciales en Git. El entorno inicial fue comprobado en Windows; cada integrante verificará su instalación.

## 4. Distribución propuesta

| Integrante | Responsabilidades | Rama propuesta |
|---|---|---|
| Balam | Ambos SOAP, WSDL y Faults; clientes Java con wsimport; traducción de errores; configuración compartida y OpenAPI; GET /api/v1/divisas; pruebas SOAP e integración técnica | feature/soap-integracion |
| Eduardo | Reservas, disponibilidad, fechas, traslapes, cálculo de total, estados, cotización, composición de pagos/reembolsos/facturas, persistencia, JSON-LD de reservas y cotizaciones, pruebas de negocio | feature/reservas |
| Mafer | Habitaciones y huéspedes: CRUD, validaciones básicas, datos iniciales, JSON-LD de sus entidades, pruebas propias; organización de colección y evidencias | feature/habitaciones-huespedes |

Arquitectura, glosario, documentación final, integración y defensa: responsabilidad compartida. Cada integrante genera sus propias pruebas y evidencias; Mafer organiza los archivos, no tiene que probar por sí sola todo el sistema.

## 5. Trabajo paralelo y base común

Balam puede desarrollar y probar SOAP sin Java ni MySQL. Mafer puede desarrollar habitaciones y huéspedes sin SOAP ni las operaciones de reservas. Eduardo requiere los modelos y repositorios de habitaciones y huéspedes, y contratos Java de divisas y pagos; no necesita sus implementaciones completas para empezar.

Antes de crear las ramas individuales se propone acordar y construir una base mínima compilable en develop.

| Elemento común propuesto | Para quién |
|---|---|
| Habitacion.java, TipoHabitacion.java, HabitacionRepository.java | Eduardo y Mafer |
| Huesped.java, HuespedRepository.java | Eduardo y Mafer |
| Reserva.java, EstadoReserva.java, ReservaRepository.java | Eduardo y, cuando corresponda, Mafer/Balam |
| DivisasClient.java, PagosClient.java | Balam y Eduardo |
| Excepciones compartidas y GlobalExceptionHandler.java | Los tres |
| pom.xml, application.properties | Los tres |
| Contratos REST (URI, parámetros, DTO, respuestas y errores) | Los tres |

Los nombres, firmas, restricciones JPA y responsables de implementar estos archivos se deben revisar y aprobar entre los tres. No es necesario crear módulos completos ni controladores antes de repartir el trabajo.

### 5.1. Repositorios sugeridos (pendientes de aprobación)

```java
public interface HabitacionRepository extends JpaRepository<Habitacion, Long> {
    Optional<Habitacion> findByNumero(String numero);
    boolean existsByNumero(String numero);
    List<Habitacion> findByActivaTrue();
}

public interface HuespedRepository extends JpaRepository<Huesped, Long> {
    Optional<Huesped> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
}
```

ReservaRepository extendería JpaRepository<Reserva, Long>. Pendiente de acordar las firmas de consultas de traslape, disponibilidad, existencia de reservas por habitación y filtros de reservas. Los métodos heredados (findById, save, findAll) no se duplican.

### 5.2. Pruebas independientes

Eduardo podrá usar implementaciones simuladas de DivisasClient y PagosClient o mocks en las pruebas, y crear habitaciones y huéspedes de prueba directamente a través de los repositorios compartidos. Se debe acordar la estrategia concreta de pruebas y cómo arrancar la API mientras no existan los clientes reales. Las simulaciones no se usarán en la versión final. Mafer y Balam prueban sus módulos de forma independiente; después se repiten las pruebas con los servicios reales.

## 6. Estructura propuesta y propiedad de archivos

```text
hotel-colibri/
  soap/
    divisas_service.py
    pagos_service.py
    requirements.txt
  api/
    pom.xml
    src/main/java/com/hotelcolibri/api/
      ApiApplication.java
      habitaciones/
      huespedes/
      reservas/
      soap/
      config/
      exception/
    src/main/resources/
      application.properties
      wsdl/
        divisas.wsdl
        pagos.wsdl
    src/test/java/com/hotelcolibri/api/
  docs/
    ACUERDOS.md
    arquitectura_y_diseno.pdf
    hotel-colibri.postman_collection.json
    evidencias/
  .gitignore
  README.md
```

Balam mantiene soap/ (Python), api/.../soap/, config/, exception/, WSDL y pom.xml. Eduardo mantiene reservas/. Mafer mantiene habitaciones/ y huespedes/. Los archivos comunes y los documentos se coordinan para evitar ediciones simultáneas. La disponibilidad propuesta pertenece a Eduardo aunque la URI esté bajo /habitaciones. Cualquier modificación que afecte a otro módulo se comunica antes.

## 7. Arquitectura interna REST

Controller → Service → Repository → MySQL. Los controladores gestionan HTTP, los servicios las reglas de negocio, los repositorios la persistencia. Los clientes SOAP se consumen desde la capa de servicio. Entidades JPA y DTOs de entrada/salida se mantienen separados cuando sea necesario, especialmente para JSON-LD.

Ejemplo de nombres: Habitacion, HabitacionRepository, HabitacionService, HabitacionController, CrearHabitacionRequest, HabitacionResponse.

## 8. Modelo de datos propuesto

| Entidad | Atributos Java propuestos |
|---|---|
| Habitacion | id: Long; numero: String (único); tipo: TipoHabitacion; capacidad: Integer; precioPorNoche: BigDecimal (MXN); activa: Boolean |
| Huesped | id: Long; nombre: String; correo: String (único, válido); telefono: String |
| Reserva | id: Long; habitacion: Habitacion; huesped: Huesped; fechaEntrada: LocalDate; fechaSalida: LocalDate; numeroHuespedes: Integer; estado: EstadoReserva; totalMxn: BigDecimal; folioPago: String; monedaPago: String; montoPagado: BigDecimal; folioFactura: String |

Relaciones: Reserva → Habitacion y Reserva → Huesped, ambas ManyToOne. Propuesta: identificadores autogenerados, estados y tipos como texto en MySQL, campos de pago y factura inicialmente nulos, capacidad y precio positivos, habitación activa inicialmente. Pendiente: acordar nombres exactos de columnas, restricciones, precisión decimal, anotaciones y validación de cada campo.

TipoHabitacion: SENCILLA, DOBLE, SUITE.  
EstadoReserva: PENDIENTE, CONFIRMADA, EN_CURSO, FINALIZADA, CANCELADA.

Datos iniciales obligatorios:

| Número | Tipo | Capacidad | Precio por noche MXN |
|---|---|---:|---:|
| 101 | SENCILLA | 1 | 1200.00 |
| 102 | DOBLE | 2 | 1800.00 |
| 201 | SUITE | 4 | 3500.00 |

Propuesta: carga automática idempotente (no duplicar ni sobrescribir cambios al reiniciar).

## 9. Reglas de negocio

- Fechas válidas: entrada no anterior al día actual; salida posterior a entrada. Validar según el enunciado.
- No traslape: no se permiten reservas no canceladas superpuestas para una habitación. Condición: nuevaEntrada < salidaExistente && nuevaSalida > entradaExistente. La salida de una puede coincidir con la entrada de otra.
- Número de huéspedes positivo y no superior a la capacidad.
- Total MXN = noches × precio por noche. Se calcula y almacena en el servidor, no lo proporciona el cliente. Un cambio posterior del precio no modifica el total existente.
- Habitación inactiva no es reservable. No eliminar habitaciones con reservas; se desactivan.
- El pago utiliza la moneda solicitada y una referencia RES-{id}. Convertir si no es MXN.
- Facturar únicamente reservas pagadas en los estados permitidos, una vez por reserva.
- Cancelar una reserva confirmada requiere reembolso exitoso antes de marcarla CANCELADA.
- Pendiente de acordar cómo proteger las operaciones concurrentes para evitar traslapes y pagos simultáneos.

## 10. Ciclo de vida

```mermaid
stateDiagram-v2
    [*] --> PENDIENTE
    PENDIENTE --> CONFIRMADA: Pago aprobado
    PENDIENTE --> CANCELADA: Cancelar
    CONFIRMADA --> CANCELADA: Reembolso y cancelación
    CONFIRMADA --> EN_CURSO: Check-in
    EN_CURSO --> FINALIZADA: Check-out
```

| Estado | Pagar | Cancelar | Check-in | Check-out | Facturar |
|---|---|---|---|---|---|
| PENDIENTE | Sí | Sí | No | No | No |
| CONFIRMADA | No | Sí, reembolso | Sí | No | Sí |
| EN_CURSO | No | No | No | Sí | Sí |
| FINALIZADA | No | No | No | No | Sí |
| CANCELADA | No | No | No | No | No |

Facturar no cambia el estado y solo se permite una vez. Las transiciones inválidas devuelven 409.

## 11. Contratos SOAP establecidos por el profesor

Se conservan operaciones, parámetros, tipos, namespaces, puertos y Faults del enunciado. SOAP 1.1, parámetros obligatorios (min_occurs=1), validación lxml, servicios ejecutables en procesos independientes. El enunciado es la referencia definitiva para detalles.

### Divisas

- Archivo: divisas_service.py; clase DivisasService; nombre Divisas.
- Namespace: http://hotelcolibri.mx/divisas
- Puerto: 8001; WSDL: http://localhost:8001/?wsdl

| Operación | Parámetros | Retorno | Faults (prefijo Client.) |
|---|---|---|---|
| listarMonedas | — | Array(Unicode) | — |
| obtenerTipoCambio | origen, destino: string | decimal, 6 decimales | MonedaNoSoportada |
| convertir | monto: decimal; origen, destino: string | decimal, 2 decimales | MonedaNoSoportada, MontoInvalido |

Tasas MXN por unidad: MXN=1, USD=18, EUR=21, CAD=13. Tipo de cambio = tasa origen / tasa destino. Conversión = monto × tasa origen / tasa destino, sin redondeos intermedios. Usar Decimal y ROUND_HALF_UP. Ejemplo: 5400 MXN = 300.00 USD = 257.14 EUR = 415.38 CAD.

### Pagos y facturación

- Archivo: pagos_service.py; clase PagosService; nombre Pagos.
- Namespace: http://hotelcolibri.mx/pagos
- Puerto: 8002; WSDL: http://localhost:8002/?wsdl

| Operación | Parámetros | Retorno | Faults (prefijo Client.) |
|---|---|---|---|
| autorizarPago | referencia, monto: decimal, moneda, tokenTarjeta | string, folio PAG-000001 | MontoInvalido, MonedaNoSoportada, TokenInvalido, PagoRechazado, PagoDuplicado |
| consultarPago | folioPago | string, APROBADO o REEMBOLSADO | PagoInexistente |
| reembolsarPago | folioPago | boolean | PagoInexistente, PagoYaReembolsado |
| emitirFactura | folioPago, rfc, razonSocial | string, folio FAC-000001 | PagoInexistente, PagoNoFacturable, RfcInvalido, FacturaDuplicada |

Todos los parámetros salvo monto son strings. Tokens: tok_aprobada (aprueba); tok_fondos_insuficientes y tok_rechazada (rechazan); otros (TokenInvalido). Pago aprobado único por referencia, factura única por pago aprobado. RFC: 3 o 4 letras, 6 dígitos, 3 caracteres alfanuméricos, según enunciado. Diccionarios en memoria: al reiniciar se pierde el estado del servicio, una limitación de la simulación que debe documentarse.

## 12. Interfaces internas Java propuestas

Paquete com.hotelcolibri.api.soap. Son contratos internos, distintos del código generado por wsimport.

```java
public interface DivisasClient {
    List<String> listarMonedas();
    BigDecimal obtenerTipoCambio(String origen, String destino);
    BigDecimal convertir(BigDecimal monto, String origen, String destino);
}

public interface PagosClient {
    String autorizarPago(String referencia, BigDecimal monto,
                         String moneda, String tokenTarjeta);
    String consultarPago(String folioPago);
    boolean reembolsarPago(String folioPago);
    String emitirFactura(String folioPago, String rfc, String razonSocial);
}
```

Eduardo consume las interfaces; Balam implementa adaptadores que llaman a los clientes generados a partir de los WSDL y traducen errores. Pendiente de aprobación conjunta de nombres, firmas, inyección y tratamiento de excepciones.

## 13. Endpoints REST propuestos

Prefijo /api/v1 en todos. Las rutas de divisas y cotización son las especificadas por el profesor; las restantes son propuestas sujetas a revisión.

| Método | URI (sin prefijo) | Responsable | Éxito propuesto |
|---|---|---|---|
| GET | /habitaciones | Mafer | 200 |
| GET | /habitaciones/{id} | Mafer | 200 |
| POST | /habitaciones | Mafer | 201 |
| PUT | /habitaciones/{id} | Mafer | 200 |
| PATCH | /habitaciones/{id} | Mafer | 200 |
| GET | /huespedes | Mafer | 200 |
| GET | /huespedes/{id} | Mafer | 200 |
| POST | /huespedes | Mafer | 201 |
| PUT | /huespedes/{id} | Mafer | 200 |
| GET | /habitaciones/disponibles | Eduardo | 200 |
| GET | /reservas | Eduardo | 200 |
| GET | /reservas/{id} | Eduardo | 200 |
| POST | /reservas | Eduardo | 201 + Location |
| GET | /reservas/{id}/cotizacion?moneda=USD | Eduardo | 200 |
| POST | /reservas/{id}/pago | Eduardo | 200 |
| POST | /reservas/{id}/factura | Eduardo | 200 |
| PATCH | /reservas/{id}/estado | Eduardo | 200 |
| GET | /divisas | Balam | 200 |

Pendientes: parámetros exactos de disponibilidad y filtros, cuerpos y DTO de respuesta, semántica de PATCH, código y formato de errores de cada endpoint. Todos deben quedar acordados y documentados en OpenAPI. No se permite cambiar a CONFIRMADA mediante PATCH; solo mediante pago.

## 14. Ejemplos JSON de entrada (propuestas)

```json
{"numero":"102","tipo":"DOBLE","capacidad":2,"precioPorNoche":1800.00}
```
Crear habitación.

```json
{"nombre":"Ana Torres","correo":"ana@example.com","telefono":"2291234567"}
```
Crear huésped (datos ficticios).

```json
{"habitacionId":2,"huespedId":1,"fechaEntrada":"2027-01-15","fechaSalida":"2027-01-18","numeroHuespedes":2}
```
Crear reserva. Los IDs son ilustrativos; obtener los reales de la API.

```json
{"moneda":"USD","tokenTarjeta":"tok_aprobada"}
```
Pagar reserva.

```json
{"rfc":"XAXX010101000","razonSocial":"Publico en general"}
```
Facturar reserva.

```json
{"estado":"CANCELADA"}
```
Cambiar estado. Solo cancelación, check-in y check-out válidos.

## 15. Composición y fallas

```mermaid
sequenceDiagram
    participant C as Cliente
    participant A as API REST
    participant M as MySQL
    participant D as Divisas
    participant P as Pagos
    C->>A: Pagar reserva
    A->>M: Consultar reserva y validar PENDIENTE
    opt Moneda distinta de MXN
        A->>D: convertir(totalMxn, MXN, moneda)
        D-->>A: Monto convertido
    end
    A->>P: autorizarPago(RES-id, monto, moneda, token)
    P-->>A: Folio aprobado
    A->>M: Guardar folio, moneda, monto y CONFIRMADA
    A-->>C: 200
```

Si falla conversión o autorización, la reserva sigue PENDIENTE. Si falla MySQL después de un pago aprobado, una transacción JPA no revierte SOAP. Documentar esta inconsistencia y discutir compensación por reembolso y recuperación si también falla el reembolso. No reintentar ciegamente operaciones de pago. Pendiente de acordar la solución concreta; no agregar infraestructura innecesaria.

## 16. Errores compartidos

| Excepción Java propuesta | HTTP | Situación |
|---|---:|---|
| DatosInvalidosException | 400 | Datos inválidos, fechas, moneda no soportada, RFC inválido |
| RecursoNoEncontradoException | 404 | Habitación, huésped o reserva inexistente |
| ConflictoException | 409 | Traslape, estado inválido, duplicado de pago o factura |
| ReglaNegocioException | 422 | Capacidad, habitación inactiva, token inválido o pago rechazado |
| ServicioExternoException | 502 | Fault SOAP inesperado |
| ServicioNoDisponibleException | 503 | Servicio SOAP no disponible |

Propuesta: excepciones RuntimeException con mensaje y GlobalExceptionHandler para generar ProblemDetail. Ejemplo: {"type":"about:blank","title":"Conflict","status":409,"detail":"La habitación no está disponible.","instance":"/api/v1/reservas"}.

No devolver stack traces ni datos sensibles. Los tres deben acordar constructores, mapeo completo de Faults, errores de validación automática y conflictos de unicidad.

## 17. Semántica y JSON-LD

| Recurso | Schema.org |
|---|---|
| Habitación | HotelRoom: identifier, name, occupancy (QuantitativeValue/maxValue), offers (Offer/price/priceCurrency) |
| Huésped | Person: identifier, name, email, telephone |
| Reserva | LodgingReservation: reservationId, reservationStatus, checkinTime, checkoutTime, underName, reservationFor, totalPrice, priceCurrency, numAdults |
| Cotización | PriceSpecification: price, priceCurrency |

PENDIENTE → ReservationPending; CONFIRMADA, EN_CURSO y FINALIZADA → ReservationConfirmed; CANCELADA → ReservationCancelled. Conservar estadoHotel como propiedad propia, documentada en glosario. Acordar representaciones y negociar application/ld+json según lo solicitado en el enunciado. No acoplar JSON-LD directamente a entidades JPA.

## 18. Convenciones

Java: PascalCase para clases, camelCase para métodos y variables. Python: snake_case interno; nombres SOAP tal como exige el profesor. Enum en mayúsculas; tablas en español y plural (propuesta); URIs en plural y minúsculas. Sin tildes en identificadores. Dinero: BigDecimal / Decimal, no float/double. Fechas ISO 8601 (YYYY-MM-DD), UTF-8. Código comprensible, principalmente en español, respetando términos técnicos y Schema.org.

## 19. Git y coordinación

- main: versión estable. develop: integración y acuerdos.
- Crear las ramas feature a partir de develop una vez aprobada y compilada la base común.
- Pull Requests hacia develop; revisar cambios antes de integrar y actualizar ramas con frecuencia.
- Commits pequeños y descriptivos. Prefijos feat, fix, docs, chore, test como convención opcional del equipo.
- No subir contraseñas, entornos virtuales, target ni temporales.
- Cada integrante usa su base de datos local.
- Este documento evoluciona en develop. Si se retira de la versión final, sus commits anteriores seguirán existiendo en el historial. Las decisiones relevantes se trasladarán al documento de entrega. No reescribir el historial para ocultar contribuciones.

## 20. Pruebas obligatorias y evidencias

| Caso | Responsable principal |
|---|---|
| 1. Monedas | Balam |
| 2. Crear reserva | Eduardo |
| 3. Traslape | Eduardo |
| 4. Fechas inválidas | Eduardo |
| 5. Capacidad excedida | Eduardo |
| 6. Cotizaciones | Eduardo / Balam |
| 7. Moneda no soportada | Balam / Eduardo |
| 8. Transición inválida | Eduardo |
| 9. Pago aprobado | Eduardo / Balam |
| 10. Pago duplicado | Eduardo |
| 11. Fondos insuficientes | Eduardo / Balam |
| 12. Factura | Eduardo / Balam |
| 13. RFC inválido | Balam / Eduardo |
| 14. Disponibilidad | Eduardo |
| 15. Cancelación y reembolso | Eduardo / Balam |
| 16. Liberación de fechas | Eduardo |
| 17. JSON-LD | Eduardo |
| 18. Servicio no disponible | Balam |

Mafer añade pruebas de habitaciones y huéspedes. Ejecutar los 18 casos del enunciado en el sistema integrado, guardar respuestas y evidencias; probar también individualmente todas las operaciones y Faults SOAP. No confundir pruebas directas SOAP con las pruebas REST oficiales.

Caso guía: habitación 102, dos huéspedes, 15–18 de enero de 2027, tres noches, 5400 MXN; cotizar USD/EUR/CAD. No asumir IDs fijos. Consultar el enunciado para los pasos y respuestas exactos.

## 21. Calendario propuesto

| Fecha | Objetivo |
|---|---|
| 26/11 | Revisar acuerdos, acordar base común, iniciar módulos |
| 27/11 | Primer avance: borrador de arquitectura/inventario/REST/glosario, SOAP y funcionalidades REST iniciales según enunciado, cotización integrada |
| 28–29/11 | Completar funcionalidades principales |
| 30/11 | Integración de SOAP y REST |
| 01/12 | Validaciones, errores, JSON-LD |
| 02/12 | Pruebas completas y correcciones |
| 03/12 | Documentación final y ensayo |
| 04/12 | Entrega y defensa |

Avance: 27/11/2026 23:59. Entrega final: 04/12/2026 09:00. Defensa: 15 minutos. El calendario interno es orientativo.

## 22. Criterio de terminado y entregables

Cada funcionalidad debe cumplir el enunciado y los contratos vigentes, compilar, funcionar, gestionar errores, tener pruebas y evidencias, estar registrada en Git y poder ser explicada por el integrante.

Entregables: ambos servicios SOAP y sus WSDL, API REST con OpenAPI y MySQL, colección Postman con evidencias, PDF de arquitectura y diseño (6–10 páginas según enunciado), README con integrantes, requisitos, arranque, pruebas, contribuciones y declaración del uso de IA. El PDF cubrirá inventario, contratos, composición, principios SOA, glosario semántico y decisiones de diseño.

## 23. Decisiones que debemos tomar juntos antes de repartir el código

- [ ] Revisar distribución de responsabilidades y organización por funcionalidad.
- [ ] Aprobar entidades, atributos, restricciones JPA y enumeradores.
- [ ] Acordar firmas completas de repositorios y consultas de disponibilidad/traslape.
- [ ] Aprobar interfaces Java de integración y excepciones compartidas.
- [ ] Acordar contratos REST completos (parámetros, DTOs, respuestas, errores).
- [ ] Definir pruebas independientes, mocks y arranque local sin dependencias incompletas.
- [ ] Acordar quién implementa cada archivo de la base compartida.
- [ ] Compilar y probar la base común en develop.
- [ ] Crear las ramas individuales después de aprobar esa base.

Mientras se revisan los acuerdos, se puede comenzar el servicio SOAP de divisas cuyo contrato ya está establecido en el enunciado. Ninguna propuesta de esta lista debe considerarse aprobada por Eduardo o Mafer todavía.

## 24. Historial de modificaciones

| Versión | Fecha | Cambio | Estado |
|---|---|---|---|
| 0.1 | 26/11/2026 | Primera propuesta de Balam con apoyo de ChatGPT; diseño, reparto, contratos y revisión colaborativa | Pendiente de aportaciones del equipo |
| 0.2 | Pendiente | Revisión y acuerdos de los tres | Pendiente |
