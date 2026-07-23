from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import math

OUT_DIR = Path(r"C:\Users\User\Documents\專題練習\outputs")
PNG_PATH = OUT_DIR / "林敬凱-賣家中心系統功能與需求規劃.png"

W, H = 1600, 900
FONT = Path(r"C:\Windows\Fonts\NotoSansTC-VF.ttf")

C = {
    "bg": "#f8fafc",
    "ink": "#16212b",
    "muted": "#5a6875",
    "line": "#c9d3dc",
    "teal": "#0f8b8d",
    "teal_fill": "#e4f6f6",
    "blue": "#2f7de1",
    "blue_fill": "#e8f1ff",
    "green": "#2d9d62",
    "green_fill": "#eaf7ee",
    "orange": "#e98b2a",
    "orange_fill": "#fff1df",
    "purple": "#7a5ce0",
    "purple_fill": "#f0edff",
}

def font(size):
    return ImageFont.truetype(str(FONT), size=size)

def text(d, xy, s, size=20, fill=None, anchor="mm"):
    d.text(xy, s, font=font(size), fill=fill or C["ink"], anchor=anchor)

def box(d, xy, fill, outline=None, width=2, radius=18):
    d.rounded_rectangle(xy, radius=radius, fill=fill, outline=outline or C["line"], width=width)

def arrow(d, p1, p2, color=None, width=3):
    color = color or C["line"]
    x1, y1 = p1
    x2, y2 = p2
    d.line((x1, y1, x2, y2), fill=color, width=width)
    angle = math.atan2(y2 - y1, x2 - x1)
    size = 12
    pts = [
        (x2, y2),
        (x2 - size * math.cos(angle - math.pi / 6), y2 - size * math.sin(angle - math.pi / 6)),
        (x2 - size * math.cos(angle + math.pi / 6), y2 - size * math.sin(angle + math.pi / 6)),
    ]
    d.polygon(pts, fill=color)

def pill(d, x, y, w, h, label, fill, outline, size=22):
    box(d, (x, y, x + w, y + h), fill, outline, 2, 14)
    text(d, (x + w / 2, y + h / 2), label, size, C["ink"])

def flow_item(d, x, y, w, h, label, sub, color, fill):
    box(d, (x, y, x + w, y + h), fill, color, 2, 14)
    text(d, (x + w / 2, y + 27), label, 20, color)
    text(d, (x + w / 2, y + 52), sub, 14, C["muted"])

img = Image.new("RGB", (W, H), C["bg"])
d = ImageDraw.Draw(img)

# Header
text(d, (64, 56), "賣家中心系統功能與需求規劃", 38, C["ink"], "la")
text(d, (64, 98), "以平台賣家為核心，整合使用流程、主要模組，以及前台與後台管理功能", 21, C["muted"], "la")
d.line((64, 128, 1536, 128), fill=C["line"], width=2)

# Column panels
cols = [
    (64, 170, 454, 650, "1 目標使用者與使用流程", C["teal"], C["teal_fill"]),
    (574, 170, 1026, 650, "2 主要功能模組", C["green"], C["green_fill"]),
    (1146, 170, 1536, 650, "3 前台 / 後台串接", C["blue"], C["blue_fill"]),
]
for x1, y1, x2, y2, title, color, fill in cols:
    box(d, (x1, y1, x2, y2), "#ffffff", C["line"], 2, 20)
    d.rounded_rectangle((x1, y1, x2, y1 + 58), radius=20, fill=fill, outline=color, width=2)
    text(d, ((x1 + x2) / 2, y1 + 36), title, 23, color)

# Left: user flow
text(d, (259, 264), "平台賣家 / 商家", 28, C["teal"])
steps = [
    ("登入平台", "驗證商家身分"),
    ("賣家 Dashboard", "進入後台首頁"),
    ("管理商品 / 訂單 / 優惠券", "處理日常營運"),
    ("查看銷售分析", "掌握營收與熱門商品"),
]
for i, (label, sub) in enumerate(steps):
    y = 304 + i * 82
    flow_item(d, 126, y, 266, 68, label, sub, C["teal"], C["teal_fill"])
    if i < len(steps) - 1:
        arrow(d, (259, y + 68), (259, y + 80), C["teal"], 3)

# Middle: modules radial-ish stack
modules = [
    ("商家資料管理", "店鋪名稱、描述、Logo、狀態", C["teal"], C["teal_fill"]),
    ("商品管理", "商品、SKU、價格、庫存、圖片", C["green"], C["green_fill"]),
    ("訂單出貨管理", "訂單列表、付款狀態、物流更新", C["orange"], C["orange_fill"]),
    ("優惠券管理", "折扣條件、期限、數量、使用紀錄", C["blue"], C["blue_fill"]),
    ("銷售分析 Dashboard", "營收、訂單數、待出貨、熱門商品", C["purple"], C["purple_fill"]),
]
for i, (label, sub, color, fill) in enumerate(modules):
    y = 250 + i * 72
    box(d, (632, y, 968, y + 54), fill, color, 2, 14)
    text(d, (658, y + 24), label, 21, color, "lm")
    text(d, (658, y + 45), sub, 14, C["muted"], "lm")
    d.ellipse((604, y + 19, 616, y + 31), fill=color)

# Right: front/back mapping
maps = [
    ("後台上架商品", "前台商品列表"),
    ("後台建立優惠券", "前台結帳套用"),
    ("前台建立訂單", "後台訂單出貨"),
    ("後台更新物流", "前台物流查詢"),
]
for i, (left, right) in enumerate(maps):
    y = 270 + i * 92
    pill(d, 1192, y, 138, 54, left, "#ffffff", C["blue"], 16)
    arrow(d, (1330, y + 27), (1372, y + 27), C["blue"], 3)
    pill(d, 1372, y, 120, 54, right, C["blue_fill"], C["blue"], 16)

# Bottom summary strip
box(d, (96, 732, 1504, 818), "#ffffff", C["line"], 2, 18)
text(d, (130, 770), "簡報重點：", 23, C["orange"], "lm")
text(
    d,
    (250, 770),
    "賣家中心屬於後台營運功能，但會直接影響前台商品展示、優惠套用、訂單成立與物流查詢。",
    23,
    C["ink"],
    "lm",
)
text(
    d,
    (250, 805),
    "因此林敬凱負責的功能不是獨立模組，而是串起商家端與買家端交易流程的管理中心。",
    19,
    C["muted"],
    "lm",
)

OUT_DIR.mkdir(parents=True, exist_ok=True)
img.save(PNG_PATH)
print(PNG_PATH)
