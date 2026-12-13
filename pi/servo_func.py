import time
import logging
import requests
from gpiozero import Servo, LED, Device
from gpiozero.pins.mock import MockFactory

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s %(levelname)s %(message)s",
)
log = logging.getLogger("gate")

# --- GPIO ---
# На реальной малине закомментировать строку ниже.
Device.pin_factory = MockFactory()

SERVO_PIN = 17
LED_GREEN = 27
LED_RED = 22

servo = Servo(SERVO_PIN, min_pulse_width=0.5/1000, max_pulse_width=2.5/1000)
led_green = LED(LED_GREEN)
led_red = LED(LED_RED)

# --- API ---
API_BASE_URL = "https://api.smartparking.fun"
DEVICE_KEY = "rasberrypidevicekey"
HEADERS = {"X-Device-Key": DEVICE_KEY, "Content-Type": "application/json"}


def open_barrier():
    log.info("gate open | шлагбаум открывается, зелёный свет")
    servo.max()
    led_green.on()
    led_red.off()
    time.sleep(3)
    log.info("gate close | шлагбаум закрывается, красный свет")
    servo.min()
    led_green.off()
    led_red.on()


def deny_access(reason: str):
    log.warning("access denied | доступ запрещён, причина=%s, мигаем красным", reason)
    led_green.off()
    for _ in range(3):
        led_red.on()
        time.sleep(0.2)
        led_red.off()
        time.sleep(0.2)
    led_red.on()


def close_barrier_initial():
    servo.min()
    led_green.off()
    led_red.on()


def process_entry(card_uid: str) -> None:
    log.info("gate/in request | запрос на въезд, uid=%s", card_uid)
    try:
        r = requests.post(
            f"{API_BASE_URL}/device/v1/gate/in",
            json={"card_uid": card_uid},
            headers=HEADERS,
            timeout=10,
        )
    except requests.RequestException as e:
        log.error("gate/in network error | ошибка сети при въезде: %s", e)
        deny_access("network_error")
        return

    if r.status_code != 200:
        log.error("gate/in http status | сервер вернул ошибку при въезде, status=%s", r.status_code)
        deny_access("server_error")
        return

    data = r.json()
    if data.get("allow"):
        log.info("gate/in allowed | въезд разрешён, место=%s", data.get("spot_id"))
        open_barrier()
    else:
        deny_access(data.get("reason", "unknown"))


def process_exit(card_uid: str) -> None:
    log.info("gate/out request | запрос на выезд, uid=%s", card_uid)
    try:
        r = requests.post(
            f"{API_BASE_URL}/device/v1/gate/out",
            json={"card_uid": card_uid},
            headers=HEADERS,
            timeout=10,
        )
    except requests.RequestException as e:
        log.error("gate/out network error | ошибка сети при выезде: %s", e)
        deny_access("network_error")
        return

    if r.status_code != 200:
        log.error("gate/out http status | сервер вернул ошибку при выезде, status=%s", r.status_code)
        deny_access("server_error")
        return

    data = r.json()
    if data.get("allow"):
        fine = data.get("fine", 0)
        if fine > 0:
            log.warning("gate/out allowed with fine | выезд разрешён, штраф=%s", fine)
        else:
            log.info("gate/out allowed | выезд разрешён без штрафа")
        open_barrier()
    else:
        deny_access(data.get("reason", "unknown"))


def read_card() -> str | None:
    uid = input("card_uid: ").strip()
    return uid or None


def main() -> None:
    close_barrier_initial()
    while True:
        try:
            choice = input("[1] in  [2] out  [0] exit: ").strip()
        except (EOFError, KeyboardInterrupt):
            break

        if choice == "0":
            break
        if choice == "1":
            uid = read_card()
            if uid:
                process_entry(uid)
        elif choice == "2":
            uid = read_card()
            if uid:
                process_exit(uid)
        else:
            log.warning("unknown command | неизвестная команда: %s", choice)

    servo.detach()
    led_green.off()
    led_red.off()
    log.info("shutdown | эмулятор остановлен, GPIO очищены")


if __name__ == "__main__":
    main()