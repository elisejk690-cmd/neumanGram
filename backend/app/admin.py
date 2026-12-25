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
