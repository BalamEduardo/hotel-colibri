# Hotel Colibrí — Diagrama general de arquitectura

**Corte de avance:** 27/11/2026. Arquitectura prevista con el estado de los componentes de la base Java y de los proveedores SOAP.

- Verde: desarrollado y comprobado de forma independiente.
- Azul: entorno configurado.
- Naranja: pendiente de implementación o de integración completa en este corte.
- Flechas discontinuas: comunicación prevista, aún no comprobada de extremo a extremo.

```mermaid
flowchart TD
    C["Postman / Cliente"]
    subgraph API["API REST · Java 21 · Spring Boot · Puerto 8080"]
        direction TB
        H["Controladores<br/>Habitaciones y huéspedes"]
        R["Controladores<br/>Reservas y cotizaciones"]
        V["Controlador REST<br/>Divisas"]
        S["Servicios de negocio<br/>Validaciones y reglas del hotel"]
        J["Repositorios JPA"]
        I["Interfaces Java<br/>DivisasClient · PagosClient"]
        E["Excepciones compartidas<br/>GlobalExceptionHandler · ProblemDetail"]
        A["Adaptadores SOAP"]
        G["Clientes generados con wsimport"]
        W["Contratos WSDL locales<br/>divisas.wsdl · pagos.wsdl"]
        H -.-> S
        R -.-> S
        V -.-> S
        S -.-> J
        S -.-> I
        S -.->|"Excepciones de negocio"| E
        I -.->|"Implementadas por"| A
        A -.-> G
        W -.->|"Generación durante la construcción"| G
        A -.->|"Traducción de SOAP Faults"| E
    end
    M[("MySQL · 3306<br/>hotel_colibri")]
    D["SOAP Divisas<br/>Python · Spyne · 8001<br/>3 operaciones"]
    P["SOAP Pagos y facturación<br/>Python · Spyne · 8002<br/>4 operaciones · memoria"]
    C -.->|"HTTP / JSON"| H
    C -.-> R
    C -.-> V
    E -.->|"HTTP / ProblemDetail"| C
    J -.->|"JDBC / SQL"| M
    G -.->|"SOAP 1.1 / XML sobre HTTP"| D
    G -.->|"SOAP 1.1 / XML sobre HTTP"| P
    C <-->|"SOAP / XML · pruebas directas"| D
    C <-->|"SOAP / XML · pruebas directas"| P
    classDef hecho fill:#e8f5e9,stroke:#16a34a,color:#14532d
    classDef pendiente fill:#fff4df,stroke:#d97706,color:#78350f
    classDef entorno fill:#e8f1ff,stroke:#2563eb,color:#1e3a8a
    class C,I,E,W,D,P hecho
    class H,R,V,S,J,A,G pendiente
    class M entorno
    style API fill:#eff6ff,stroke:#2563eb,color:#1e3a8a
```

La API REST será la fachada del sistema: el consumidor solicita operaciones HTTP/JSON, los servicios Java aplican las reglas del hotel y utilizan repositorios JPA para persistencia o interfaces internas para solicitar conversiones y pagos.

Los contratos WSDL definen la comunicación SOAP entre sistemas; las interfaces Java desacoplan la lógica de negocio de los futuros adaptadores. El WSDL no ejecuta operaciones. Los proveedores Python funcionan de forma independiente de MySQL; pagos conserva su estado en memoria.

**Estado comprobado:** ambos servicios Python y WSDL integrados; interfaces Java y seis excepciones compartidas con manejador global disponibles en develop. Se reportaron seis pruebas automatizadas exitosas del manejador con JUnit y MockMvc. Las llamadas reales de Java a Python, los clientes generados, los adaptadores y la composición REST todavía no se han verificado. El esquema y la conexión inicial de MySQL se configuraron; el diagrama no certifica que las entidades y repositorios de los demás integrantes estén terminados.

Este es un diagrama de arquitectura general, no una evidencia de funcionamiento integral. Consultar [BITACORA.md](BITACORA.md) para el avance y [ACUERDOS.md](ACUERDOS.md) para la distribución de responsabilidades y los contratos propuestos.
