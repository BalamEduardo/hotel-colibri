# Hotel Colibrí

Proyecto final de Arquitectura Orientada a Servicios (SOA).

## Descripción

Sistema de gestión de habitaciones, huéspedes y reservas hoteleras. La API REST centraliza las reglas de negocio, almacena los datos del hotel en MySQL y consume dos servicios SOAP independientes para la conversión de divisas, la autorización de pagos, los reembolsos y la facturación simulada.

## Integrantes y aportaciones

| Integrante | Aportaciones |
|---|---|
| Balam Eduardo Silva Dominguez | Servicios SOAP de divisas y pagos, contratos WSDL, integración Java-SOAP, implementación e integración final de reservas, representación semántica, validaciones y pruebas. |
| Maria Fernanda Covarrubias Mugica | Gestión de habitaciones y huéspedes, persistencia, validaciones y DTOs semánticos iniciales. |
| Eduardo Oropeza Viola | Modelo y repositorio de reservas, implementación alternativa de reservas y composición de servicios, y configuración Maven para registrar las fuentes generadas por `wsimport`. |

## Arquitectura

```mermaid
flowchart LR
    C[Cliente / Postman] -->|HTTP REST / JSON| A[API Spring Boot :8080]
    A -->|JPA / JDBC| M[(MySQL :3306)]
    A -->|SOAP 1.1 / XML| D[Divisas Python :8001]
    A -->|SOAP 1.1 / XML| P[Pagos Python :8002]
```

La API expone recursos REST bajo `/api/v1`. Las respuestas de habitaciones, huéspedes, reservas y cotizaciones incorporan vocabulario de Schema.org mediante JSON-LD. Los contratos WSDL permiten generar los clientes SOAP de Java durante la compilación.

## Requisitos

- Python 3.11.
- JDK 21.
- MySQL Server 8.0.
- Git y Postman.
- Conexión a internet para descargar las dependencias en la primera instalación.

La API utiliza Spring Boot 4.2.0, Metro JAX-WS 4.0.4 y Springdoc OpenAPI 3.2.1. Los proveedores SOAP utilizan Spyne 2.14.0 y lxml 6.1.3. Las dependencias de Python se encuentran en `soap/requirements.txt`. Se incluye Maven Wrapper, por lo que no es necesario instalar Maven por separado.

## Instalación y ejecución

Los comandos siguientes están preparados para Windows con PowerShell.

### 1. Clonar el repositorio e instalar las dependencias

```powershell
git clone https://github.com/BalamEduardo/hotel-colibri.git
cd hotel-colibri
python -m venv soap/.venv
.\soap\.venv\Scripts\python.exe -m pip install -r soap/requirements.txt
```

### 2. Crear la base de datos

Iniciar MySQL Server y ejecutar en MySQL Workbench o en el cliente de MySQL:

```sql
CREATE DATABASE IF NOT EXISTS hotel_colibri;
```

El usuario de MySQL debe tener permisos sobre ese esquema. Hibernate crea o actualiza las tablas al iniciar la API. Si no existen, se registran las habitaciones iniciales:

| Número | Tipo | Capacidad | Precio por noche (MXN) |
|---|---|---:|---:|
| 101 | SENCILLA | 1 | 1200.00 |
| 102 | DOBLE | 2 | 1800.00 |
| 201 | SUITE | 4 | 3500.00 |

### 3. Iniciar el servicio SOAP de divisas

Desde la raíz del repositorio, en una terminal:

```powershell
cd soap
.\.venv\Scripts\python.exe divisas_service.py
```

### 4. Iniciar el servicio SOAP de pagos

Abrir otra terminal desde la raíz del repositorio:

```powershell
cd soap
.\.venv\Scripts\python.exe pagos_service.py
```

### 5. Iniciar la API REST

Abrir una tercera terminal desde la raíz del repositorio:

```powershell
cd api
$env:DB_USERNAME = Read-Host "Usuario de MySQL"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Contraseña de MySQL" -AsSecureString)).Password
.\mvnw.cmd spring-boot:run
```

Mantener las tres terminales abiertas. Las credenciales se configuran mediante variables de entorno y no se almacenan en el repositorio.

## Acceso a los servicios y contratos

| Recurso | Dirección |
|---|---|
| API REST | http://localhost:8080/api/v1 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI | http://localhost:8080/v3/api-docs |
| Servicio SOAP de divisas | http://localhost:8001/ |
| WSDL de divisas | http://localhost:8001/?wsdl |
| Servicio SOAP de pagos | http://localhost:8002/ |
| WSDL de pagos | http://localhost:8002/?wsdl |
| MySQL | localhost:3306 |

Los contratos también están disponibles en el repositorio: [divisas.wsdl](api/src/main/resources/wsdl/divisas.wsdl) y [pagos.wsdl](api/src/main/resources/wsdl/pagos.wsdl).

### Operaciones SOAP

| Servicio | Operaciones |
|---|---|
| Divisas | `listarMonedas`, `obtenerTipoCambio`, `convertir` |
| Pagos y facturación | `autorizarPago`, `consultarPago`, `reembolsarPago`, `emitirFactura` |

La operación `convertir` devuelve el importe convertido y el código de moneda de destino. Las monedas admitidas son MXN, USD, EUR y CAD.

### Recursos REST

Las rutas de la tabla son relativas a `/api/v1`. Swagger UI contiene los parámetros, esquemas, operaciones y códigos de respuesta documentados, organizados en Divisas, Habitaciones, Huéspedes y Reservas.

| Método | Recurso | Operación |
|---|---|---|
| GET | `/divisas` | Consultar monedas |
| GET | `/habitaciones` | Listar habitaciones |
| GET | `/habitaciones/{id}` | Consultar habitación |
| POST | `/habitaciones` | Crear habitación |
| PUT | `/habitaciones/{id}` | Actualizar habitación |
| PATCH | `/habitaciones/{id}` | Activar o desactivar habitación |
| GET | `/habitaciones/disponibles` | Consultar disponibilidad por fechas y capacidad |
| GET | `/huespedes` | Listar huéspedes |
| GET | `/huespedes/{id}` | Consultar huésped |
| POST | `/huespedes` | Crear huésped |
| PUT | `/huespedes/{id}` | Actualizar huésped |
| GET | `/reservas` | Listar reservas; filtros opcionales por estado y huésped |
| GET | `/reservas/{id}` | Consultar reserva |
| POST | `/reservas` | Crear reserva pendiente |
| GET | `/reservas/{id}/cotizacion` | Cotizar en otra moneda |
| POST | `/reservas/{id}/pago` | Autorizar pago y confirmar reserva |
| POST | `/reservas/{id}/factura` | Emitir factura |
| PATCH | `/reservas/{id}/estado` | Cancelar, registrar llegada o salida |

## Pruebas

### Colecciones Postman

Importar las siguientes colecciones en Postman:

| Colección | Variable de URL |
|---|---|
| [DivisasService](docs/DivisasService.postman_collection.json) | `DivisasBaseUrl`: `http://localhost:8001` |
| [PagosService](docs/PagosService.postman_collection.json) | `PagosBaseUrl`: `http://localhost:8002` |
| [Hotel Colibrí - API REST](docs/hotel-colibri.postman_collection.json) | `BaseUrl`: `http://localhost:8080/api/v1` |

**Servicios SOAP:** ejecutar las operaciones de divisas. Para pagos, autorizar un pago con una referencia nueva y `tok_aprobada`, guardar el folio recibido en la variable `FolioPago`, consultar el pago, emitir la factura, reembolsar y consultar nuevamente. Los ejemplos guardados incluyen respuestas exitosas y SOAP Faults.

**API REST:** usar un entorno de prueba con las habitaciones iniciales y sin reservas ni huéspedes previos. Ejecutar los casos numerados del 01 al 18 en orden, incluyendo las peticiones de preparación. Crear el huésped antes del caso 02. Ajustar `HabitacionId` al identificador de la habitación 102 y `HuespedId`, `ReservaId`, `ReservaId2` y `FolioPago` a los valores obtenidos durante la ejecución. Para las pruebas complementarias, utilizar el ID de la habitación creada como `HabitacionPruebaId`.

En el caso 15, comprobar el reembolso con `consultarPago` de la colección SOAP de pagos. Para el caso 18, detener el proveedor de divisas, ejecutar la cotización y comprobar el HTTP 503; después, iniciar nuevamente el proveedor. Si las fechas de enero de 2027 ya pasaron, actualizar las fechas de las solicitudes manteniendo los intervalos y traslapes de los casos.

Los ejemplos guardados documentan respuestas históricas. Para comprobar el comportamiento actual, enviar las peticiones al servidor y verificar los códigos HTTP y cuerpos de respuesta.

### Pruebas automatizadas Java

Con MySQL iniciado, desde `api/` y con `DB_USERNAME` y `DB_PASSWORD` configuradas:

```powershell
.\mvnw.cmd clean test
```

Para ejecutar adicionalmente las pruebas específicas de integración SOAP, mantener los proveedores en sus puertos habituales y ejecutar:

```powershell
.\mvnw.cmd "-Dtest=DivisasSoapIT,PagosSoapIT,ServicioNoDisponibleIT" test
```

Los puertos 19991 y 19992 deben estar libres para las pruebas de indisponibilidad. Utilizar datos de prueba y evitar ejecutar las pruebas de pagos sobre un entorno que contenga operaciones que deban conservarse.

### Regresión de los casos de aceptación

El [script de regresión](tests/regresion_hotel_colibri.py) automatiza los 18 casos obligatorios, comprueba códigos HTTP y contenido de las respuestas, verifica el reembolso directamente mediante SOAP y registra los resultados en JSON.

Para reproducir la ejecución final registrada, utilizar el commit `5c0eccd1cc1e309061f7f77f464fa2214ba191f6`, una base de datos vacía e instancias independientes de los servicios. El script requiere un árbol de trabajo limpio; la variable opcional `EXPECTED_COMMIT` permite comprobar la versión esperada. Desde la raíz del repositorio, crear una copia de trabajo separada:

```powershell
git fetch --all
git worktree add --detach ../hotel-colibri-regresion 5c0eccd1cc1e309061f7f77f464fa2214ba191f6
cd ../hotel-colibri-regresion
python -m venv soap/.venv
.\soap\.venv\Scripts\python.exe -m pip install -r soap/requirements.txt
```

Crear un esquema nuevo y vacío en MySQL:

```sql
CREATE DATABASE hotel_colibri_regresion;
```

En una terminal situada en `hotel-colibri-regresion/api`, configurar las credenciales y arrancar la API de pruebas:

```powershell
$env:DB_USERNAME = Read-Host "Usuario de MySQL"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Contraseña de MySQL" -AsSecureString)).Password
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/hotel_colibri_regresion"
$env:SERVER_PORT = "18080"
$env:SOAP_DIVISAS_URL = "http://127.0.0.1:18001/"
$env:SOAP_PAGOS_URL = "http://127.0.0.1:18002/"
.\mvnw.cmd spring-boot:run
```

Cuando la API haya iniciado, ejecutar desde la raíz de la copia de trabajo:

```powershell
$env:EXPECTED_COMMIT = "5c0eccd1cc1e309061f7f77f464fa2214ba191f6"
python tests/regresion_hotel_colibri.py
```

El script inicia y detiene sus propios proveedores SOAP en los puertos 18001 y 18002. Al terminar, muestra la ruta de la carpeta con `resultados.json` y los registros de los proveedores. Para repetir la prueba, usar un esquema vacío distinto; el script rechaza bases con reservas o huéspedes existentes. Si las fechas originales ya pasaron, será necesario adaptar el guion.

### Resultados y evidencias

| Conjunto | Resultado |
|---|---|
| Maven (`clean test`) | 32 pruebas aprobadas |
| Integración SOAP (`DivisasSoapIT`, `PagosSoapIT`, `ServicioNoDisponibleIT`) | 16 pruebas aprobadas |
| Regresión de aceptación REST/SOAP | 18 de 18 casos aprobados |
| Pruebas complementarias de habitaciones (versión anterior a la refactorización) | 9 casos aprobados |

- [Regresión previa a la refactorización](docs/evidencias/regresion/resultados.json).
- [Regresión final](docs/evidencias/regresion-final/resultados.json).
- [Evidencias SOAP: divisas](docs/evidencias/soap-divisas/).
- [Evidencias SOAP: pagos](docs/evidencias/soap-pagos/).
- [Evidencias REST](docs/evidencias/rest/).
- [Evidencias complementarias](docs/evidencias/rest-complementarias/).

## Estructura del repositorio

```text
hotel-colibri/
├── soap/
│   ├── divisas_service.py
│   ├── pagos_service.py
│   └── requirements.txt
├── api/
│   ├── pom.xml
│   ├── src/main/java/
│   ├── src/main/resources/wsdl/
│   └── src/test/java/
├── docs/
│   ├── arquitectura_y_diseno.pdf
│   ├── hotel-colibri.postman_collection.json
│   ├── DivisasService.postman_collection.json
│   ├── PagosService.postman_collection.json
│   └── evidencias/
├── tests/
│   └── regresion_hotel_colibri.py
└── README.md
```

## Alcance y limitaciones

- Las tasas de cambio son fijas: 1 USD = 18 MXN, 1 EUR = 21 MXN y 1 CAD = 13 MXN.
- Los pagos, reembolsos y facturas son simulados. No se utilizan tarjetas ni servicios financieros reales. Los folios del proveedor SOAP se almacenan en memoria y se pierden al reiniciarlo.
- Las reservas se persisten en MySQL. Se utilizan bloqueos transaccionales para proteger operaciones críticas; no se realizaron pruebas específicas de concurrencia ni de recuperación ante fallos de persistencia posteriores a una operación SOAP exitosa.
- No se implementan transacciones distribuidas entre MySQL y los proveedores SOAP.
- El adaptador de divisas comprueba que el importe convertido sea positivo y que la moneda devuelta, cuando esté presente, coincida con la solicitada. Se probó con mocks la omisión de `monedaDestino`, no con otro proveedor real. Una conversión que redondee a cero se considera una respuesta inválida por el adaptador.

## Uso de inteligencia artificial

Se utilizó ChatGPT como herramienta de apoyo para la comprensión de conceptos de SOA, el desarrollo del sistema, la preparación de pruebas y la documentación técnica.
