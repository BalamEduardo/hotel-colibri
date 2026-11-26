
# Hotel Colibrí

Proyecto final de Arquitectura Orientada a Servicios (SOA).

## Descripción

Sistema de reservas hoteleras que integra dos servicios SOAP
desarrollados en Python y una API REST desarrollada en Java
con Spring Boot y MySQL.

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
- Maven
- MySQL
- Postman
- Git y GitHub

## Arquitectura

| Componente | Protocolo | Puerto |
|---|---|---|
| Servicio de divisas | SOAP | 8001 |
| Servicio de pagos y facturación | SOAP | 8002 |
| API del hotel | REST | 8080 |
| Base de datos | MySQL | 3306 |

## Estructura del proyecto

- soap/: servicios SOAP en Python.
- api/: API REST con Spring Boot.
- docs/: documentación, pruebas y evidencias.

## Base de datos

Crear el esquema hotel_colibri en MySQL.

```sql
CREATE DATABASE IF NOT EXISTS hotel_colibri;
```

Las credenciales se configuran mediante las variables
de entorno DB_USERNAME y DB_PASSWORD.

## Estado del proyecto

En desarrollo.

## Uso de inteligencia artificial

Se utiliza ChatGPT como herramienta de apoyo para el
aprendizaje, comprensión de conceptos y resolución de errores.
