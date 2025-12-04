import os
from datetime import datetime
from typing import List

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field, validator
from motor.motor_asyncio import AsyncIOMotorClient
from bson import ObjectId


class ProjectIn(BaseModel):
    clientId: str | None = None
    title: str
    client: str
    date: str
    location: str
    description: str
    photos: List[str] = Field(default_factory=list)
    tags: List[str] = Field(default_factory=list)

    @validator("date")
    def validate_date_iso(cls, v: str) -> str:
        try:
            datetime.fromisoformat(v.replace("Z", "+00:00"))
        except Exception:
            raise ValueError("date must be ISO 8601 string")
        return v


class ProjectOut(ProjectIn):
    id: str


app = FastAPI()

MONGODB_URI = os.getenv("MONGODB_URI", "mongodb://localhost:27017")

client = AsyncIOMotorClient(MONGODB_URI, serverSelectionTimeoutMS=5000)
db = client[os.getenv("MONGODB_DB", "lumina")]
projects = db["proyectos"]
users = db[os.getenv("MONGODB_USERS_COLLECTION", "users")]
clients = db[os.getenv("MONGODB_CLIENTS_COLLECTION", "clients")]

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.on_event("startup")
async def migrate_projects_collection():
    try:
        names = await db.list_collection_names()
        if "projects" in names and "proyectos" in names:
            src = db["projects"]
            dst = db["proyectos"]
            async for doc in src.find({}):
                await dst.update_one({"_id": doc["_id"]}, {"$set": doc}, upsert=True)
            await src.drop()
        try:
            await projects.drop_index("title_1_date_1_clientId_1")
        except Exception:
            pass
        await projects.create_index([("title", 1), ("date", 1), ("clientId", 1)], unique=False)
    except Exception:
        pass


def serialize_project(doc: dict) -> ProjectOut:
    return ProjectOut(
        id=str(doc.get("_id")),
        client=doc.get("client", ""),
        title=doc.get("title", ""),
        date=doc.get("date", ""),
        location=doc.get("location", ""),
        description=doc.get("description", ""),
        photos=doc.get("photos", []) or [],
        tags=doc.get("tags", []) or [],
    )


class UserIn(BaseModel):
    nombre: str
    especialidad: str | None = None
    bio: str | None = None


class UserOut(UserIn):
    id: str


def serialize_user(doc: dict) -> UserOut:
    return UserOut(
        id=str(doc.get("_id")),
        nombre=doc.get("nombre", ""),
        especialidad=doc.get("especialidad"),
        bio=doc.get("bio"),
    )


@app.get("/projects", response_model=List[ProjectOut])
async def get_projects():
    cursor = projects.find({})
    result: List[ProjectOut] = []
    async for doc in cursor:
        result.append(serialize_project(doc))
    return result


@app.post("/projects", response_model=ProjectOut, status_code=201)
async def create_project(payload: ProjectIn):
    doc = payload.dict()
    res = await projects.insert_one(doc)
    return ProjectOut(id=str(res.inserted_id), **doc)


@app.get("/projects/{id}", response_model=ProjectOut)
async def get_project(id: str):
    try:
        oid = ObjectId(id)
    except Exception:
        raise HTTPException(status_code=400, detail="invalid id")
    doc = await projects.find_one({"_id": oid})
    if not doc:
        raise HTTPException(status_code=404, detail="not found")
    return serialize_project(doc)


@app.put("/projects/{id}", response_model=ProjectOut)
async def update_project(id: str, payload: ProjectIn):
    doc = payload.dict()
    try:
        oid = ObjectId(id)
    except Exception:
        raise HTTPException(status_code=400, detail="invalid id")
    await projects.update_one({"_id": oid}, {"$set": doc}, upsert=False)
    updated = await projects.find_one({"_id": oid})
    if not updated:
        raise HTTPException(status_code=404, detail="not found")
    return serialize_project(updated)


@app.delete("/projects/{id}")
async def delete_project(id: str):
    try:
        oid = ObjectId(id)
    except Exception:
        raise HTTPException(status_code=400, detail="invalid id")
    res = await projects.delete_one({"_id": oid})
    if res.deleted_count == 0:
        raise HTTPException(status_code=404, detail="not found")
    return {"deleted": True}


@app.get("/health")
async def health():
    try:
        await client.admin.command("ping")
        count = await projects.count_documents({})
        return {"mongo": "ok", "proyectos_count": count}
    except Exception as e:
        return {"mongo": "down", "proyectos_count": None, "error": str(e)}




class ClientIn(BaseModel):
    nombre: str
    telefono: str | None = None
    correo: str | None = None
    fotoUri: str | None = None


class ClientOut(ClientIn):
    id: str


def serialize_client(doc: dict) -> ClientOut:
    return ClientOut(
        id=str(doc.get("_id")),
        nombre=doc.get("nombre", ""),
        telefono=doc.get("telefono"),
        correo=doc.get("correo"),
        fotoUri=doc.get("fotoUri"),
    )


@app.get("/clients", response_model=List[ClientOut])
async def get_clients():
    cursor = clients.find({})
    result: List[ClientOut] = []
    async for doc in cursor:
        result.append(serialize_client(doc))
    return result


@app.post("/clients", response_model=ClientOut, status_code=201)
async def create_client(payload: ClientIn):
    doc = payload.dict()
    res = await clients.insert_one(doc)
    return ClientOut(id=str(res.inserted_id), **doc)


@app.get("/clients/{id}", response_model=ClientOut)
async def get_client(id: str):
    try:
        oid = ObjectId(id)
    except Exception:
        raise HTTPException(status_code=400, detail="invalid id")
    doc = await clients.find_one({"_id": oid})
    if not doc:
        raise HTTPException(status_code=404, detail="not found")
    return serialize_client(doc)


@app.put("/clients/{id}", response_model=ClientOut)
async def update_client(id: str, payload: ClientIn):
    try:
        oid = ObjectId(id)
    except Exception:
        raise HTTPException(status_code=400, detail="invalid id")
    doc = payload.dict()
    await clients.update_one({"_id": oid}, {"$set": doc}, upsert=False)
    updated = await clients.find_one({"_id": oid})
    if not updated:
        raise HTTPException(status_code=404, detail="not found")
    return serialize_client(updated)


@app.delete("/clients/{id}")
async def delete_client(id: str):
    try:
        oid = ObjectId(id)
    except Exception:
        raise HTTPException(status_code=400, detail="invalid id")
    res = await clients.delete_one({"_id": oid})
    if res.deleted_count == 0:
        raise HTTPException(status_code=404, detail="not found")
    return {"deleted": True}


@app.get("/users", response_model=List[UserOut])
async def get_users():
    cursor = users.find({})
    result: List[UserOut] = []
    async for doc in cursor:
        result.append(serialize_user(doc))
    return result


@app.post("/users", response_model=UserOut, status_code=201)
async def create_user(payload: UserIn):
    doc = payload.dict()
    res = await users.insert_one(doc)
    return UserOut(id=str(res.inserted_id), **doc)


@app.get("/users/{id}", response_model=UserOut)
async def get_user(id: str):
    try:
        oid = ObjectId(id)
    except Exception:
        raise HTTPException(status_code=400, detail="invalid id")
    doc = await users.find_one({"_id": oid})
    if not doc:
        raise HTTPException(status_code=404, detail="not found")
    return serialize_user(doc)


@app.put("/users/{id}", response_model=UserOut)
async def update_user(id: str, payload: UserIn):
    try:
        oid = ObjectId(id)
    except Exception:
        raise HTTPException(status_code=400, detail="invalid id")
    doc = payload.dict()
    await users.update_one({"_id": oid}, {"$set": doc}, upsert=False)
    updated = await users.find_one({"_id": oid})
    if not updated:
        raise HTTPException(status_code=404, detail="not found")
    return serialize_user(updated)


@app.delete("/users/{id}")
async def delete_user(id: str):
    try:
        oid = ObjectId(id)
    except Exception:
        raise HTTPException(status_code=400, detail="invalid id")
    res = await users.delete_one({"_id": oid})
    if res.deleted_count == 0:
        raise HTTPException(status_code=404, detail="not found")
    return {"deleted": True}

