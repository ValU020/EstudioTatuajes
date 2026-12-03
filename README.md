# 🖋️ Estudio de Tatuajes

Sistema para gestionar **tatuadores, clientes y citas** de un estudio de tatuajes. Está formado por dos partes:

- **`api/`**: API REST en Python (FastAPI + SQLModel + SQLite).
- **`cliente/`**: aplicación de consola en Java (patrón MVC + Repository) que consume la API.

## Estructura del proyecto

```
mi-proyecto/
├── api/
│   ├── requirements.txt
│   └── app/
│       ├── main.py          # Punto de entrada de FastAPI
│       ├── database.py      # Motor SQLite y sesión por petición
│       ├── models.py        # Entidades y esquemas (SQLModel)
│       └── routers/
│           ├── tatuadores.py
│           ├── clientes.py
│           └── citas.py
└── cliente/
    ├── pom.xml
    └── src/main/java/
        ├── Main.java
        ├── Controller/EstudioController.java
        ├── View/ConsolaView.java
        ├── Model/            # Tatuador, Cliente, Cita
        └── Repository/       # CrudRepository, ApiCrudRepository, ApiClient, ...
```

## Requisitos

| Parte    | Requisitos                      |
|----------|---------------------------------|
| API      | Python 3.10 o superior          |
| Cliente  | Java 17 y Maven                 |

## Cómo ejecutarlo

Primero se levanta la API y después el cliente (que se conecta a `http://127.0.0.1:8000`).

### 1. API

```bash
cd api
python -m venv .venv

# Linux / macOS
source .venv/bin/activate
# Windows (PowerShell)
# .venv\Scripts\Activate.ps1

pip install -r requirements.txt
fastapi dev app/main.py
```

- La base de datos `tatuajes.db` (SQLite) se crea sola la primera vez que arranca la API.
- Documentación interactiva (Swagger): <http://127.0.0.1:8000/docs>

### 2. Cliente de consola

En otra terminal:

```bash
cd cliente
mvn compile exec:java
```

## Endpoints de la API

| Recurso      | Método y ruta                                             | Descripción                               |
|--------------|-----------------------------------------------------------|-------------------------------------------|
| Tatuadores   | `GET /tatuadores`                                         | Listar                                    |
|              | `GET /tatuadores/disponibles?fecha=YYYY-MM-DD&hora=HH:MM` | Tatuadores libres en esa fecha y hora     |
|              | `GET /tatuadores/{id}`                                    | Consultar uno                             |
|              | `GET /tatuadores/{id}/citas`                              | Citas de un tatuador                      |
|              | `POST /tatuadores`                                        | Crear                                     |
|              | `PUT /tatuadores/{id}`                                    | Actualizar                                |
|              | `DELETE /tatuadores/{id}`                                 | Eliminar                                  |
| Clientes     | `GET /clientes`, `GET /clientes/{id}`                     | Listar / consultar                        |
|              | `POST /clientes`                                          | Crear                                     |
|              | `PUT /clientes/{id}`                                      | Actualizar                                |
|              | `DELETE /clientes/{id}`                                   | Eliminar                                  |
| Citas        | `GET /citas`, `GET /citas/{id}`                           | Listar / consultar                        |
|              | `POST /citas`                                             | Agendar                                   |
|              | `PUT /citas/{id}`                                         | Reagendar / modificar                     |
|              | `DELETE /citas/{id}`                                      | Cancelar                                  |

## Reglas de negocio

- El cliente debe ser **mayor de edad** para registrarse.
- No se puede agendar una cita con un tatuador o cliente que no existe.
- Un tatuador **no puede tener dos citas en el mismo horario**. Una cita de todo el día bloquea toda la fecha.
- No se puede eliminar un tatuador ni un cliente que tenga citas asociadas.
- El **estado** de la cita (`Pendiente` o `Completada`) se calcula automáticamente según la fecha y hora; no se guarda en la base de datos.

## Diagramas de clases (UML)

### Cliente Java: capa MVC

```mermaid
classDiagram
direction TB
class Main {
  +main(args)$
}
class EstudioController {
  +iniciar()
  -gestionarCrud(repo, form)
  -gestionarCitas()
  -agendarCita()
  -consultarCitas()
  -reagendarCita()
  -cancelarCita()
  -verCitasDeTatuador()
  -verTatuadoresDisponibles()
}
class ConsolaView {
  -Scanner scanner
  +mostrarMenuPrincipal() int
  +mostrarMenuCrud() int
  +mostrarMenuCitas() int
  +pedirDatosTatuador() Tatuador
  +pedirDatosCliente() Cliente
  +pedirDatosCita() Cita
  +pedirCambiosCita(actual) Cita
  +elegirTatuador(lista) int
  +leerNombre() String
  +leerTelefono() String
  +leerCorreo() String
  +leerFechaFutura() String
  +leerHoraOpcional() String
  +leerEntero() int
  +leerSiNo() boolean
  +mostrarMensaje()
  +mostrarError()
  +mostrarLista()
}
class TatuadorRepository
class ClienteRepository
class CitaRepository
class Tatuador {
  -Integer id
  -String nombre
  -String especialidad
  -double tarifaHora
  -String telefono
  -String correo
  +toString() String
}
class Cliente {
  -Integer id
  -String nombre
  -String telefono
  -String correo
  -boolean mayorEdad
  +toString() String
}
class Cita {
  -Integer id
  -String fecha
  -String hora
  -Boolean todoElDia
  -String zonaCuerpo
  -int tamanoCm
  -String estado
  -int tatuadorId
  -int clienteId
  +toString() String
}
Main ..> EstudioController : crea e inyecta
EstudioController --> ConsolaView : vista
EstudioController --> TatuadorRepository : tatuadorRepo
EstudioController --> ClienteRepository : clienteRepo
EstudioController --> CitaRepository : citaRepo
ConsolaView ..> Tatuador : crea
ConsolaView ..> Cliente : crea
ConsolaView ..> Cita : crea
Cita ..> Tatuador : tatuadorId
Cita ..> Cliente : clienteId
```

### Cliente Java: repositorios y comunicación HTTP

```mermaid
classDiagram
direction TB
class CrudRepository~T~ {
  <<interface>>
  +listar() List~T~
  +buscarPorId(id) T
  +crear(entidad) T
  +actualizar(id, entidad) T
  +eliminar(id)
}
class ApiCrudRepository~T~ {
  <<abstract>>
  #ApiClient api
  #String rutaBase
  #Class~T~ clase
}
class TatuadorRepository {
  +listarDisponibles(fecha, hora) List~Tatuador~
  +listarCitas(tatuadorId) List~Cita~
}
class ClienteRepository
class CitaRepository
class ApiClient {
  -String baseUrl
  -HttpClient httpClient
  -ObjectMapper mapper
  +enviar(metodo, ruta, cuerpo, tipo) T
  +tipo(clase) JavaType
  +tipoLista(clase) JavaType
  -extraerMensajeError(cuerpo, status) String
}
class ApiException {
  -int statusCode
  +getStatusCode() int
}
class RuntimeException
CrudRepository <|.. ApiCrudRepository
ApiCrudRepository <|-- TatuadorRepository : T = Tatuador
ApiCrudRepository <|-- ClienteRepository : T = Cliente
ApiCrudRepository <|-- CitaRepository : T = Cita
ApiCrudRepository --> ApiClient : api
ApiClient ..> ApiException : lanza
RuntimeException <|-- ApiException
```

### API Python: entidades

```mermaid
classDiagram
direction TB
class TatuadorBase {
  <<SQLModel>>
  +str nombre
  +str especialidad
  +float tarifa_hora
  +str telefono
  +str correo
}
class ClienteBase {
  <<SQLModel>>
  +str nombre
  +str telefono
  +str correo
  +bool mayor_edad
}
class CitaBase {
  <<SQLModel>>
  +str fecha
  +str hora
  +str zona_cuerpo
  +int tamano_cm
  +int tatuador_id
  +int cliente_id
}
class Tatuador {
  <<table>>
  +int id PK
  +list~Cita~ citas
}
class Cliente {
  <<table>>
  +int id PK
  +list~Cita~ citas
}
class Cita {
  <<table>>
  +int id PK
  +bool todo_el_dia
  +int tatuador_id FK
  +int cliente_id FK
  +Tatuador tatuador
  +Cliente cliente
}
TatuadorBase <|-- Tatuador
ClienteBase <|-- Cliente
CitaBase <|-- Cita
Tatuador "1" -- "0..*" Cita : citas
Cliente "1" -- "0..*" Cita : citas
```

### API Python: esquemas de entrada y salida

```mermaid
classDiagram
direction LR
class TatuadorBase {
  <<SQLModel>>
}
class ClienteBase {
  <<SQLModel>>
}
class CitaBase {
  <<SQLModel>>
}
class TatuadorCreate {
  -_nombre(v) str
  -_telefono(v) str
  -_correo(v) str
}
class TatuadorPublic {
  +int id
}
class ClienteCreate {
  -_nombre(v) str
  -_telefono(v) str
  -_correo(v) str
}
class ClientePublic {
  +int id
}
class CitaCreate {
  -_fecha(v) str
  -_hora(v) str
}
class CitaPublic {
  +int id
  +bool todo_el_dia
  +str estado
  +desde_cita(cita)$ CitaPublic
}
TatuadorBase <|-- TatuadorCreate
TatuadorBase <|-- TatuadorPublic
ClienteBase <|-- ClienteCreate
ClienteBase <|-- ClientePublic
CitaBase <|-- CitaCreate
CitaBase <|-- CitaPublic
```

## Tecnologías

- **API:** Python, FastAPI, SQLModel, SQLite
- **Cliente:** Java 17, Maven, Jackson (JSON), `java.net.http.HttpClient`
