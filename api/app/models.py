"""
Modelos de datos (SQLModel) y reglas de validación.

Para cada entidad se separan 4 esquemas:
  - Base   : campos comunes (y restricciones de longitud/rango).
  - Table  : la tabla real en SQLite (agrega id y relaciones).
  - Create : lo que el cliente ENVÍA al crear/actualizar (sin id). Aquí viven las
             validaciones de formato (nombre, teléfono, correo, fecha, hora).
  - Public : lo que la API DEVUELVE (con id).

Las validaciones están SOLO en los esquemas Create: así se revisa lo que llega, pero
nunca se rompe la lectura de datos que ya estaban guardados.
"""
import re
from datetime import date, datetime, time
from typing import Optional

from pydantic import field_validator
from sqlmodel import Field, Relationship, SQLModel

# ======================================================================
# REGLAS DE VALIDACIÓN REUTILIZABLES
# ======================================================================
REGEX_NOMBRE = r"^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]+$"   # letras (con tildes y ñ) y espacios
REGEX_TELEFONO = r"^[0-9]{7,15}$"              # solo dígitos, entre 7 y 15
REGEX_CORREO = r"^[\w\.-]+@[\w\.-]+\.\w+$"     # algo@dominio.ext
REGEX_FECHA = r"^[0-9]{4}-[0-9]{2}-[0-9]{2}$"           # YYYY-MM-DD
REGEX_HORA = r"^([01][0-9]|2[0-3]):[0-5][0-9]$"      # HH:MM (00:00 a 23:59)


def validar_nombre(valor: str) -> str:
    """Solo letras (incluye tildes y ñ) y espacios. Rechaza números y símbolos."""
    valor = valor.strip()
    if not valor or not re.fullmatch(REGEX_NOMBRE, valor):
        raise ValueError("solo se permiten letras (con tildes y ñ) y espacios")
    return valor


def validar_telefono(valor: str) -> str:
    """Solo dígitos, entre 7 y 15. Rechaza letras, espacios y símbolos."""
    if not re.fullmatch(REGEX_TELEFONO, valor):
        raise ValueError("el teléfono debe tener solo dígitos (entre 7 y 15)")
    return valor


def validar_correo(valor: str) -> str:
    """Formato de correo: texto@dominio.ext"""
    if not re.fullmatch(REGEX_CORREO, valor):
        raise ValueError("el correo no tiene un formato válido (ej. nombre@dominio.com)")
    return valor


def validar_formato_fecha(valor: str) -> date:
    """Convierte 'YYYY-MM-DD' a date. Lanza ValueError si el formato o la fecha no son válidos."""
    if not re.fullmatch(REGEX_FECHA, valor):
        raise ValueError("la fecha debe tener formato YYYY-MM-DD")
    try:
        return date.fromisoformat(valor)
    except ValueError:
        raise ValueError("la fecha no existe en el calendario")


def normalizar_hora(valor: Optional[str]) -> Optional[str]:
    """
    Hora vacía, None o 'N/A'  ->  None (la cita dura todo el día).
    Cualquier otro valor debe ser una hora válida HH:MM.
    """
    if valor is None:
        return None
    if not isinstance(valor, str):
        raise ValueError("la hora debe ser un texto con formato HH:MM")
    limpio = valor.strip()
    if limpio.lower() in ("", "n/a"):
        return None
    if not re.fullmatch(REGEX_HORA, limpio):
        raise ValueError("la hora debe tener formato HH:MM (00:00 a 23:59)")
    return limpio


# ======================================================================
# TATUADOR
# ======================================================================
class TatuadorBase(SQLModel):
    nombre: str = Field(min_length=2, max_length=80)
    especialidad: str = Field(min_length=3, max_length=50)
    tarifa_hora: float = Field(gt=0)  # debe ser mayor a 0
    telefono: str = Field(min_length=7, max_length=15)
    correo: str = Field(min_length=5, max_length=100)
    # La disponibilidad ya no es un campo fijo: se calcula según las citas (ver
    # GET /tatuadores/disponibles).


class Tatuador(TatuadorBase, table=True):
    """Tabla 'tatuador'. Un tatuador tiene muchas citas (1:N)."""
    id: int | None = Field(default=None, primary_key=True)
    citas: list["Cita"] = Relationship(back_populates="tatuador")


class TatuadorCreate(TatuadorBase):
    @field_validator("nombre")
    @classmethod
    def _nombre(cls, v: str) -> str:
        return validar_nombre(v)

    @field_validator("telefono")
    @classmethod
    def _telefono(cls, v: str) -> str:
        return validar_telefono(v)

    @field_validator("correo")
    @classmethod
    def _correo(cls, v: str) -> str:
        return validar_correo(v)


class TatuadorPublic(TatuadorBase):
    id: int


# ======================================================================
# CLIENTE
# ======================================================================
class ClienteBase(SQLModel):
    nombre: str = Field(min_length=2, max_length=80)
    telefono: str = Field(min_length=7, max_length=15)
    correo: str = Field(min_length=5, max_length=100)
    mayor_edad: bool = Field(default=True)


class Cliente(ClienteBase, table=True):
    """Tabla 'cliente'. Un cliente tiene muchas citas (1:N)."""
    id: int | None = Field(default=None, primary_key=True)
    citas: list["Cita"] = Relationship(back_populates="cliente")


class ClienteCreate(ClienteBase):
    @field_validator("nombre")
    @classmethod
    def _nombre(cls, v: str) -> str:
        return validar_nombre(v)

    @field_validator("telefono")
    @classmethod
    def _telefono(cls, v: str) -> str:
        return validar_telefono(v)

    @field_validator("correo")
    @classmethod
    def _correo(cls, v: str) -> str:
        return validar_correo(v)


class ClientePublic(ClienteBase):
    id: int


# ======================================================================
# CITA
# ======================================================================
class CitaBase(SQLModel):
    fecha: str = Field(min_length=10, max_length=10)  # YYYY-MM-DD
    hora: Optional[str] = Field(default=None, max_length=5)  # HH:MM; None = todo el día
    zona_cuerpo: str = Field(min_length=2, max_length=50)
    tamano_cm: int = Field(ge=1)  # mayor o igual a 1
    tatuador_id: int
    cliente_id: int
    # 'estado' NO se guarda: se calcula al consultar (ver calcular_estado).


class Cita(CitaBase, table=True):
    """Tabla 'cita'. Tiene dos llaves foráneas: hacia tatuador y hacia cliente."""
    id: int | None = Field(default=None, primary_key=True)
    # True cuando no se indicó hora: la cita ocupa al tatuador todo ese día
    todo_el_dia: bool = Field(default=False)
    # Se redefinen las dos columnas para marcarlas como llaves foráneas
    tatuador_id: int = Field(foreign_key="tatuador.id")
    cliente_id: int = Field(foreign_key="cliente.id")

    tatuador: Tatuador | None = Relationship(back_populates="citas")
    cliente: Cliente | None = Relationship(back_populates="citas")


class CitaCreate(CitaBase):
    """Datos que envía el cliente. La hora vacía o 'N/A' significa 'todo el día'."""

    @field_validator("fecha")
    @classmethod
    def _fecha(cls, v: str) -> str:
        """Formato YYYY-MM-DD válido y no anterior a hoy."""
        if validar_formato_fecha(v) < date.today():
            raise ValueError("la fecha no puede ser anterior a hoy")
        return v

    @field_validator("hora", mode="before")
    @classmethod
    def _hora(cls, v):
        return normalizar_hora(v)


def calcular_estado(fecha: str, hora: Optional[str], todo_el_dia: bool,
                    ahora: Optional[datetime] = None) -> str:
    """
    Estado automático de una cita:
      - 'Completada' si su fecha/hora ya pasó respecto al momento actual.
      - 'Pendiente'  si todavía no llega.
    Una cita de todo el día se completa cuando el día termina.
    """
    ahora = ahora or datetime.now()
    dia = date.fromisoformat(fecha)
    if todo_el_dia or hora is None:
        ya_paso = dia < ahora.date()
    else:
        h, m = (int(parte) for parte in hora.split(":"))
        ya_paso = datetime.combine(dia, time(h, m)) < ahora
    return "Completada" if ya_paso else "Pendiente"


class CitaPublic(CitaBase):
    id: int
    todo_el_dia: bool
    estado: str  # calculado, no se guarda en la base de datos

    @classmethod
    def desde_cita(cls, cita: Cita) -> "CitaPublic":
        """Convierte una fila de la tabla en la respuesta, calculando el estado."""
        return cls(
            **cita.model_dump(),
            estado=calcular_estado(cita.fecha, cita.hora, cita.todo_el_dia),
        )
