#!/usr/bin/env python3
import datetime, hashlib, re, sys

SECRET = "ZN2026_PROMO_K7Q4X9"
LIFETIME_DATE = "20991231"

def make_code(user_id: str, days_arg: str):
    uid = user_id.strip().upper()
    if not re.match(r"^ZN-[0-9A-F]{6}$", uid):
        raise ValueError("Неверный формат ID. Ожидается ZN-XXXXXX")
    arg = days_arg.strip().lower()
    if arg in ("forever", "lifetime", "inf", "навсегда"):
        date_str, human = LIFETIME_DATE, "навсегда (до 31.12.2099)"
    else:
        days = int(arg)
        if days <= 0:
            raise ValueError("Дней должно быть больше 0")
        target = datetime.date.today() + datetime.timedelta(days=days)
        date_str, human = target.strftime("%Y%m%d"), target.strftime("%d.%m.%Y")
    digest = hashlib.sha256(f"{uid}|{date_str}|{SECRET}".encode("utf-8")).hexdigest()[:10].upper()
    return f"ZNPRO-{date_str}-{digest}", human

def main():
    if len(sys.argv) != 3:
        print("Использование: python3 tools/promo_codes.py ZN-XXXXXX 30")
        sys.exit(1)
    try:
        code, human = make_code(sys.argv[1], sys.argv[2])
    except Exception as exc:
        print(f"Ошибка: {exc}")
        sys.exit(1)
    print(f"\nКлюч: {code}\nДействует: {human}\n\nСообщение покупателю:\nВаш ключ Zenith Pro (действует {human}):\n{code}\nАктивируйте во вкладке Pro в приложении.")

if __name__ == "__main__":
    main()
