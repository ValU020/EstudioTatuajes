"""
Configuración de la base de datos SQLite.

Aquí se crea el "motor" (engine) que se conecta al archivo tatuajes.db y la
función que entrega una sesión de base de datos a cada petición HTTP.
"""
from collections.abc import Generator
from typing import Annotated

from fastapi import Depends
from sqlmodel import Session, SQLModel, create_engine

# Ruta del archivo SQLite (se crea solo la primera vez que arranca la API)
DATABASE_URL = "sqlite:///./tatuajes.db"

# check_same_thread=False es necesario en SQLite porque FastAPI atiende
# las peticiones desde varios hilos.
engine = create_engine(DATABASE_URL, connect_args={"check_same_thread": False})


def crear_tablas() -> None:
    """Crea las tablas (tatuador, cliente, cita) si todavía no existen."""
    # Se importa aquí para que SQLModel "conozca" los modelos antes de crear tablas
    from app import models  # noqa: F401

    SQLModel.metadata.create_all(engine)


def get_session() -> Generator[Session, None, None]:
    """Abre una sesión por petición y la cierra automáticamente al terminar."""
    with Session(engine) as session:
        yield session


# Atajo para inyectar la sesión en los endpoints:  def endpoint(session: SessionDep)
SessionDep = Annotated[Session, Depends(get_session)]
