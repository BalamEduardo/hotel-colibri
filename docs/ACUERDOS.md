# Hotel Colibrí — Acuerdos internos de desarrollo

**Versión:** 0.7 · **Fecha:** 04/12/2026
**Equipo:** Balam, Eduardo y Mafer
**Estado:** implementación integrada y verificada; decisiones de coordinación pendientes de revisión colectiva. Las secciones 25 y 26 contienen el estado técnico vigente y sustituye los pendientes técnicos históricos que ya se cerraron.

> Guía interna de coordinación. No sustituye el enunciado oficial ni el PDF de arquitectura y diseño que entregaremos. Los requisitos del profesor tienen prioridad. Las decisiones propias aquí descritas son propuestas hasta su aprobación colectiva. Las funcionalidades implementadas se identifican expresamente y su avance se registra en [BITACORA.md](BITACORA.md).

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
| Metro JAX-WS | 4.0.4; wsimport durante generate-sources |
| Springdoc OpenAPI | 3.2.1 |
| Maven | Wrapper incluido |
| MySQL | 8.0; esquema hotel_colibri |
| Postman | Pruebas SOAP y REST |
| Git / GitHub | Repositorio privado compartido |

Dependencias integradas: Spring Web MVC, Spring Data JPA, MySQL Connector/J, Spring Boot Validation, Metro JAX-WS y Springdoc OpenAPI. El plugin jaxws-maven-plugin genera clientes desde ambos WSDL locales en paquetes separados. Los endpoints SOAP y los tiempos de espera (3000 ms conexión, 5000 ms solicitud) se configuran en application.properties. Cada integrante usa su propia base local y configura DB_USERNAME y DB_PASSWORD sin guardar credenciales en Git. El entorno inicial fue comprobado en Windows; cada integrante verificará su instalación.

## 4. Distribución propuesta y límites de responsabilidad

| Integrante | Módulo principal | Rama de trabajo |
|---|---|---|
| Balam | Servicios SOAP, integración e infraestructura Java | feature/soap-divisas y feature/soap-pagos (integradas); feature/java-soap-client (base Java integrada); refactor/soap-services y feature/java-soap-adapters (integradas) |
| Eduardo | Reservas, disponibilidad, reglas de negocio y composición | feature/reservas |
| Mafer | Habitaciones, huéspedes y organización de evidencias | feature/habitaciones-huespedes |

### 4.1. Balam — SOAP e integración Java

**Realizado e integrado en develop:** servicios Python de divisas, pagos y facturación; tres y cuatro operaciones respectivamente; validaciones, SOAP Faults, ambos WSDL y pruebas directas en Postman. Refactorización de proveedores (PR #3) y generación automática de clientes Java con Metro/wsimport, SoapClientFactory, DivisasSoapAdapter, PagosSoapAdapter, SoapExecutor, configuración de endpoints y timeouts, seis excepciones compartidas, GlobalExceptionHandler con validaciones REST, GET /api/v1/divisas y OpenAPI/Swagger (PR #4). Se reportaron 34 pruebas automatizadas exitosas en una ejecución conjunta, además de respuestas HTTP 200 y 503 comprobadas localmente. Véase [BITACORA.md](BITACORA.md).

**Corrección local del 03/12:** contrato de convertir ampliado con monedaDestino, adaptador Java compatible, 24 capturas SOAP y 24 ejemplos revisados. Regresión limpia de 34 pruebas superada a las 20:30:22, antes de incorporar el commit de habitaciones y huéspedes. Pendiente publicar y repetir las pruebas tras esa integración.

**Pendiente:**

- Acompañar la integración de los módulos de negocio con los clientes internos.
- Revisar con Eduardo las unidades monetarias en las cotizaciones y pagos REST (prioridad alta, sección 17 y bitácora).
- Comprobar específicamente el vencimiento real de timeouts, consolidar evidencias REST y participar en las pruebas REST completas. Las 24 evidencias SOAP ya se generaron; falta verificar la exportación final de pagos y publicar los archivos.
- Completar la documentación final de arquitectura y la revisión colectiva.

**Archivos:** soap/, api/pom.xml, api/src/main/resources/wsdl/, api/src/main/resources/application.properties, ApiApplication.java, paquetes Java soap/ y exception/, controller/DivisasController.java y sus pruebas. Los cambios de contratos o configuración se coordinan con los afectados.

No implementa la lógica de reservas ni el CRUD de habitaciones y huéspedes. Eduardo consume las interfaces internas, no las clases generadas directamente. Se corrigió puntualmente ReservaRepository.java para desbloquear el arranque, mediante el commit 9d63695, sin reasignar el módulo.

### 4.2. Eduardo — Reservas y composición

- Implementar Reserva, EstadoReserva y ReservaRepository, incluidas consultas de traslape, disponibilidad, filtros y existencia de reservas por habitación.
- Crear, consultar y listar reservas; validar fechas, capacidad, habitación activa, traslapes y referencias.
- Calcular y almacenar el total MXN; controlar el ciclo de vida de la reserva.
- Implementar GET /api/v1/habitaciones/disponibles aunque la URI pertenezca a habitaciones. Coordinar con Mafer para no duplicar rutas.
- Implementar cotización, pago, facturación, cancelación, solicitud de reembolso, check-in y check-out.
- Consumir DivisasClient y PagosClient, ya disponibles en develop mediante inyección de dependencias, sin duplicar proveedores Python, clientes generados ni adaptadores.
- **Prioridad alta: identificar explícitamente la unidad monetaria de cada monto en cotizaciones y pagos REST.** Mantener totalMxn, usar la moneda validada y el monto convertido en la autorización, guardar monto y moneda pagados, y representar cotizaciones mediante price y priceCurrency en JSON-LD. Véase la observación del profesor y los ejemplos en [BITACORA.md](BITACORA.md). El profesor aclaró que la moneda también debe figurar en SOAP; la corrección se comprobó localmente y no cambia la firma interna de DivisasClient. La representación REST continúa pendiente de implementación y verificación.
- Conservar la corrección findByHuesped_Id de ReservaRepository al incorporar develop.
- Implementar DTOs, controladores, servicios y JSON-LD de reservas y cotizaciones.
- Probar sus reglas, endpoints y composición; documentar fallas e inconsistencias con Balam.

**Archivos:** clases del módulo de reservas distribuidas en model/, repository/, service/, controller/ y dto/ según la estructura actual por capas. **Dependencias:** modelos y repositorios de habitaciones y huéspedes, interfaces SOAP y excepciones comunes. Coordina las consultas que requiera Mafer.

### 4.3. Mafer — Habitaciones, huéspedes y evidencias

**Avance registrado:** commit `49c8bd7` en develop, con controladores, repositorios, servicios, DTO de activación y datos iniciales. Incorporado localmente sin conflictos; pendiente verificar sus funcionalidades y contratos en ejecución.

- Implementar Habitacion, TipoHabitacion, HabitacionRepository, Huesped y HuespedRepository.
- Implementar servicios, controladores y DTOs de habitaciones y huéspedes.
- Crear, consultar, actualizar, activar y desactivar habitaciones; validar número único, capacidad y precio; coordinar con Eduardo la consulta de reservas para impedir eliminaciones incompatibles con el enunciado.
- Cargar las habitaciones iniciales 101, 102 y 201 de forma idempotente.
- Crear, consultar y actualizar huéspedes; validar datos y correo único y válido.
- Implementar JSON-LD de habitaciones y huéspedes.
- Probar sus propios endpoints y generar evidencias; organizar colección Postman y evidencias de los tres.

**Archivos:** clases de habitaciones y huéspedes distribuidas en model/, repository/, service/, controller/ y dto/ según la estructura actual por capas, organización de docs/evidencias/ y colección Postman. **Dependencias:** Spring Boot, MySQL, excepciones comunes y consulta de reservas cuando aplique. No implementa SOAP ni lógica de disponibilidad o composición de reservas.

### 4.4. Responsabilidades compartidas

Arquitectura, glosario, documentación final, integración y defensa: responsabilidad compartida. Cada integrante genera sus propias pruebas, documenta sus decisiones y puede explicar el código. Mafer organiza las evidencias, no prueba por sí sola todo el sistema. Cualquiera puede revisar y proponer mejoras de otros módulos; implementar una funcionalidad ajena requiere coordinación y reasignación explícita (sección 19).

## 5. Trabajo paralelo y base común

Balam puede desarrollar y probar SOAP sin Java ni MySQL. Mafer puede desarrollar habitaciones y huéspedes sin SOAP ni las operaciones de reservas. Eduardo requiere los modelos y repositorios de habitaciones y huéspedes, y contratos Java de divisas y pagos; no necesita sus implementaciones completas para empezar.

Los proveedores SOAP, WSDL, interfaces internas, adaptadores Java, fábrica, traductor de errores, manejador global, endpoint de divisas y OpenAPI ya están integrados en develop (PR #4, 0bbfc93). Los módulos de negocio pueden consumir los clientes reales. La base de entidades se organizó por capas; todavía se debe verificar la implementación completa de repositorios, servicios, DTO y controladores de los demás módulos, sin confundir disponibilidad de entidades con funcionalidad terminada.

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

**Orden de trabajo actualizado:**

1. Incorporar develop en las ramas de Eduardo y Mafer, preservando sus modificaciones.
2. Completar y revisar las entidades, repositorios, reglas y contratos REST de habitaciones, huéspedes y reservas.
3. Eduardo integra las interfaces SOAP reales y comprueba cotización, pago, reembolso y factura, con especial atención a las unidades monetarias.
4. Integrar los módulos mediante Pull Requests y ejecutar las pruebas completas con Python y MySQL.
5. Consolidar evidencias y documentación final.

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

Eduardo podrá usar implementaciones simuladas de DivisasClient y PagosClient o mocks en las pruebas, y crear habitaciones y huéspedes de prueba directamente a través de los repositorios compartidos. Los clientes reales ya existen. Las pruebas aisladas pueden usar mocks y las de integración deben ejecutar los proveedores Python; para las pruebas REST completas también se requiere MySQL. Las simulaciones no se usarán en la versión final. Mafer y Balam prueban sus módulos de forma independiente; después se repiten las pruebas con los servicios reales.

## 6. Estructura actual de referencia y propiedad de archivos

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
      controller/
      dto/
      model/
      repository/
      service/
      soap/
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
    (PDF, colección Postman y evidencias por consolidar)
  .gitignore
  README.md
```

Balam mantiene soap/ (Python), api/.../soap/, exception/, WSDL, pom.xml, application.properties, configuración OpenAPI y DivisasController. Eduardo mantiene las clases de reservas y Mafer las de habitaciones y huéspedes dentro de los paquetes por capas, no directorios exclusivos por funcionalidad. Los archivos comunes y los documentos se coordinan para evitar ediciones simultáneas. La disponibilidad propuesta pertenece a Eduardo aunque la URI esté bajo /habitaciones. Cualquier modificación que afecte a otro módulo se comunica antes.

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

Ambos proveedores y sus WSDL, junto con la integración Java, están implementados e integrados en develop. Se realizaron pruebas directas SOAP, pruebas de integración Java-Python y pruebas del endpoint REST de divisas. Las pruebas REST completas de los módulos de negocio siguen pendientes de consolidación. Véase [BITACORA.md](BITACORA.md).

Se conservan operaciones, parámetros, tipos, namespaces, puertos y Faults del enunciado. SOAP 1.1, parámetros obligatorios (min_occurs=1), validación lxml, servicios ejecutables en procesos independientes. El enunciado es la referencia definitiva para detalles.

### Divisas

- Archivo: divisas_service.py; clase DivisasService; nombre Divisas.
- Namespace: http://hotelcolibri.mx/divisas
- Puerto: 8001; WSDL: http://localhost:8001/?wsdl

| Operación | Parámetros | Retorno | Faults (prefijo Client.) |
|---|---|---|---|
| listarMonedas | — | Array(Unicode) | — |
| obtenerTipoCambio | origen, destino: string | decimal, 6 decimales | MonedaNoSoportada |
| convertir | monto: decimal; origen, destino: string | convertirResult: decimal (2 decimales); monedaDestino: string | MonedaNoSoportada, MontoInvalido |

Tasas MXN por unidad: MXN=1, USD=18, EUR=21, CAD=13. Tipo de cambio = tasa origen / tasa destino. Conversión = monto × tasa origen / tasa destino, sin redondeos intermedios. Usar Decimal y ROUND_HALF_UP. Ejemplo: 5400 MXN = 300.00 USD = 257.14 EUR = 415.38 CAD.

El retorno de `convertir` se amplió por solicitud del profesor: el WSDL y el proveedor exponen dos campos independientes (`convertirResult` y `monedaDestino`). La moneda es el código normalizado de destino. La corrección está comprobada localmente y pendiente de publicar al redactar esta actualización. Las otras operaciones conservan su contrato.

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

Las dos interfaces mantienen las firmas mostradas. El adaptador de divisas actualizado consume el monto y la moneda mediante dos Holder de JAX-WS; devuelve el BigDecimal al consumidor interno. La moneda se recibe, pero no se valida en el adaptador. Los servicios de reservas deben seguir utilizando la moneda validada de la solicitud para componer la respuesta y el pago. DivisasSoapAdapter y PagosSoapAdapter las implementan y se registran como componentes Spring. SoapClientFactory crea los clientes generados desde WSDL y configura los endpoints; SoapExecutor traduce los errores. Todo está integrado en develop. Eduardo debe inyectar las interfaces en su servicio de reservas; no necesita construir proxies ni utilizar directamente las clases generadas. La revisión colectiva de contratos sigue pendiente.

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
| GET | /divisas | Balam | 200 (implementado y probado) |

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
        D-->>A: Monto convertido y monedaDestino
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

Implementado e integrado: seis excepciones RuntimeException, GlobalExceptionHandler para generar ProblemDetail y tratamiento de errores automáticos de validación REST. SoapExecutor traduce Faults y fallas de comunicación. Las seis correspondencias HTTP y cinco casos de validación se probaron con JUnit y MockMvc (11 casos exitosos). Se comprobó application/problem+json para un HTTP 503 real. Los campos status, title y detail describen el error; type e instance pueden aparecer según la representación.

No devolver stack traces ni datos sensibles. El mapeo vigente de Faults se registra en la bitácora del 03/12. Los tres deben revisar el manejo de errores de sus módulos, incluyendo conflictos de unicidad y errores no cubiertos. No se afirma que todas las fallas posibles estén controladas.

## 17. Semántica y JSON-LD

| Recurso | Schema.org |
|---|---|
| Habitación | HotelRoom: identifier, name, occupancy (QuantitativeValue/maxValue), offers (Offer/price/priceCurrency) |
| Huésped | Person: identifier, name, email, telephone |
| Reserva | LodgingReservation: reservationId, reservationStatus, checkinTime, checkoutTime, underName, reservationFor, totalPrice, priceCurrency, numAdults |
| Cotización | PriceSpecification: price, priceCurrency |

PENDIENTE → ReservationPending; CONFIRMADA, EN_CURSO y FINALIZADA → ReservationConfirmed; CANCELADA → ReservationCancelled. Conservar estadoHotel como propiedad propia, documentada en glosario. Acordar representaciones y negociar application/ld+json según lo solicitado en el enunciado. No acoplar JSON-LD directamente a entidades JPA.

> [!IMPORTANT]
> **Prioridad para Eduardo — observación del profesor sobre divisas:** las cotizaciones REST deben identificar el monto y la moneda; la propuesta es PriceSpecification con price y priceCurrency. Mantener totalMxn y distinguir montoPagado de monedaPago. Utilizar DivisasClient para convertir y PagosClient para autorizar con la misma moneda validada. La observación del profesor se atendió en SOAP mediante `convertirResult` (decimal) y `monedaDestino` (string), con respuesta comprobada localmente. La interfaz interna Java conserva BigDecimal. Véase [BITACORA.md](BITACORA.md), entrada de corrección del contrato de divisas del 03/12. Pendiente de implementar o comprobar en el módulo de reservas.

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
| feature/java-soap-client | Base Java compartida integrada |
| refactor/soap-services | Refactorización de proveedores integrada mediante PR #3 |
| feature/java-soap-adapters | Integración Java-SOAP-REST y corrección de ReservaRepository integradas mediante PR #4 |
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

Estado al 03/12: pruebas directas de proveedores SOAP, comunicación Java-Python, manejo de errores, validaciones REST y controlador de divisas comprobados localmente. Se reportó una ejecución conjunta de 34 pruebas exitosas, 0 fallos, 0 errores y 0 omitidas. También se comprobaron HTTP 200 y 503 y Swagger UI. Los 18 casos REST del sistema completo siguen pendientes de consolidar y verificar; no son equivalentes a las 34 pruebas automatizadas de infraestructura. Véase README.md para los comandos y BITACORA.md para el desglose.

Actualización del 03/12: 24 ejemplos SOAP revisados y 24 capturas confirmadas (6 divisas y 18 pagos). Se guardan dos colecciones v2.1 en docs y sus capturas en docs/evidencias/soap-divisas y docs/evidencias/soap-pagos. Repetición de 34 pruebas con clean exitosa a las 20:30:22, después de cambiar el contrato SOAP y antes de integrar 49c8bd7. Pendiente repetir las pruebas sobre el código integrado, verificar la última exportación de pagos y publicar los archivos.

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

## 23. Decisiones y verificaciones pendientes de revisión colectiva

- [ ] Revisar distribución de responsabilidades y organización por funcionalidad.
- [ ] Aprobar entidades, atributos, restricciones JPA y enumeradores.
- [ ] Acordar firmas completas de repositorios y consultas de disponibilidad/traslape.
- [ ] Aprobar interfaces Java de integración y excepciones compartidas.
- [ ] Acordar contratos REST completos (parámetros, DTOs, respuestas, errores).
- [ ] Definir pruebas independientes, mocks y arranque local sin dependencias incompletas.
- [ ] Acordar quién implementa cada archivo de la base compartida.
- [x] Integrar y probar la infraestructura SOAP/Java compartida (PR #4, 34 pruebas reportadas).
- [ ] Completar y verificar entidades, repositorios y módulos de negocio desde develop.
- [x] Corregir el retorno SOAP de convertir para identificar explícitamente la moneda y comprobarlo en Postman.
- [ ] Verificar cotizaciones y pagos REST con unidades monetarias explícitas.
- [ ] Crear o actualizar las ramas individuales desde develop, coordinando primero las piezas comunes necesarias.

Los dos servicios SOAP y la infraestructura Java completa de integración están disponibles en develop. La verificación de los módulos de negocio y la revisión colectiva de los acuerdos siguen pendientes. Ninguna propuesta de esta lista debe considerarse aprobada por Eduardo o Mafer todavía.

## 24. Historial de modificaciones

| Versión | Fecha | Cambio | Estado |
|---|---|---|---|
| 0.1 | 26/11/2026 | Primera propuesta de Balam; diseño, reparto, contratos y revisión colaborativa | Pendiente de aportaciones del equipo |
| 0.2 | 27/11/2026 | Avance SOAP y WSDL, responsabilidades detalladas, responsables de archivos compartidos, orden de trabajo, documentación y reglas de coordinación Git; enlace a bitácora | Revisada por Balam; pendiente de aprobación colectiva |
| 0.3 | 27/11/2026 | Estado de la base Java compartida, pruebas del manejador global y diagrama general de arquitectura; actualización de pendientes sin cambiar las responsabilidades ni las firmas | Avance registrado; pendiente de aprobación colectiva de acuerdos |
| 0.4 | 03/12/2026 | Actualización del avance SOAP/Java, estructura por capas, manejo de errores, 34 pruebas reportadas, PR #4 y prioridad de unidades monetarias para reservas | Estado técnico actualizado; pendiente de aprobación colectiva |
| 0.5 | 03/12/2026 | Corrección monetaria en SOAP, compatibilidad Java, evidencias y regresión, avance de habitaciones y huéspedes | Estado local registrado; pendiente de publicación y revisión colectiva |

---

## 25. Estado técnico vigente al 4 de diciembre de 2026

Esta sección actualiza las propuestas y pendientes de las secciones anteriores. Los hechos técnicos comprobados se distinguen de las decisiones de coordinación que todavía requieren revisión colectiva.

### 25.1. Implementación seleccionada y responsabilidades

| Integrante | Aportaciones registradas |
|---|---|
| Balam | Servicios SOAP, WSDL, adaptadores, manejo de errores, integración final de reservas y disponibilidad, ampliación de JSON-LD, validaciones y pruebas de aceptación. |
| Mafer | Habitaciones y huéspedes, persistencia, datos iniciales, validaciones y DTOs semánticos iniciales. |
| Eduardo | Modelo y repositorio de reservas, implementación alternativa de reservas y composición, configuración de Maven para fuentes generadas por wsimport. |

La versión integrada `5870593` conserva los cambios de feature/reservas-rescate y las aportaciones de Maven de `150d081`. Ambos historiales están unidos. La implementación alternativa de reservas no forma parte del código ejecutado; su trabajo permanece en el historial. Véase la entrada de cierre de [BITACORA.md](BITACORA.md). La selección y la reasignación de emergencia quedan pendientes de ratificación colectiva.

### 25.2. Contratos y reglas vigentes

- Los 18 endpoints REST de la tabla de la sección 13 están implementados bajo `/api/v1`. Los contratos efectivos se consultan en OpenAPI (`/v3/api-docs`) y Swagger UI (`/swagger-ui.html`).
- `GET /habitaciones/disponibles` exige `fechaEntrada`, `fechaSalida` y `numeroHuespedes`; devuelve habitaciones activas, sin traslape y con capacidad suficiente.
- `GET /reservas` admite filtros opcionales `estado` y `huespedId`. La creación responde 201 con Location, estado PENDIENTE y total en MXN.
- `PUT /habitaciones/{id}` exige `numero`, `tipo`, `capacidad`, `precioPorNoche` y `activa`. POST permite omitir `activa` (valor inicial true); PATCH recibe `activa` no nulo. No se reactiva una habitación por omisión accidental en PUT.
- Se conserva el contrato SOAP de `convertir` con dos campos de salida, y la interfaz interna Java devuelve BigDecimal. La cotización REST utiliza `price`, `priceCurrency` y `totalMxn`; el pago utiliza `folioPago`, `monedaPago`, `montoPagado` y conserva `totalMxn`.
- La reserva solo se confirma tras un pago aprobado. Check-in: CONFIRMADA → EN_CURSO. Check-out: EN_CURSO → FINALIZADA. Cancelación: PENDIENTE → CANCELADA sin reembolso, o CONFIRMADA → CANCELADA después de un reembolso exitoso. La facturación requiere pago aprobado y una reserva en estado facturable.
- Las respuestas de habitaciones, huéspedes, reservas y cotizaciones contienen JSON-LD con `@context` y `@type`; se sirven como application/json. Los errores comprobados utilizan application/problem+json. Se mantienen las correspondencias de estados de la sección 17 y las excepciones de la sección 16.
- Se emplean bloqueos pesimistas en la creación de reservas y operaciones críticas sobre reservas. La transacción JPA no revierte una operación SOAP exitosa si falla la persistencia; no se implementa compensación automática ni se ha comprobado concurrencia específica.

### 25.3. Verificaciones cerradas y límites

| Verificación | Estado |
|---|---|
| Contratos SOAP y unidades monetarias REST | Implementados y comprobados |
| Habitaciones y huéspedes | Implementados; nueve pruebas complementarias de habitaciones registradas |
| Reservas y composición REST/SOAP | Implementadas; 18 casos de aceptación aprobados |
| Maven en la versión integrada | 19/19, sin fallos ni errores |
| Evidencias y colecciones | Tres colecciones, 55 capturas y regresión JSON publicada |
| Revisión colectiva de acuerdos | Pendiente |
| Pruebas específicas de concurrencia y recuperación distribuida | No realizadas |

El archivo docs/evidencias/regresion/resultados.json registra el commit `5870593`, las peticiones y respuestas de los 18 casos. La evidencia y el script están publicados desde `0c543d9`. No deben confundirse las 19 pruebas Maven de la integración, las 34 de una ejecución anterior con selección explícita, y los 18 casos de aceptación.

### 25.4. Publicación y documentación interna

integration/entrega-final contiene la versión técnica integrada y el README de entrega. Se debe integrar a develop preservando los historiales y revisar el contenido de la versión destinada a main. Según la decisión comunicada por Balam, docs/BITACORA.md y docs/ACUERDOS.md se mantienen en develop como documentación interna y se excluyen del árbol final de main. Su exclusión del árbol no implica que desaparezcan de commits históricos ni que se restrinja el acceso a quienes pueden consultar el repositorio. No se reescribirá el historial para ocultar aportaciones.

Pendientes de entrega: PDF de arquitectura y diseño conforme al enunciado, revisión final de documentos y archivos, publicación de la versión estable y defensa. Cada integrante debe comprender el sistema completo y poder explicar y modificar su código.

### 25.5. Registro de versión

| Versión | Fecha | Cambio | Estado |
|---|---|---|---|
| 0.6 | 04/12/2026 | Cierre de implementación y pruebas, integración selectiva de las dos versiones de reservas, contratos vigentes, contribuciones y separación de documentación interna | Estado técnico registrado; decisiones de coordinación pendientes de revisión colectiva |

---

## 26. Actualización de calidad técnica y pruebas

La revisión final de código se realizó en `refactor/revision-final`, commit `5c0eccd`, conservando los contratos y las reglas funcionales previamente comprobados.

- Las entradas REST de habitaciones y huéspedes utilizan DTOs específicos; omitir activa en la creación conserva true y enviarla como null produce 400.
- El adaptador de divisas valida importe positivo y moneda coincidente si el proveedor incluye el campo opcional monedaDestino. Las respuestas incoherentes se traducen a 502. La ausencia del campo fue probada con mocks, sin verificar otro proveedor real. Los importes que redondean a cero constituyen una limitación.
- El manejador global traduce el error MySQL 1062 a 409; otras violaciones de integridad mantienen el tratamiento de Spring. Los errores de validación incluyen mensajes específicos sin incorporar valores rechazados.
- Swagger organiza las operaciones en Divisas, Habitaciones, Huéspedes y Reservas. Se unifica la nomenclatura Java de Reserva sin cambiar el esquema físico.
- La regresión final sobre `5c0eccd` confirma 18/18 casos aprobados en 28 peticiones. Se reportan además 32 pruebas de Maven y 16 pruebas específicas de integración SOAP aprobadas. La evidencia anterior de 19 pruebas y 18 casos pertenece a la versión previa. No se afirma haber comprobado concurrencia real ni recuperación distribuida.

El script de regresión exige un árbol limpio y permite fijar la versión mediante EXPECTED_COMMIT. Se conserva la evidencia histórica; el registro final se incorpora por separado. La actualización técnica no implica aprobación colectiva de acuerdos internos.

| Versión | Fecha | Cambio | Estado |
|---|---|---|---|
| 0.7 | 04/12/2026 | Revisión final de calidad, contratos de entrada, manejo de errores, OpenAPI y ampliación de pruebas | Refactorización verificada en casos de aceptación; integración de ramas y revisión colectiva pendientes |
