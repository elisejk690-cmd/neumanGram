from fastapi import APIRouter, HTTPException
from app.database import get_db

router = APIRouter(prefix="/profile", tags=["profiles"])


@router.get("/{username}/stats")
def get_public_profile_stats(username: str):
    normalized = username.strip().lstrip("@")
    if not normalized or len(normalized) > 32:
        raise HTTPException(status_code=422, detail="Invalid username")
    with get_db() as db:
        user = db.execute(
            "SELECT id, telegram_id, username FROM users WHERE lower(username) = lower(?)",
            (normalized,),
        ).fetchone()
        if user is None:
            raise HTTPException(status_code=404, detail="Profile not found")
        row = db.execute(
            "SELECT count FROM subscriber_counts WHERE user_id = ?", (user["id"],)
        ).fetchone()
    return {
        "telegram_id": user["telegram_id"],
        "username": user["username"],
        "subscriber_count": row["count"] if row else 0,
        "subscriber_count_source": "neumanGram",
        "is_telegram_subscriber_count": False,
    }
