"""Endpoints de Citas: CRUD validando que el tatuador y el cliente existan."""
from fastapi import APIRouter, HTTPException, status
from sqlmodel import select

from app.database import SessionDep
from app.models import Cita, CitaCreate, CitaPublic, Cliente, Tatuador

router = APIRouter(prefix="/citas", tags=["Citas"])


def _obtener_o_404(session: SessionDep, cita_id: int) -> Cita:
    """Busca una cita; si no existe lanza 404."""
    cita = session.get(Cita, cita_id)
    if not cita:
        raise HTTPException(status_code=404, detail="Cita no encontrada")
    return cita


def _validar_referencias(session: SessionDep, datos: CitaCreate) -> None:
    """No se pueden agendar citas con tatuadores o clientes inexistentes (404)."""
    if not session.get(Tatuador, datos.tatuador_id):
        raise HTTPException(status_code=404, detail="El tatuador indicado no existe")
    if not session.get(Cliente, datos.cliente_id):
        raise HTTPException(status_code=404, detail="El cliente indicado no existe")


@router.get("", response_model=list[CitaPublic])
def listar_citas(session: SessionDep):
    """Lista todas las citas."""
    return session.exec(select(Cita)).all()


@router.get("/{cita_id}", response_model=CitaPublic)
def obtener_cita(cita_id: int, session: SessionDep):
    """Devuelve una cita por su id (404 si no existe)."""
    return _obtener_o_404(session, cita_id)


@router.post("", response_model=CitaPublic, status_code=status.HTTP_201_CREATED)
def crear_cita(datos: CitaCreate, session: SessionDep):
    """Agenda una cita nueva (201) si el tatuador y el cliente existen."""
    _validar_referencias(session, datos)
    cita = Cita.model_validate(datos)
    session.add(cita)
    session.commit()
    session.refresh(cita)
    return cita


@router.put("/{cita_id}", response_model=CitaPublic)
def actualizar_cita(cita_id: int, datos: CitaCreate, session: SessionDep):
    """Reemplaza los datos de una cita existente."""
    cita = _obtener_o_404(session, cita_id)
    _validar_referencias(session, datos)
    cita.sqlmodel_update(datos.model_dump())
    session.add(cita)
    session.commit()
    session.refresh(cita)
    return cita


@router.delete("/{cita_id}", status_code=status.HTTP_204_NO_CONTENT)
def eliminar_cita(cita_id: int, session: SessionDep):
    """Elimina una cita (204)."""
    cita = _obtener_o_404(session, cita_id)
    session.delete(cita)
    session.commit()
