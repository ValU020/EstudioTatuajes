# Estudio de Tatuajes

Sistema cliente-servidor para la gestión integral de tatuadores, clientes y agendamiento de citas de un estudio de tatuajes. El backend está desarrollado como una API REST en Python con **FastAPI** y persistencia en **SQLite** mediante **SQLModel**, mientras que el cliente es una aplicación de consola en **Java** estructurada bajo el patrón arquitectónico **MVC**.

## Características y reglas de negocio

* **Validación estricta de datos:** Control de formato en nombres (únicamente letras y espacios), teléfonos (solo dígitos numéricos entre 7 y 15 caracteres) y correos electrónicos válidos.
* **Agendamiento inteligente:** Bloqueo de fechas anteriores al día actual y soporte tanto para citas con hora específica (`HH:MM`) como para sesiones de día completo (`todo_el_dia`).
* **Estado automático de citas:** Cálculo dinámico del estado (`Pendiente` o `Completada`) según la fecha y hora programada al consultar, además de cancelación con eliminación directa del sistema.
* **Disponibilidad dinámica de tatuadores:** Consulta en tiempo real de tatuadores disponibles según fecha y hora para evitar cruces de horario en un mismo bloque o en jornadas de día completo.

## Requisitos del sistema

* **Python:** 3.11 o superior
* **FastAPI / SQLModel:** Instalables mediante `requirements.txt`
* **Java (JDK):** 17 o superior
* **Apache Maven:** 3.9 o superior

## Estructura del proyecto

```text
mi-proyecto/
├── api/                          # Servidor API REST en FastAPI + SQLModel
│   ├── app/
│   │   ├── routers/
│   │   │   ├── citas.py          # Endpoints CRUD, filtros y reglas de horario
│   │   │   ├── clientes.py       # Endpoints CRUD de clientes
│   │   │   └── tatuadores.py     # Endpoints CRUD y disponibilidad dinámica
│   │   ├── database.py           # Conexión y configuración de SQLite
│   │   ├── main.py               # Punto de entrada de la aplicación FastAPI
│   │   └── models.py             # Modelos de datos y validaciones Pydantic/SQLModel
│   └── requirements.txt          # Dependencias de Python
├── cliente/                      # Cliente Java con arquitectura MVC
│   ├── src/main/java/
│   │   ├── Controller/
│   │   │   └── EstudioController.java
│   │   ├── Model/
│   │   │   ├── Cita.java
│   │   │   ├── Cliente.java
│   │   │   └── Tatuador.java
│   │   ├── Repository/
│   │   │   ├── ApiClient.java
│   │   │   ├── ApiCrudRepository.java
│   │   │   ├── ApiException.java
│   │   │   ├── CitaRepository.java
│   │   │   ├── ClienteRepository.java
│   │   │   ├── CrudRepository.java
│   │   │   └── TatuadorRepository.java
│   │   ├── View/
│   │   │   └── ConsolaView.java
│   │   └── Main.java
│   └── pom.xml                   # Configuración y dependencias Maven
├── Diagramas/                         # Diagramas de modelo de datos y clases UML
│   ├── modelo-datos.pdf
│   └── diagrama-clases.png
└── .gitignore
