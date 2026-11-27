# Hotel Colibrí — Acuerdos internos de desarrollo

**Versión:** 0.3 · **Fecha:** 27/11/2026  
**Equipo:** Balam, Eduardo y Mafer  
**Estado:** propuesta revisada por Balam, pendiente de revisión y aprobación colectiva. El avance SOAP, la base Java compartida y su integración en Git son hechos registrados; las nuevas asignaciones y reglas requieren conformidad del equipo.

> Guía interna de coordinación. No sustituye el enunciado oficial ni el PDF de arquitectura y diseño que entregaremos. Los requisitos del profesor tienen prioridad. Las decisiones propias aquí descritas son propuestas hasta su aprobación colectiva. Las funcionalidades implementadas se identifican expresamente y su avance se registra en [BITACORA.md](BITACORA.md).

## 1. Propósito y revisión colaborativa

Queremos trabajar en paralelo, reducir dependencias y conflictos de Git, mantener contratos compatibles y comprender el sistema completo.

Los tres integrantes tienen la libertad y responsabilidad de detectar fallas de diseño, errores de implementación, inconsistencias entre contratos, reglas incompletas, dependencias innecesarias, problemas de integración, incumplimientos del enunciado y oportunidades de simplificación o mejora. Cualquiera puede proponer modificaciones aunque no pertenezcan a su módulo.

Proceso: detectar → proponer y explicar el impacto → evaluar entre los tres → acordar → actualizar este documento e informar a los afectados → implementar y verificar. Mientras un acuerdo esté vigente, todos lo respetamos. Priorizamos el cumplimiento del enunciado, simplicidad, bajo acoplamiento, mantenibilidad y comprensión del código.

## 2. Alcance y arquitectura

Sistema de reservas hoteleras con API REST como fachada, dos servicios SOAP independientes y MySQL. El consumidor externo no necesita conocer WSDL, Faults ni puertos SOAP. Véase el [diagrama general de arquitectura y estado de avance](DIAGRAMAS.md), que distingue lo desarrollado de la integración pendiente.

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

## 4. Distribución propuesta y límites de responsabilidad

| Integrante | Módulo principal | Rama de trabajo |
|---|---|---|
| Balam | Servicios SOAP, integración e infraestructura Java | feature/soap-divisas y feature/soap-pagos (integradas); feature/java-soap-client (base Java integrada) |
| Eduardo | Reservas, disponibilidad, reglas de negocio y composición | feature/reservas |
| Mafer | Habitaciones, huéspedes y organización de evidencias | feature/habitaciones-huespedes |

### 4.1. Balam — SOAP e integración Java

**Realizado e integrado en develop:** servicios Python de divisas, pagos y facturación; tres y cuatro operaciones respectivamente; validaciones, SOAP Faults, ambos WSDL y pruebas directas en Postman. También están disponibles DivisasClient, PagosClient, las seis excepciones compartidas, GlobalExceptionHandler y su prueba automatizada (6 casos exitosos según el resultado local). Consultar la bitácora para el alcance y las evidencias pendientes.

**Pendiente:**

- Coordinar la configuración de Maven, dependencias y propiedades compartidas.
- Generar clientes Java mediante wsimport desde los WSDL locales, con paquetes separados.
- Implementar los adaptadores SOAP de DivisasClient y PagosClient (interfaces ya creadas).
- Configurar endpoints y tiempos de espera; traducir SOAP Faults y fallas de comunicación.
- Completar el manejo de errores automáticos de validación y el mapeo de Faults; revisar las excepciones y GlobalExceptionHandler existentes con el equipo.
- Implementar GET /api/v1/divisas y configurar OpenAPI.
- Probar comunicación Java-Python, errores y servicio no disponible; generar evidencias.

**Archivos:** soap/, api/pom.xml, api/src/main/resources/wsdl/, api/src/main/resources/application.properties, paquetes Java soap/, config/ y exception/. Las modificaciones de contratos o configuración se coordinan con los afectados.

No implementa la lógica de reservas ni el CRUD de habitaciones y huéspedes. Eduardo consume las interfaces internas, no las clases generadas directamente.

### 4.2. Eduardo — Reservas y composición

- Implementar Reserva, EstadoReserva y ReservaRepository, incluidas consultas de traslape, disponibilidad, filtros y existencia de reservas por habitación.
- Crear, consultar y listar reservas; validar fechas, capacidad, habitación activa, traslapes y referencias.
- Calcular y almacenar el total MXN; controlar el ciclo de vida de la reserva.
- Implementar GET /api/v1/habitaciones/disponibles aunque la URI pertenezca a habitaciones. Coordinar con Mafer para no duplicar rutas.
- Implementar cotización, pago, facturación, cancelación, solicitud de reembolso, check-in y check-out.
- Consumir DivisasClient y PagosClient sin duplicar proveedores Python, clientes generados ni adaptadores.
- Implementar DTOs, controladores, servicios y JSON-LD de reservas y cotizaciones.
- Probar sus reglas, endpoints y composición; documentar fallas e inconsistencias con Balam.

**Archivos:** paquete Java reservas/. **Dependencias:** modelos y repositorios de habitaciones y huéspedes, interfaces SOAP y excepciones comunes. Coordina las consultas que requiera Mafer.

### 4.3. Mafer — Habitaciones, huéspedes y evidencias

- Implementar Habitacion, TipoHabitacion, HabitacionRepository, Huesped y HuespedRepository.
- Implementar servicios, controladores y DTOs de habitaciones y huéspedes.
- Crear, consultar, actualizar, activar y desactivar habitaciones; validar número único, capacidad y precio; coordinar con Eduardo la consulta de reservas para impedir eliminaciones incompatibles con el enunciado.
- Cargar las habitaciones iniciales 101, 102 y 201 de forma idempotente.
- Crear, consultar y actualizar huéspedes; validar datos y correo único y válido.
- Implementar JSON-LD de habitaciones y huéspedes.
- Probar sus propios endpoints y generar evidencias; organizar colección Postman y evidencias de los tres.

**Archivos:** paquetes Java habitaciones/ y huespedes/, organización de docs/evidencias/ y colección Postman. **Dependencias:** Spring Boot, MySQL, excepciones comunes y consulta de reservas cuando aplique. No implementa SOAP ni lógica de disponibilidad o composición de reservas.

### 4.4. Responsabilidades compartidas

Arquitectura, glosario, documentación final, integración y defensa: responsabilidad compartida. Cada integrante genera sus propias pruebas, documenta sus decisiones y puede explicar el código. Mafer organiza las evidencias, no prueba por sí sola todo el sistema. Cualquiera puede revisar y proponer mejoras de otros módulos; implementar una funcionalidad ajena requiere coordinación y reasignación explícita (sección 19).

## 5. Trabajo paralelo y base común

Balam puede desarrollar y probar SOAP sin Java ni MySQL. Mafer puede desarrollar habitaciones y huéspedes sin SOAP ni las operaciones de reservas. Eduardo requiere los modelos y repositorios de habitaciones y huéspedes, y contratos Java de divisas y pagos; no necesita sus implementaciones completas para empezar.

Los proveedores SOAP y sus WSDL ya están integrados en develop (6fc6c57, antes de la actualización documental). La base común Java está parcialmente disponible: las dos interfaces SOAP, seis excepciones, GlobalExceptionHandler y su prueba están integrados en develop. Queda por completar la base de entidades y repositorios y acordar los contratos pendientes. Se propone continuar por entregas pequeñas y compilables; no es necesario esperar a que estén completos los adaptadores SOAP para avanzar en reservas.

| Elemento común propuesto | Responsable de implementación | Consumidores |
|---|---|---|
| Habitacion.java, TipoHabitacion.java, HabitacionRepository.java | Mafer | Eduardo y Mafer |
| Huesped.java, HuespedRepository.java | Mafer | Eduardo y Mafer |
| Reserva.java, EstadoReserva.java, ReservaRepository.java | Eduardo | Eduardo y Mafer (consultas pertinentes) |
| DivisasClient.java, PagosClient.java | Balam | Balam y Eduardo |
| Excepciones compartidas y GlobalExceptionHandler.java | Balam | Los tres |
| pom.xml, application.properties | Balam | Los tres |
| Contratos REST (URI, parámetros, DTO, respuestas y errores) | Cada responsable de endpoint, en coordinación con los demás | Los tres |

Los nombres, firmas, restricciones JPA y contratos comunes se revisan y aprueban entre los tres. Ser responsable de implementación y mantenimiento no implica autoridad para cambiar unilateralmente un contrato compartido.

**Orden de trabajo propuesto:**

1. Balam ya publicó las interfaces SOAP y excepciones comunes; Mafer prepara las entidades y repositorios de habitaciones y huéspedes.
2. Revisar y llevar a develop las piezas mínimas cuando compilen y sean compatibles; Eduardo puede diseñar firmas y pruebas de reservas mientras tanto.
3. Eduardo incorpora Reserva, EstadoReserva y ReservaRepository cuando sus dependencias estén disponibles; coordina con Mafer las consultas necesarias.
4. Desde la base compartida, cada integrante continúa su módulo. Balam avanza con clientes SOAP reales; Mafer con CRUD y datos iniciales; Eduardo con reglas y composición, usando mocks de las interfaces en pruebas mientras sea necesario.
5. Integrar mediante Pull Requests pequeños y repetir las pruebas con los servicios reales.

Si una pieza falta, comunicar la dependencia y adelantar tareas propias. No crear implementaciones alternativas de módulos ajenos. Las simulaciones se limitan a pruebas o a un perfil local acordado y no sustituyen los clientes reales en la entrega.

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
    BITACORA.md
    DIAGRAMAS.md
    arquitectura_y_diseno.pdf
    hotel-colibri.postman_collection.json
    evidencias/
  .gitignore
  README.md
```

Balam mantiene soap/ (Python), api/.../soap/, config/, exception/, WSDL, pom.xml y application.properties. Eduardo mantiene reservas/. Mafer mantiene habitaciones/ y huespedes/. Los archivos comunes y los documentos se coordinan para evitar ediciones simultáneas. La disponibilidad propuesta pertenece a Eduardo aunque la URI esté bajo /habitaciones. Cualquier modificación que afecte a otro módulo se comunica antes.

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

Ambos proveedores y sus WSDL ya están implementados e integrados en develop. Se realizaron pruebas directas SOAP; la integración Java y las pruebas REST siguen pendientes. Véase [BITACORA.md](BITACORA.md).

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

Las dos interfaces están declaradas, compiladas e integradas en develop con las firmas mostradas. Los adaptadores y clientes generados todavía están pendientes; las interfaces por sí solas no realizan llamadas SOAP. Eduardo consume las interfaces; Balam implementa adaptadores que llaman a los clientes generados a partir de los WSDL y traducen errores. Pendiente de aprobación conjunta de nombres, firmas, inyección y tratamiento de excepciones.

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

Implementado e integrado: seis excepciones RuntimeException con constructor String mensaje y GlobalExceptionHandler para generar ProblemDetail. Las seis correspondencias HTTP se comprobaron mediante JUnit y MockMvc en una prueba aislada (resultado local reportado: 6 pruebas, 0 fallos, 0 errores). Ejemplo: {"type":"about:blank","title":"Conflict","status":409,"detail":"La habitación no está disponible.","instance":"/api/v1/reservas"}.

No devolver stack traces ni datos sensibles. Los tres deben revisar los constructores disponibles y acordar el mapeo completo de Faults, errores de validación automática y conflictos de unicidad; estos casos adicionales siguen pendientes.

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

### 19.1. Responsabilidad de módulos

Cada funcionalidad tiene un responsable principal encargado de implementación, mantenimiento, validaciones, pruebas y documentación. Todos pueden revisar cualquier módulo, detectar errores y proponer mejoras.

Antes de iniciar una actividad, consultar la distribución de responsabilidades, verificar el estado de la funcionalidad, actualizar la información del repositorio, trabajar desde la rama correspondiente y comunicar las dependencias o cambios que afecten a otros.

No iniciar una implementación alternativa de una funcionalidad asignada a otro integrante sin comunicarlo y acordar previamente la reasignación. Si se detecta un error en otro módulo, informar al responsable, explicar el problema y proponer una solución. Si hay un bloqueo, adelantar actividades propias o coordinar la resolución de la dependencia, sin duplicar trabajo.

Los cambios en contratos, interfaces, entidades compartidas, dependencias y configuración requieren revisión de los afectados antes de integrarse. Registrar las reasignaciones explícitamente en este documento.

### 19.2. Flujo de ramas

| Rama | Finalidad / estado |
|---|---|
| main | Versiones estables; sin cambios directos de funcionalidades |
| develop | Integración general y acuerdos |
| feature/soap-divisas | Integrada |
| feature/soap-pagos | Integrada |
| fix/soap-divisas | Corrección integrada en main y sincronizada con develop |
| feature/java-soap-client | Base Java compartida integrada; continuar integración SOAP en una rama desde develop actualizado |
| feature/reservas | Eduardo |
| feature/habitaciones-huespedes | Mafer |

- Crear ramas de trabajo desde develop actualizado; las piezas de la base común pueden integrarse por separado cuando compilen.
- Pull Requests hacia develop, con revisión antes de fusionar. Las versiones estables se integran de develop hacia main mediante Pull Request.
- Revisar git status y git fetch origin antes de empezar y antes de integrar. Actualizar ramas con frecuencia sin perder cambios locales.
- Commits pequeños y descriptivos. Prefijos feat, fix, docs, chore, test como convención opcional.
- Documentar cambios, pruebas, impacto sobre otros módulos, dependencias, modificaciones de MySQL, archivos compartidos y limitaciones.
- No subir contraseñas, entornos virtuales, target ni temporales. Cada integrante usa su propia base local.
- Propuesta: evaluar protección de main y exigencia de Pull Requests si el plan de GitHub lo permite. No se han configurado restricciones en esta actualización.
- Registrar incidencias de integración y decisiones técnicas en [BITACORA.md](BITACORA.md). La duplicación de divisas del 26–27/11 quedó resuelta sin reescribir el historial.
- Este documento evoluciona en develop. Si se retira de la versión final, sus commits anteriores seguirán en el historial. Trasladar las decisiones relevantes al documento de entrega; no reescribir el historial para ocultar contribuciones.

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

Estado al 27/11: se realizaron pruebas directas de ambos proveedores SOAP y seis pruebas automatizadas exitosas del manejador global (JUnit y MockMvc, resultado local reportado). Todavía no se han ejecutado los 18 casos REST del sistema integrado ni se ha comprobado la comunicación Java-Python. Pendiente consolidar evidencias.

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

### 22.1. Responsables de documentación y evidencias (propuesta)

| Apartado | Responsable principal |
|---|---|
| Diagrama de arquitectura, inventario de servicios SOAP, contratos SOAP y WSDL, configuración y arranque | Balam |
| Composición de servicios y ciclo de vida de reservas | Eduardo |
| Fallas de pagos y reservas | Eduardo y Balam |
| Modelo de datos completo | Eduardo y Mafer |
| Tabla de endpoints REST y evidencias de pruebas | Cada responsable de sus endpoints |
| Organización de colección y evidencias | Mafer |
| Glosario semántico, consolidación del PDF, principios SOA y defensa | Todos |

Cada integrante genera su contenido y sus evidencias. La revisión y entrega final es conjunta.

## 23. Decisiones que debemos tomar juntos antes de repartir el código

- [ ] Revisar distribución de responsabilidades y organización por funcionalidad.
- [ ] Aprobar entidades, atributos, restricciones JPA y enumeradores.
- [ ] Acordar firmas completas de repositorios y consultas de disponibilidad/traslape.
- [ ] Aprobar interfaces Java de integración y excepciones compartidas.
- [ ] Acordar contratos REST completos (parámetros, DTOs, respuestas, errores).
- [ ] Definir pruebas independientes, mocks y arranque local sin dependencias incompletas.
- [ ] Acordar quién implementa cada archivo de la base compartida.
- [ ] Completar, compilar y probar la base común en develop (interfaces y manejo de errores personalizados ya compilados y probados; entidades y repositorios aún por verificar).
- [ ] Crear o actualizar las ramas individuales desde develop, coordinando primero las piezas comunes necesarias.

Los dos servicios SOAP, las interfaces Java y el manejo de excepciones personalizadas ya están integrados. Mientras se revisan los acuerdos, se pueden preparar las tareas propias y las piezas comunes de manera coordinada. Ninguna propuesta de esta lista debe considerarse aprobada por Eduardo o Mafer todavía.

## 24. Historial de modificaciones

| Versión | Fecha | Cambio | Estado |
|---|---|---|---|
| 0.1 | 26/11/2026 | Primera propuesta de Balam con apoyo de ChatGPT; diseño, reparto, contratos y revisión colaborativa | Pendiente de aportaciones del equipo |
| 0.2 | 27/11/2026 | Avance SOAP y WSDL, responsabilidades detalladas, responsables de archivos compartidos, orden de trabajo, documentación y reglas de coordinación Git; enlace a bitácora | Revisada por Balam; pendiente de aprobación colectiva |
| 0.3 | 27/11/2026 | Estado de la base Java compartida, pruebas del manejador global y diagrama general de arquitectura; actualización de pendientes sin cambiar las responsabilidades ni las firmas | Avance registrado; pendiente de aprobación colectiva de acuerdos |
