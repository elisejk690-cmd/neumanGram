from fastapi import APIRouter

router = APIRouter(prefix="/gifts", tags=["gifts"])

# Local neumanGram gift catalogue. Prices are local Stars, not Telegram Stars.
GIFTS = [
    {"code": "rose", "name": "Роза", "description": "Небольшой знак внимания", "price": 5},
    {"code": "coffee", "name": "Кофе", "description": "Тёплый виртуальный подарок", "price": 15},
    {"code": "gem", "name": "Кристалл", "description": "Редкий подарок", "price": 50},
    {"code": "crown", "name": "Корона", "description": "Особый подарок", "price": 100},
]

@router.get("/catalog")
def gift_catalog():
    return {"currency": "neumanGram local Stars", "gifts": GIFTS}
