"""Endpoints de Tatuadores: CRUD + filtro por disponibilidad + citas del tatuador."""
from fastapi import APIRouter, HTTPException, status
from sqlmodel import select

from app.database import SessionDep
from app.models import Cita, CitaPublic, Tatuador, TatuadorCreate, TatuadorPublic

router = APIRouter(prefix="/tatuadores", tags=["Tatuadores"])


def _obtener_o_404(session: SessionDep, tatuador_id: int) -> Tatuador:
    """Busca un tatuador; si no existe lanza 404."""
    tatuador = session.get(Tatuador, tatuador_id)
    if not tatuador:
        raise HTTPException(status_code=404, detail="Tatuador no encontrado")
    return tatuador


# GET /tatuadores  (y opcionalmente /tatuadores?disponible=true)  -> ENDPOINT CON FILTRO
@router.get("", response_model=list[TatuadorPublic])
def listar_tatuadores(session: SessionDep, disponible: bool | None = None):
    """Lista los tatuadores. Con ?disponible=true/false filtra por disponibilidad."""
    consulta = select(Tatuador)
    if disponible is not None:
        consulta = consulta.where(Tatuador.disponible == disponible)
    return session.exec(consulta).all()


# GET /tatuadores/{id}
@router.get("/{tatuador_id}", response_model=TatuadorPublic)
def obtener_tatuador(tatuador_id: int, session: SessionDep):
    """Devuelve un tatuador por su id (404 si no existe)."""
    return _obtener_o_404(session, tatuador_id)


# GET /tatuadores/{id}/citas  -> ENDPOINT DE RELACIÓN
@router.get("/{tatuador_id}/citas", response_model=list[CitaPublic])
def citas_del_tatuador(tatuador_id: int, session: SessionDep):
    """Devuelve todas las citas agendadas para un tatuador."""
    _obtener_o_404(session, tatuador_id)
    return session.exec(select(Cita).where(Cita.tatuador_id == tatuador_id)).all()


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
