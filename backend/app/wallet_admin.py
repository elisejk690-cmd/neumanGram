import hmac
import os
import re
import uuid
from typing import Optional

from fastapi import APIRouter, Depends, Header, HTTPException
from pydantic import BaseModel, Field

from app.database import get_db

router = APIRouter(prefix="/admin/wallet", tags=["admin-wallet"])


def require_admin(authorization: Optional[str] = Header(default=None)):
    expected = os.environ.get("NEUMANGRAM_ADMIN_TOKEN", "")
    if len(expected) < 32:
        raise HTTPException(status_code=503, detail="Admin API is not configured")
    supplied = authorization or ""
    if not supplied.startswith("Bearer ") or not hmac.compare_digest(supplied[7:], expected):
        raise HTTPException(status_code=401, detail="Unauthorized")
    return True


class WalletAdjustment(BaseModel):
    amount: int = Field(..., ge=-1000000000, le=1000000000)
    reason: str = Field(..., min_length=3, max_length=200)
    operation_id: str = Field(..., min_length=36, max_length=36)


def resolve_user(db, username: str):
    normalized = username.strip().lstrip("@")
    if not re.fullmatch(r"[A-Za-z0-9_]{5,32}", normalized):
        raise HTTPException(status_code=422, detail="Invalid Telegram username")
    user = db.execute(
        "SELECT id, telegram_id, username FROM users WHERE lower(username) = lower(?)",
        (normalized,),
    ).fetchone()
    if user is None:
        raise HTTPException(status_code=404, detail="User not found")
    return user


@router.get("/{username}", dependencies=[Depends(require_admin)])
def get_wallet(username: str):
    with get_db() as db:
        user = resolve_user(db, username)
        row = db.execute(
            "SELECT balance FROM ngram_wallets WHERE user_id = ?", (user["id"],)
        ).fetchone()
        return {
            "telegram_id": user["telegram_id"],
            "username": user["username"],
            "balance": row["balance"] if row else 0,
            "currency": "nGram",
            "is_real_money": False,
        }


@router.post("/{username}/adjust", dependencies=[Depends(require_admin)])
def adjust_wallet(username: str, adjustment: WalletAdjustment):
    if adjustment.amount == 0:
        raise HTTPException(status_code=422, detail="Amount must not be zero")
    try:
        operation_id = str(uuid.UUID(adjustment.operation_id))
    except ValueError:
        raise HTTPException(status_code=422, detail="operation_id must be a UUID")
    admin_id = int(os.environ.get("NEUMANGRAM_ADMIN_TELEGRAM_ID", "0"))
    if admin_id <= 0:
        raise HTTPException(status_code=503, detail="Admin identity is not configured")

    with get_db() as db:
        user = resolve_user(db, username)
        if db.execute(
            "SELECT 1 FROM ngram_wallet_transactions WHERE operation_id = ?",
            (operation_id,),
        ).fetchone():
            raise HTTPException(status_code=409, detail="This operation was already applied")
        db.execute(
            "INSERT OR IGNORE INTO ngram_wallets(user_id, balance) VALUES (?, 0)",
            (user["id"],),
        )
        cursor = db.execute(
            "UPDATE ngram_wallets SET balance = balance + ? "
            "WHERE user_id = ? AND balance + ? >= 0",
            (adjustment.amount, user["id"], adjustment.amount),
        )
        if cursor.rowcount != 1:
            raise HTTPException(status_code=409, detail="Insufficient nGram balance")
        reason = adjustment.reason.strip()
        db.execute(
            "INSERT INTO ngram_wallet_transactions "
            "(operation_id, user_id, admin_telegram_id, amount, reason) "
            "VALUES (?, ?, ?, ?, ?)",
            (operation_id, user["id"], admin_id, adjustment.amount, reason),
        )
        db.execute(
            "INSERT INTO admin_actions "
            "(admin_telegram_id, action, target_telegram_id, details) VALUES (?, ?, ?, ?)",
            (admin_id, "adjust_ngram_wallet", user["telegram_id"],
             f"operation_id={operation_id}; amount={adjustment.amount}; reason={reason}"),
        )
        balance = db.execute(
            "SELECT balance FROM ngram_wallets WHERE user_id = ?", (user["id"],)
        ).fetchone()["balance"]

    return {
        "status": "ok",
        "telegram_id": user["telegram_id"],
        "username": user["username"],
        "balance": balance,
        "adjustment": adjustment.amount,
        "currency": "nGram",
        "is_real_money": False,
    }


@router.get("/{username}/history", dependencies=[Depends(require_admin)])
def wallet_history(username: str, limit: int = 50):
    limit = max(1, min(limit, 100))
    with get_db() as db:
        user = resolve_user(db, username)
        rows = db.execute(
            "SELECT amount, admin_telegram_id, reason, created_at, operation_id "
            "FROM ngram_wallet_transactions WHERE user_id = ? ORDER BY id DESC LIMIT ?",
            (user["id"], limit),
        ).fetchall()
    return {
        "telegram_id": user["telegram_id"],
        "username": user["username"],
        "currency": "nGram",
        "transactions": [dict(row) for row in rows],
    }
