import hmac
import os
from typing import Optional
from fastapi import APIRouter, Depends, Header, HTTPException
from pydantic import BaseModel, Field
from app.database import get_db

router = APIRouter(prefix="/admin", tags=["admin"])

def require_admin(authorization: Optional[str] = Header(default=None)):
    expected = os.environ.get("NEUMANGRAM_ADMIN_TOKEN", "")
    if len(expected) < 32:
        raise HTTPException(status_code=503, detail="Admin API is not configured")
    supplied = authorization or ""
    if not supplied.startswith("Bearer ") or not hmac.compare_digest(supplied[7:], expected):
        raise HTTPException(status_code=401, detail="Unauthorized")
    return True

class StarAdjustment(BaseModel):
    amount: int = Field(..., ge=-1000000, le=1000000)
    reason: str = Field(..., min_length=3, max_length=200)

@router.get("/stars/{telegram_id}", dependencies=[Depends(require_admin)])
def get_star_balance(telegram_id: int):
    with get_db() as db:
        user = db.execute("SELECT id, username FROM users WHERE telegram_id = ?", (telegram_id,)).fetchone()
        if user is None:
            raise HTTPException(status_code=404, detail="User not found")
        row = db.execute("SELECT balance FROM star_balances WHERE user_id = ?", (user["id"],)).fetchone()
        return {"telegram_id": telegram_id, "username": user["username"], "balance": row["balance"] if row else 0}

@router.post("/stars/{telegram_id}", dependencies=[Depends(require_admin)])
def adjust_star_balance(telegram_id: int, adjustment: StarAdjustment):
    if adjustment.amount == 0:
        raise HTTPException(status_code=422, detail="Amount must not be zero")
    admin_id = int(os.environ.get("NEUMANGRAM_ADMIN_TELEGRAM_ID", "0"))
    if admin_id <= 0:
        raise HTTPException(status_code=503, detail="Admin identity is not configured")
    with get_db() as db:
        user = db.execute("SELECT id FROM users WHERE telegram_id = ?", (telegram_id,)).fetchone()
        if user is None:
            raise HTTPException(status_code=404, detail="User not found")
        db.execute("INSERT OR IGNORE INTO star_balances(user_id, balance) VALUES (?, 0)", (user["id"],))
        cursor = db.execute("UPDATE star_balances SET balance = balance + ? WHERE user_id = ? AND balance + ? >= 0",
                            (adjustment.amount, user["id"], adjustment.amount))
        if cursor.rowcount != 1:
            raise HTTPException(status_code=409, detail="Insufficient balance for this deduction")
        reason = adjustment.reason.strip()
        db.execute("INSERT INTO star_transactions(user_id, admin_telegram_id, amount, reason) VALUES (?, ?, ?, ?)",
                   (user["id"], admin_id, adjustment.amount, reason))
        db.execute("INSERT INTO admin_actions(admin_telegram_id, action, target_telegram_id, details) VALUES (?, ?, ?, ?)",
                   (admin_id, "adjust_local_stars", telegram_id, f"amount={adjustment.amount}; reason={reason}"))
        balance = db.execute("SELECT balance FROM star_balances WHERE user_id = ?", (user["id"],)).fetchone()["balance"]
    return {"status": "ok", "telegram_id": telegram_id, "balance": balance, "adjustment": adjustment.amount,
            "currency": "neumanGram local Stars"}

@router.get("/stars/{telegram_id}/history", dependencies=[Depends(require_admin)])
def get_star_history(telegram_id: int, limit: int = 50):
    limit = max(1, min(limit, 100))
    with get_db() as db:
        user = db.execute("SELECT id FROM users WHERE telegram_id = ?", (telegram_id,)).fetchone()
        if user is None:
            raise HTTPException(status_code=404, detail="User not found")
        rows = db.execute("SELECT amount, admin_telegram_id, reason, created_at FROM star_transactions WHERE user_id = ? ORDER BY id DESC LIMIT ?",
                          (user["id"], limit)).fetchall()
    return {"telegram_id": telegram_id, "transactions": [dict(row) for row in rows]}


class UserSync(BaseModel):
    telegram_id: int = Field(..., gt=0)
    username: str = Field(..., min_length=5, max_length=32)

@router.post("/users/sync", dependencies=[Depends(require_admin)])
def sync_admin_user(user_data: UserSync):
    import re
    normalized = user_data.username.strip().lstrip("@")
    if not re.fullmatch(r"[A-Za-z0-9_]{5,32}", normalized):
        raise HTTPException(status_code=422, detail="Invalid Telegram username")
    admin_id = int(os.environ.get("NEUMANGRAM_ADMIN_TELEGRAM_ID", "0"))
    if admin_id <= 0:
        raise HTTPException(status_code=503, detail="Admin identity is not configured")
    with get_db() as db:
        existing = db.execute("SELECT id, telegram_id FROM users WHERE lower(username) = lower(?) OR telegram_id = ?",
                              (normalized, user_data.telegram_id)).fetchone()
        if existing and existing["telegram_id"] != user_data.telegram_id:
            raise HTTPException(status_code=409, detail="Username or Telegram ID is already linked to another account")
        db.execute("INSERT INTO users(telegram_id, username) VALUES (?, ?) "
                   "ON CONFLICT(telegram_id) DO UPDATE SET username = excluded.username",
                   (user_data.telegram_id, normalized))
        db.execute("INSERT INTO admin_actions(admin_telegram_id, action, target_telegram_id, details) "
                   "VALUES (?, ?, ?, ?)", (admin_id, "sync_telegram_user", user_data.telegram_id,
                   "username=" + normalized))
    return {"status": "ok", "telegram_id": user_data.telegram_id, "username": normalized}

class BadgeChange(BaseModel):
    badge_type: str = Field(..., pattern="^(verified|support|developer|plus)$")
    description: str = Field(default="", max_length=160)


def resolve_admin_user(db, username: str):
    import re
    normalized = username.strip().lstrip("@")
    if not re.fullmatch(r"[A-Za-z0-9_]{5,32}", normalized):
        raise HTTPException(status_code=422, detail="Invalid Telegram username")
    user = db.execute(
        "SELECT id, telegram_id, username FROM users WHERE lower(username) = lower(?)",
        (normalized,),
    ).fetchone()
    if user is None:
        raise HTTPException(status_code=404, detail="User not found in neumanGram database")
    return user


@router.get("/users/search", dependencies=[Depends(require_admin)])
def search_admin_users(username: str):
    with get_db() as db:
        user = resolve_admin_user(db, username)
        badges = db.execute(
            "SELECT badge_type, description, granted_at FROM user_badges "
            "WHERE user_id = ? AND revoked_at IS NULL ORDER BY id DESC",
            (user["id"],),
        ).fetchall()
        count_row = db.execute(
            "SELECT count FROM subscriber_counts WHERE user_id = ?", (user["id"],)
        ).fetchone()
    return {"telegram_id": user["telegram_id"], "username": user["username"],
            "subscriber_count": count_row["count"] if count_row else 0,
            "badges": [dict(row) for row in badges]}


@router.post("/badges/{username}", dependencies=[Depends(require_admin)])
def grant_admin_badge(username: str, change: BadgeChange):
    admin_id = int(os.environ.get("NEUMANGRAM_ADMIN_TELEGRAM_ID", "0"))
    if admin_id <= 0:
        raise HTTPException(status_code=503, detail="Admin identity is not configured")
    with get_db() as db:
        user = resolve_admin_user(db, username)
        existing = db.execute(
            "SELECT id FROM user_badges WHERE user_id = ? AND badge_type = ? AND revoked_at IS NULL",
            (user["id"], change.badge_type),
        ).fetchone()
        if existing:
            raise HTTPException(status_code=409, detail="Badge already assigned")
        db.execute(
            "INSERT INTO user_badges(user_id, badge_type, description, granted_by) VALUES (?, ?, ?, ?)",
            (user["id"], change.badge_type, change.description.strip(), admin_id),
        )
        db.execute(
            "INSERT INTO admin_actions(admin_telegram_id, action, target_telegram_id, details) VALUES (?, ?, ?, ?)",
            (admin_id, "grant_badge", user["telegram_id"],
             f"badge={change.badge_type}; description={change.description.strip()}"),
        )
    return {"status": "ok", "username": user["username"], "badge": change.badge_type}


@router.delete("/badges/{username}/{badge_type}", dependencies=[Depends(require_admin)])
def revoke_admin_badge(username: str, badge_type: str):
    if badge_type not in {"verified", "support", "developer", "plus"}:
        raise HTTPException(status_code=422, detail="Unsupported badge type")
    admin_id = int(os.environ.get("NEUMANGRAM_ADMIN_TELEGRAM_ID", "0"))
    if admin_id <= 0:
        raise HTTPException(status_code=503, detail="Admin identity is not configured")
    with get_db() as db:
        user = resolve_admin_user(db, username)
        cursor = db.execute(
            "UPDATE user_badges SET revoked_at = CURRENT_TIMESTAMP "
            "WHERE user_id = ? AND badge_type = ? AND revoked_at IS NULL",
            (user["id"], badge_type),
        )
        if cursor.rowcount != 1:
            raise HTTPException(status_code=404, detail="Active badge not found")
        db.execute(
            "INSERT INTO admin_actions(admin_telegram_id, action, target_telegram_id, details) VALUES (?, ?, ?, ?)",
            (admin_id, "revoke_badge", user["telegram_id"], f"badge={badge_type}"),
        )
    return {"status": "ok", "username": user["username"], "revoked": badge_type}


@router.get("/badges", dependencies=[Depends(require_admin)])
def list_admin_badges(limit: int = 100):
    limit = max(1, min(limit, 500))
    with get_db() as db:
        rows = db.execute(
            "SELECT u.telegram_id, u.username, b.badge_type, b.description, b.granted_by, b.granted_at "
            "FROM user_badges b JOIN users u ON u.id = b.user_id "
            "WHERE b.revoked_at IS NULL ORDER BY b.id DESC LIMIT ?", (limit,)
        ).fetchall()
    return {"badges": [dict(row) for row in rows]}


@router.get("/actions", dependencies=[Depends(require_admin)])
def list_admin_actions(limit: int = 100):
    limit = max(1, min(limit, 500))
    with get_db() as db:
        rows = db.execute(
            "SELECT admin_telegram_id, action, target_telegram_id, details, created_at "
            "FROM admin_actions ORDER BY id DESC LIMIT ?", (limit,)
        ).fetchall()
    return {"actions": [dict(row) for row in rows]}

class SubscriberAdjustment(BaseModel):
    amount: int = Field(..., ge=-1000000000, le=1000000000)
    reason: str = Field(..., min_length=3, max_length=200)


@router.get("/subscribers/{username}", dependencies=[Depends(require_admin)])
def get_subscriber_count(username: str):
    with get_db() as db:
        user = resolve_admin_user(db, username)
        row = db.execute(
            "SELECT count FROM subscriber_counts WHERE user_id = ?", (user["id"],)
        ).fetchone()
    return {"telegram_id": user["telegram_id"], "username": user["username"],
            "subscriber_count": row["count"] if row else 0,
            "source": "neumanGram_local", "is_telegram_count": False}


@router.post("/subscribers/{username}", dependencies=[Depends(require_admin)])
def adjust_subscriber_count(username: str, adjustment: SubscriberAdjustment):
    if adjustment.amount == 0:
        raise HTTPException(status_code=422, detail="Amount must not be zero")
    admin_id = int(os.environ.get("NEUMANGRAM_ADMIN_TELEGRAM_ID", "0"))
    if admin_id <= 0:
        raise HTTPException(status_code=503, detail="Admin identity is not configured")
    with get_db() as db:
        user = resolve_admin_user(db, username)
        db.execute(
            "INSERT OR IGNORE INTO subscriber_counts(user_id, count) VALUES (?, 0)",
            (user["id"],),
        )
        cursor = db.execute(
            "UPDATE subscriber_counts SET count = count + ?, updated_at = CURRENT_TIMESTAMP "
            "WHERE user_id = ? AND count + ? >= 0",
            (adjustment.amount, user["id"], adjustment.amount),
        )
        if cursor.rowcount != 1:
            raise HTTPException(status_code=409, detail="Subscriber count cannot be negative")
        reason = adjustment.reason.strip()
        db.execute(
            "INSERT INTO subscriber_transactions(user_id, admin_telegram_id, amount, reason) "
            "VALUES (?, ?, ?, ?)",
            (user["id"], admin_id, adjustment.amount, reason),
        )
        db.execute(
            "INSERT INTO admin_actions(admin_telegram_id, action, target_telegram_id, details) "
            "VALUES (?, ?, ?, ?)",
            (admin_id, "adjust_local_subscribers", user["telegram_id"],
             f"amount={adjustment.amount}; reason={reason}"),
        )
        count = db.execute(
            "SELECT count FROM subscriber_counts WHERE user_id = ?", (user["id"],)
        ).fetchone()["count"]
    return {"status": "ok", "telegram_id": user["telegram_id"],
            "username": user["username"], "subscriber_count": count,
            "adjustment": adjustment.amount, "source": "neumanGram_local",
            "is_telegram_count": False}


@router.get("/subscribers/{username}/history", dependencies=[Depends(require_admin)])
def subscriber_history(username: str, limit: int = 50):
    limit = max(1, min(limit, 100))
    with get_db() as db:
        user = resolve_admin_user(db, username)
        rows = db.execute(
            "SELECT amount, admin_telegram_id, reason, created_at "
            "FROM subscriber_transactions WHERE user_id = ? ORDER BY id DESC LIMIT ?",
            (user["id"], limit),
        ).fetchall()
    return {"telegram_id": user["telegram_id"], "username": user["username"],
            "transactions": [dict(row) for row in rows],
            "source": "neumanGram_local", "is_telegram_count": False}
