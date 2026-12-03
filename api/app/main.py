"""
Punto de entrada de la API.

Ejecutar desde la carpeta api/ con:   fastapi dev app/main.py
Documentación Swagger automática en:  http://127.0.0.1:8000/docs
"""
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.database import crear_tablas
from app.routers import citas, clientes, tatuadores


@asynccontextmanager
async def lifespan(app: FastAPI):
    """Se ejecuta al arrancar la API: crea las tablas si no existen."""
    crear_tablas()
    yield


app = FastAPI(
    title="API Estudio de Tatuajes",
    description="Gestión de tatuadores, clientes y citas.",
    version="1.0.0",
    lifespan=lifespan,
)

# Cada router agrupa los endpoints de una entidad
app.include_router(tatuadores.router)
app.include_router(clientes.router)
app.include_router(citas.router)


@app.get("/", tags=["Inicio"])
def inicio():
    """Endpoint de bienvenida para comprobar que la API está viva."""
    return {"mensaje": "API del Estudio de Tatuajes funcionando. Ver /docs"}
