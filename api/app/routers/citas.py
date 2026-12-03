"""Endpoints de Citas: CRUD validando existencia, fecha/hora y que el tatuador esté libre."""
from typing import Optional

from fastapi import APIRouter, HTTPException, status
from sqlmodel import and_, col, or_, select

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


def condicion_conflicto(fecha: str, hora: Optional[str]):
    """
    Condición SQL: citas que chocan con el bloque (fecha, hora).
      - Con hora: choca una cita a esa misma hora o una de todo el día en esa fecha.
      - Sin hora (todo el día): choca cualquier cita de esa fecha.
    También la usa GET /tatuadores/disponibles.
    """
    if hora is None:
        return Cita.fecha == fecha
    return and_(
        Cita.fecha == fecha,
        or_(col(Cita.todo_el_dia).is_(True), Cita.hora == hora),
    )


def _validar_disponibilidad(session: SessionDep, datos: CitaCreate,
                            excluir_cita_id: Optional[int] = None) -> None:
    """El tatuador no puede tener otra cita en ese horario (409)."""
    consulta = select(Cita).where(
        Cita.tatuador_id == datos.tatuador_id,
        condicion_conflicto(datos.fecha, datos.hora),
    )
    if excluir_cita_id is not None:  # al reagendar, la cita no choca consigo misma
        consulta = consulta.where(Cita.id != excluir_cita_id)
    if session.exec(consulta).first():
        raise HTTPException(
            status_code=409,
            detail="El tatuador ya tiene una cita en ese horario",
        )


@router.get("", response_model=list[CitaPublic])
def listar_citas(session: SessionDep):
    """Lista todas las citas (con el estado calculado: Pendiente o Completada)."""
    return [CitaPublic.desde_cita(c) for c in session.exec(select(Cita)).all()]


@router.get("/{cita_id}", response_model=CitaPublic)
def obtener_cita(cita_id: int, session: SessionDep):
    """Devuelve una cita por su id (404 si no existe)."""
    return CitaPublic.desde_cita(_obtener_o_404(session, cita_id))


@router.post("", response_model=CitaPublic, status_code=status.HTTP_201_CREATED)
def crear_cita(datos: CitaCreate, session: SessionDep):
    """
    Agenda una cita nueva (201). La fecha no puede ser pasada (422), el tatuador y el
    cliente deben existir (404) y el tatuador debe estar libre en ese horario (409).
    Sin hora (o 'N/A') la cita es de todo el día.
    """
    _validar_referencias(session, datos)
    _validar_disponibilidad(session, datos)
    cita = Cita(**datos.model_dump(), todo_el_dia=datos.hora is None)
    session.add(cita)
    session.commit()
    session.refresh(cita)
    return CitaPublic.desde_cita(cita)


@router.put("/{cita_id}", response_model=CitaPublic)
def actualizar_cita(cita_id: int, datos: CitaCreate, session: SessionDep):
    """Reagenda / modifica una cita existente (mismas validaciones que al crearla)."""
    cita = _obtener_o_404(session, cita_id)
    _validar_referencias(session, datos)
    _validar_disponibilidad(session, datos, excluir_cita_id=cita_id)
    cita.sqlmodel_update(datos.model_dump())
    cita.todo_el_dia = datos.hora is None
    session.add(cita)
    session.commit()
    session.refresh(cita)
    return CitaPublic.desde_cita(cita)


@router.delete("/{cita_id}", status_code=status.HTTP_204_NO_CONTENT)
def eliminar_cita(cita_id: int, session: SessionDep):
    """Cancela una cita: se borra de la base de datos y no vuelve a aparecer (204)."""
    cita = _obtener_o_404(session, cita_id)
    session.delete(cita)
    session.commit()
