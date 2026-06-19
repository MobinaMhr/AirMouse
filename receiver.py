import socket
import json
import pyautogui

pyautogui.FAILSAFE = False

PORT = 8765
sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
sock.bind(("0.0.0.0", PORT))

screen_w, screen_h = pyautogui.size()
center_x = screen_w / 2
center_y = screen_h / 2

last_x, last_y = 0.0, 0.0
alpha = 0.7

sensitivity = 3

print(f"UDP Server running on port {PORT}")

while True:
    try:
        data, addr = sock.recvfrom(512)

        msg = json.loads(data.decode("utf-8"))
        action = msg.get("action")
        print(msg)

        if action == "move":
            x = float(msg.get("x", 0))
            y = float(msg.get("y", 0))

            x = alpha * last_x + (1 - alpha) * x
            y = alpha * last_y + (1 - alpha) * y

            last_x, last_y = x, y

            screen_x = center_x + x * sensitivity
            screen_y = center_y + y * sensitivity

            pyautogui.moveTo(screen_x, screen_y)

        elif action == "scroll-up":
            pyautogui.scroll(10)
        
        elif action == "scroll-down":
            pyautogui.scroll(-10)

        elif action == "click":
            pyautogui.click()

    except Exception as e:
        print("Error:", e)
