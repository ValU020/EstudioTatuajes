"""Endpoints de Clientes: CRUD con validación de mayoría de edad."""
from fastapi import APIRouter, HTTPException, status
from sqlmodel import select

from app.database import SessionDep
from app.models import Cita, Cliente, ClienteCreate, ClientePublic

router = APIRouter(prefix="/clientes", tags=["Clientes"])


def _obtener_o_404(session: SessionDep, cliente_id: int) -> Cliente:
    """Busca un cliente; si no existe lanza 404."""
    cliente = session.get(Cliente, cliente_id)
    if not cliente:
        raise HTTPException(status_code=404, detail="Cliente no encontrado")
    return cliente


def _validar_mayoria_edad(datos: ClienteCreate) -> None:
    """Regla de negocio: solo se registran clientes mayores de edad (422)."""
    if not datos.mayor_edad:
        raise HTTPException(
            status_code=422,
            detail="El cliente debe ser mayor de edad para registrarse",
        )


@router.get("", response_model=list[ClientePublic])
def listar_clientes(session: SessionDep):
    """Lista todos los clientes."""
    return session.exec(select(Cliente)).all()


@router.get("/{cliente_id}", response_model=ClientePublic)
def obtener_cliente(cliente_id: int, session: SessionDep):
    """Devuelve un cliente por su id (404 si no existe)."""
    return _obtener_o_404(session, cliente_id)


@router.post("", response_model=ClientePublic, status_code=status.HTTP_201_CREATED)
def crear_cliente(datos: ClienteCreate, session: SessionDep):
    """Crea un cliente (201). Rechaza menores de edad (422)."""
    _validar_mayoria_edad(datos)
    cliente = Cliente.model_validate(datos)
    session.add(cliente)
    session.commit()
    session.refresh(cliente)
    return cliente


@router.put("/{cliente_id}", response_model=ClientePublic)
def actualizar_cliente(cliente_id: int, datos: ClienteCreate, session: SessionDep):
    """Reemplaza los datos de un cliente existente."""
    cliente = _obtener_o_404(session, cliente_id)
    _validar_mayoria_edad(datos)
    cliente.sqlmodel_update(datos.model_dump())
    session.add(cliente)
    session.commit()
    session.refresh(cliente)
    return cliente


@router.delete("/{cliente_id}", status_code=status.HTTP_204_NO_CONTENT)
def eliminar_cliente(cliente_id: int, session: SessionDep):
    """Elimina un cliente. Si tiene citas asociadas responde 409 (conflicto)."""
    cliente = _obtener_o_404(session, cliente_id)
    if session.exec(select(Cita).where(Cita.cliente_id == cliente_id)).first():
        raise HTTPException(
            status_code=409,
            detail="No se puede eliminar: el cliente tiene citas asociadas",
        )
    session.delete(cliente)
    session.commit()
