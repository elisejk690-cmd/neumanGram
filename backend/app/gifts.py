from fastapi import APIRouter, HTTPException

router = APIRouter(prefix="/gifts", tags=["gifts"])


@router.get("/catalog")
def gift_catalog():
    """
    The authoritative gift catalogue belongs to Telegram and is loaded by the
    Android client through Telegram's StarsController. The backend must not
    invent gift names, prices, IDs, or artwork and present them as official.
    Local neumanGram gifts will use a separate endpoint and separate currency.
    """
    raise HTTPException(
        status_code=503,
        detail={
            "code": "telegram_catalog_loaded_in_client",
            "message": (
                "Официальный каталог подарков загружается приложением "
                "напрямую из Telegram. Сервер neumanGram не подменяет его "
                "выдуманными подарками."
            ),
        },
    )
