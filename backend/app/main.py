from contextlib import asynccontextmanager
from fastapi import FastAPI
from app.database import init_db
from app.admin import router as admin_router
from app.gifts import router as gifts_router
from app.wallet_admin import router as wallet_admin_router
from app.profile import router as profile_router

@asynccontextmanager
async def lifespan(app: FastAPI):
    init_db()
    yield

app = FastAPI(title="neumanGram API", version="1.0.0", docs_url=None, redoc_url=None, lifespan=lifespan)
app.include_router(admin_router)
app.include_router(gifts_router)
app.include_router(wallet_admin_router)
app.include_router(profile_router)

@app.get("/health")
def health():
    return {"status": "ok", "service": "neumanGram", "database": "connected", "version": "1.0.0"}
