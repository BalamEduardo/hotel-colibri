# Hotel Colibrí

Proyecto final de Arquitectura Orientada a Servicios (SOA).

## Descripción

Sistema de gestión de reservas hoteleras basado en una arquitectura orientada a servicios, que integra una API REST desarrollada en Java con servicios SOAP independientes desarrollados en Python y una base de datos MySQL.

## Integrantes

- Balam Eduardo Silva Dominguez
- Maria Fernanda Covarrubias Mugica
- Eduardo Oropeza Viola

## Tecnologías

- Python 3.11
- Spyne 2.14.0
- lxml 6.1.3
- Java 21
- Spring Boot 4.2.0
- Metro JAX-WS 4.0.4
- Springdoc OpenAPI 3.2.1
- Maven
- MySQL 8.0
- Postman
- Git y GitHub

## Arquitectura

```mermaid
flowchart TD
    C[Cliente] -->|REST / JSON| A[API REST - Java]
    A -->|JPA / JDBC| M[(MySQL)]
    A -->|SOAP / XML| D[Servicio de divisas - Python]
    A -->|SOAP / XML| P[Servicio de pagos - Python]
```

| Componente | Protocolo | Puerto |
|---|---|---|
| Servicio de divisas | SOAP | 8001 |
| Servicio de pagos y facturación | SOAP | 8002 |
| API del hotel | REST | 8080 |
| Base de datos | MySQL | 3306 |

## Estructura del proyecto

- `soap/`: servicios SOAP desarrollados en Python.
- `api/`: API REST desarrollada con Spring Boot, contratos WSDL y pruebas automatizadas.
- `docs/`: documentación del proyecto.

## Requisitos previos

- Python 3.11.
- JDK 21.
- MySQL Server.
- Git.
- Postman.

El proyecto incluye Maven Wrapper, por lo que no es necesario instalar Maven por separado.

## Instalación y ejecución

Las siguientes instrucciones corresponden a Windows con PowerShell.

### 1. Clonar el repositorio

```powershell
git clone https://github.com/BalamEduardo/hotel-colibri.git
cd hotel-colibri
```

### 2. Configurar el entorno de Python

```powershell
cd soap
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
```

### 3. Iniciar el servicio de divisas

Desde la carpeta `soap`, con el entorno virtual activado:

```powershell
python divisas_service.py
```

### 4. Iniciar el servicio de pagos

Abrir una segunda terminal desde la raíz del repositorio:

```powershell
cd soap
.\.venv\Scripts\Activate.ps1
python pagos_service.py
```

Mantener ambos servicios en ejecución.

### 5. Configurar la base de datos

Iniciar MySQL y crear el esquema:

```sql
CREATE DATABASE IF NOT EXISTS hotel_colibri;
```

### 6. Iniciar la API REST

Abrir una tercera terminal desde la raíz del repositorio:

```powershell
cd api

$env:DB_USERNAME = "root"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Contraseña de MySQL" -AsSecureString)).Password

.\mvnw.cmd clean spring-boot:run
```

Las credenciales deben corresponder al usuario de MySQL de cada entorno.

Los clientes SOAP se generan automáticamente mediante wsimport durante la compilación del proyecto.

## Acceso a los servicios

| Recurso | URL |
|---|---|
| API REST | http://localhost:8080 |
| WSDL de divisas | http://localhost:8001/?wsdl |
| WSDL de pagos | http://localhost:8002/?wsdl |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI | http://localhost:8080/v3/api-docs |

## Servicios SOAP

### Divisas

- listarMonedas
- obtenerTipoCambio
- convertir: devuelve `convertirResult` (decimal con dos decimales) y `monedaDestino` (código de moneda de destino).

### Pagos y facturación

- autorizarPago
- consultarPago
- reembolsarPago
- emitirFactura

## Pruebas

Las pruebas de los servicios SOAP y la API REST se realizan mediante Postman.

### Pruebas directas SOAP en Postman

Importar las colecciones JSON v2.1:

- [DivisasService](docs/DivisasService.postman_collection.json), variable `DivisasBaseUrl` = `http://localhost:8001`.
- [PagosService](docs/PagosService.postman_collection.json), variable `PagosBaseUrl` = `http://localhost:8002`.

Con los dos proveedores Python activos:

1. En DivisasService, ejecutar `listarMonedas`, `obtenerTipoCambio` y `convertir`. Se pueden consultar los ejemplos guardados de resultados exitosos y SOAP Faults.
2. En PagosService, ejecutar `autorizarPago` con una referencia nueva, monto positivo, moneda soportada y `tok_aprobada`.
3. Copiar el folio de pago recibido en la variable de colección `FolioPago`.
4. Ejecutar `consultarPago`, `emitirFactura`, `reembolsarPago` y nuevamente `consultarPago`, en ese orden. Para repetir el flujo, crear otro pago y actualizar la variable.
5. Para comprobar errores, usar los parámetros de los ejemplos guardados y preparar el estado correspondiente (por ejemplo, repetir una operación que ya se realizó). Los ejemplos son respuestas guardadas, no pruebas automatizadas.

Los folios de los ejemplos son históricos. Al reiniciar el proveedor de pagos se pierde su estado, de modo que hay que autorizar un nuevo pago. Los SOAP Faults de negocio se reciben con HTTP 500 en las llamadas directas; la API REST realiza su propia traducción de errores.

Capturas: [divisas](docs/evidencias/soap-divisas/) y [pagos](docs/evidencias/soap-pagos/).

### Pruebas automatizadas Java

El proyecto también incluye pruebas automatizadas con JUnit, Mockito y MockMvc.

Para ejecutar las pruebas de integración SOAP y de manejo de errores, mantener ambos servicios Python en ejecución y utilizar el siguiente comando desde la carpeta `api`:

```powershell
.\mvnw.cmd clean "-Dtest=DivisasSoapIT,PagosSoapIT,ServicioNoDisponibleIT,SoapExecutorTest,GlobalExceptionHandlerTest,DivisasControllerTest" test
```

Los puertos locales 19991 y 19992 deben estar libres para las pruebas de indisponibilidad. Estas pruebas de infraestructura no sustituyen las pruebas funcionales REST del sistema completo.

## Consideraciones

- Las tasas de cambio son fijas.
- Los pagos, reembolsos y facturas son simulados.
- Los registros del servicio de pagos se almacenan en memoria.
- Las credenciales de la base de datos se configuran mediante variables de entorno.

## Distribución de responsabilidades

| Integrante | Responsabilidad |
|---|---|
| Balam | Servicios SOAP e integración con Java. |
| Maria Fernanda | Habitaciones y huéspedes. |
| Eduardo | Reservas y composición de servicios. |

## Uso de inteligencia artificial

Se utilizó ChatGPT como herramienta de apoyo para el aprendizaje, comprensión de conceptos de programación y SOA.
