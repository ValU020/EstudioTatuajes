"""
Modelos de datos (SQLModel).

Para cada entidad se separan 4 esquemas:
  - Base   : campos comunes + validaciones (Field).
  - Table  : la tabla real en SQLite (agrega id y relaciones).
  - Create : lo que el cliente ENVÍA al crear/actualizar (sin id).
  - Public : lo que la API DEVUELVE (con id).
"""
from sqlmodel import Field, Relationship, SQLModel


# ======================================================================
# TATUADOR
# ======================================================================
class TatuadorBase(SQLModel):
    nombre: str = Field(min_length=2, max_length=80)
    especialidad: str = Field(min_length=3, max_length=50)
    tarifa_hora: float = Field(gt=0)  # debe ser mayor a 0
    disponible: bool = Field(default=True)


class Tatuador(TatuadorBase, table=True):
    """Tabla 'tatuador'. Un tatuador tiene muchas citas (1:N)."""
    id: int | None = Field(default=None, primary_key=True)
    citas: list["Cita"] = Relationship(back_populates="tatuador")


class TatuadorCreate(TatuadorBase):
    pass


class TatuadorPublic(TatuadorBase):
    id: int


# ======================================================================
# CLIENTE
# ======================================================================
class ClienteBase(SQLModel):
    nombre: str = Field(min_length=2, max_length=80)
    telefono: str = Field(min_length=7, max_length=20)
    correo: str = Field(min_length=5, max_length=100)
    mayor_edad: bool = Field(default=True)


class Cliente(ClienteBase, table=True):
    """Tabla 'cliente'. Un cliente tiene muchas citas (1:N)."""
    id: int | None = Field(default=None, primary_key=True)
    citas: list["Cita"] = Relationship(back_populates="cliente")


class ClienteCreate(ClienteBase):
    pass


class ClientePublic(ClienteBase):
    id: int


# ======================================================================
# CITA
# ======================================================================
class CitaBase(SQLModel):
    fecha: str = Field(min_length=8, max_length=20)
    zona_cuerpo: str = Field(min_length=2, max_length=50)
    tamano_cm: int = Field(ge=1)  # mayor o igual a 1
    estado: str = Field(min_length=4, max_length=20)  # reservada, completada, cancelada
    tatuador_id: int
    cliente_id: int


class Cita(CitaBase, table=True):
    """Tabla 'cita'. Tiene dos llaves foráneas: hacia tatuador y hacia cliente."""
    id: int | None = Field(default=None, primary_key=True)
    # Se redefinen las dos columnas para marcarlas como llaves foráneas
    tatuador_id: int = Field(foreign_key="tatuador.id")
    cliente_id: int = Field(foreign_key="cliente.id")

    tatuador: Tatuador | None = Relationship(back_populates="citas")
    cliente: Cliente | None = Relationship(back_populates="citas")


class CitaCreate(CitaBase):
    pass


class CitaPublic(CitaBase):
    id: int
