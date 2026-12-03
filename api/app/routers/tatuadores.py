"""Endpoints de Tatuadores: CRUD + disponibilidad por horario + citas del tatuador."""
from typing import Optional

from fastapi import APIRouter, HTTPException, status
from sqlmodel import col, select

from app.database import SessionDep
from app.models import (
    Cita,
    CitaPublic,
    Tatuador,
    TatuadorCreate,
    TatuadorPublic,
    normalizar_hora,
    validar_formato_fecha,
)
from app.routers.citas import condicion_conflicto

router = APIRouter(prefix="/tatuadores", tags=["Tatuadores"])


def _obtener_o_404(session: SessionDep, tatuador_id: int) -> Tatuador:
    """Busca un tatuador; si no existe lanza 404."""
    tatuador = session.get(Tatuador, tatuador_id)
    if not tatuador:
        raise HTTPException(status_code=404, detail="Tatuador no encontrado")
    return tatuador


@router.get("", response_model=list[TatuadorPublic])
def listar_tatuadores(session: SessionDep):
    """Lista todos los tatuadores."""
    return session.exec(select(Tatuador)).all()


# GET /tatuadores/disponibles?fecha=YYYY-MM-DD&hora=HH:MM  -> ENDPOINT CON FILTRO
# IMPORTANTE: va ANTES de "/{tatuador_id}"; si no, FastAPI intentaría leer "disponibles" como un id.
@router.get("/disponibles", response_model=list[TatuadorPublic])
def tatuadores_disponibles(session: SessionDep, fecha: str, hora: Optional[str] = None):
    """
    Tatuadores SIN cita en esa fecha y hora (ni una cita de todo el día en esa fecha).
    Si se omite la hora (o se envía 'N/A') se busca quién está libre TODO ese día.
    """
    try:
        validar_formato_fecha(fecha)
        hora_normalizada = normalizar_hora(hora)
    except ValueError as error:
        raise HTTPException(status_code=422, detail=str(error))

    ocupados = select(Cita.tatuador_id).where(condicion_conflicto(fecha, hora_normalizada))
    return session.exec(
        select(Tatuador).where(col(Tatuador.id).not_in(ocupados))
    ).all()


# GET /tatuadores/{id}
@router.get("/{tatuador_id}", response_model=TatuadorPublic)
def obtener_tatuador(tatuador_id: int, session: SessionDep):
    """Devuelve un tatuador por su id (404 si no existe)."""
    return _obtener_o_404(session, tatuador_id)


# GET /tatuadores/{id}/citas  -> ENDPOINT DE RELACIÓN
@router.get("/{tatuador_id}/citas", response_model=list[CitaPublic])
def citas_del_tatuador(tatuador_id: int, session: SessionDep):
    """Devuelve todas las citas agendadas para un tatuador (con su estado calculado)."""
    _obtener_o_404(session, tatuador_id)
    citas = session.exec(select(Cita).where(Cita.tatuador_id == tatuador_id)).all()
    return [CitaPublic.desde_cita(c) for c in citas]


# POST /tatuadores
@router.post("", response_model=TatuadorPublic, status_code=status.HTTP_201_CREATED)
def crear_tatuador(datos: TatuadorCreate, session: SessionDep):
    """Crea un tatuador nuevo (201). Los datos se validan automáticamente (422)."""
    tatuador = Tatuador.model_validate(datos)
    session.add(tatuador)
    session.commit()
    session.refresh(tatuador)
    return tatuador


# PUT /tatuadores/{id}
@router.put("/{tatuador_id}", response_model=TatuadorPublic)
def actualizar_tatuador(tatuador_id: int, datos: TatuadorCreate, session: SessionDep):
    """Reemplaza los datos de un tatuador existente."""
    tatuador = _obtener_o_404(session, tatuador_id)
    tatuador.sqlmodel_update(datos.model_dump())
    session.add(tatuador)
    session.commit()
    session.refresh(tatuador)
    return tatuador


# DELETE /tatuadores/{id}
@router.delete("/{tatuador_id}", status_code=status.HTTP_204_NO_CONTENT)
def eliminar_tatuador(tatuador_id: int, session: SessionDep):
    """Elimina un tatuador. Si tiene citas asociadas responde 409 (conflicto)."""
    tatuador = _obtener_o_404(session, tatuador_id)
    if session.exec(select(Cita).where(Cita.tatuador_id == tatuador_id)).first():
        raise HTTPException(
            status_code=409,
            detail="No se puede eliminar: el tatuador tiene citas asociadas",
        )
    session.delete(tatuador)
    session.commit()
