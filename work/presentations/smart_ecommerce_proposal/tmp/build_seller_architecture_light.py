from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import math

OUT_DIR = Path(r"C:\Users\User\Documents\專題練習\outputs")
PNG_PATH = OUT_DIR / "林敬凱-賣家中心前後端架構圖-淺色版.png"

W, H = 1800, 980
C = {
    "bg": "#f7fafc",
    "grid": "#e6edf3",
    "title": "#12355b",
    "text": "#17212b",
    "muted": "#526170",
    "panel": "#ffffff",
    "panel2": "#f1f5f9",
    "stroke": "#b9c5cf",
    "arrow": "#7b8794",
    "teal": "#0f8b8d",
    "teal_fill": "#e3f6f6",
    "blue": "#2f7de1",
    "blue_fill": "#e8f1ff",
    "green": "#2d9d62",
    "green_fill": "#eaf7ee",
    "orange": "#e98b2a",
    "orange_fill": "#fff1df",
    "purple": "#7a5ce0",
    "purple_fill": "#f0edff",
}

FONT = Path(r"C:\Windows\Fonts\NotoSansTC-VF.ttf")


def font(size):
    return ImageFont.truetype(str(FONT), size=size)


def text(draw, xy, value, size=20, fill=None, anchor="mm"):
    draw.text(xy, value, font=font(size), fill=fill or C["text"], anchor=anchor)


def multiline(draw, x, y, lines, size=16, fill=None, anchor="mm", gap=22):
    for i, line in enumerate(lines):
        text(draw, (x, y + i * gap), line, size, fill or C["muted"], anchor)


def box(draw, x, y, w, h, title, sub=None, fill=None, stroke=None, title_color=None):
    sub = sub or []
    draw.rounded_rectangle(
        (x, y, x + w, y + h),
        radius=10,
        fill=fill or C["panel"],
        outline=stroke or C["stroke"],
        width=2,
    )
    text(draw, (x + w / 2, y + 29), title, 19, title_color or C["text"])
    if sub:
        multiline(draw, x + w / 2, y + 62, sub, 14, C["muted"], "mm", 20)


def header_box(draw, x, y, w, h, label, color):
    draw.rounded_rectangle((x, y, x + w, y + h), radius=12, fill=C["panel"], outline=color, width=2)
    draw.rectangle((x, y, x + w, y + 38), fill=color)
    text(draw, (x + w / 2, y + 25), label, 20, "#ffffff")


def arrow(draw, x1, y1, x2, y2, color=None, width=2):
    color = color or C["arrow"]
    draw.line((x1, y1, x2, y2), fill=color, width=width)
    angle = math.atan2(y2 - y1, x2 - x1)
    size = 10
    pts = [
        (x2, y2),
        (x2 - size * math.cos(angle - math.pi / 6), y2 - size * math.sin(angle - math.pi / 6)),
        (x2 - size * math.cos(angle + math.pi / 6), y2 - size * math.sin(angle + math.pi / 6)),
    ]
    draw.polygon(pts, fill=color)


def db(draw, x, y, w, h, title, fill, stroke):
    draw.ellipse((x, y, x + w, y + 28), fill=fill, outline=stroke, width=2)
    draw.rectangle((x, y + 14, x + w, y + h - 14), fill=fill)
    draw.line((x, y + 14, x, y + h - 14), fill=stroke, width=2)
    draw.line((x + w, y + 14, x + w, y + h - 14), fill=stroke, width=2)
    draw.ellipse((x, y + h - 28, x + w, y + h), fill=fill, outline=stroke, width=2)
    text(draw, (x + w / 2, y + h / 2 + 1), title, 15 if len(title) > 10 else 17, C["text"])


img = Image.new("RGB", (W, H), C["bg"])
d = ImageDraw.Draw(img)

for gx in range(0, W, 32):
    d.line((gx, 96, gx, H - 54), fill=C["grid"], width=1)
for gy in range(128, H - 54, 32):
    d.line((36, gy, W - 36, gy), fill=C["grid"], width=1)

text(d, (58, 55), "林敬凱｜賣家中心前後端及資料庫架構圖", 34, C["title"], "la")
text(d, (58, 92), "只呈現賣家中心範圍：商家資料、商品管理、訂單出貨、優惠券與營運分析", 18, C["muted"], "la")

columns = [
    (56, 132, 250, "Frontend 前端畫面", C["teal"]),
    (365, 132, 210, "API Controller", C["blue"]),
    (635, 132, 210, "Service", C["green"]),
    (905, 132, 235, "Repository", C["purple"]),
    (1220, 132, 510, "Database 資料表", C["orange"]),
]
for x, y, w, label, color in columns:
    header_box(d, x, y, w, 56, label, color)

rows = [
    {
        "y": 230,
        "front": ("SellerProfilePage", ["店鋪資料維護"]),
        "api": ("SellerAPI", ["GET /seller/me", "PUT /seller/me"]),
        "service": ("SellerService", ["驗證賣家身份", "更新店鋪資料"]),
        "repo": ("SellerRepository", ["查詢 / 更新 Seller"]),
        "db": [("Seller", C["teal_fill"], C["teal"])],
        "color": C["teal"],
    },
    {
        "y": 360,
        "front": ("ProductManagePage", ["商品 / SKU / 圖片"]),
        "api": ("ProductAPI", ["POST /products", "PUT /products/{id}"]),
        "service": ("ProductService", ["商品上下架", "SKU 庫存管理"]),
        "repo": ("ProductRepository", ["Product / SKU / Image"]),
        "db": [("Product", C["green_fill"], C["green"]), ("ProductSku", C["green_fill"], C["green"]), ("ProductImage", C["green_fill"], C["green"])],
        "color": C["green"],
    },
    {
        "y": 510,
        "front": ("OrderShipmentPage", ["訂單 / 出貨"]),
        "api": ("SellerOrderAPI", ["GET /orders", "PATCH /shipment"]),
        "service": ("ShipmentService", ["確認付款狀態", "更新物流資訊"]),
        "repo": ("OrderRepository", ["Order / Payment / Shipment"]),
        "db": [("Order", C["blue_fill"], C["blue"]), ("OrderItem", C["blue_fill"], C["blue"]), ("Payment", C["blue_fill"], C["blue"]), ("Shipment", C["blue_fill"], C["blue"])],
        "color": C["blue"],
    },
    {
        "y": 660,
        "front": ("CouponManagePage", ["優惠券管理"]),
        "api": ("CouponAPI", ["POST /coupons", "PUT /coupons/{id}"]),
        "service": ("CouponService", ["建立折扣規則", "控管使用期限"]),
        "repo": ("CouponRepository", ["Coupon / CouponMember"]),
        "db": [("Coupon", C["orange_fill"], C["orange"]), ("CouponMember", C["orange_fill"], C["orange"])],
        "color": C["orange"],
        "highlight": True,
    },
    {
        "y": 810,
        "front": ("SalesDashboard", ["營收 / 熱門商品"]),
        "api": ("DashboardAPI", ["GET /dashboard"]),
        "service": ("DashboardService", ["彙整訂單", "計算銷售排行"]),
        "repo": ("DashboardQuery", ["OrderItem / SKU 統計"]),
        "db": [("Order", C["purple_fill"], C["purple"]), ("OrderItem", C["purple_fill"], C["purple"]), ("ProductSku", C["purple_fill"], C["purple"])],
        "color": C["purple"],
    },
]

for row in rows:
    y = row["y"]
    fill = C["orange_fill"] if row.get("highlight") else C["panel"]
    stroke = C["orange"] if row.get("highlight") else C["stroke"]
    width = 4 if row.get("highlight") else 2
    # Background lane
    if row.get("highlight"):
        d.rounded_rectangle((42, y - 18, W - 54, y + 100), radius=14, fill="#fff8ef", outline=C["orange"], width=2)
        text(d, (1510, y - 2), "重點負責", 16, C["orange"], "mm")

    box(d, 72, y, 205, 84, row["front"][0], row["front"][1], C["panel"], row["color"], row["color"])
    box(d, 375, y, 190, 84, row["api"][0], row["api"][1], fill, stroke, row["color"])
    box(d, 645, y, 190, 84, row["service"][0], row["service"][1], fill, stroke, row["color"])
    box(d, 915, y, 210, 84, row["repo"][0], row["repo"][1], fill, stroke, row["color"])

    arrow(d, 277, y + 42, 375, y + 42, row["color"], 3 if row.get("highlight") else 2)
    arrow(d, 565, y + 42, 645, y + 42, row["color"], 3 if row.get("highlight") else 2)
    arrow(d, 835, y + 42, 915, y + 42, row["color"], 3 if row.get("highlight") else 2)

    db_start = 1240
    gap = 116 if len(row["db"]) >= 4 else 146
    db_y = y + 2
    for i, (name, db_fill, db_stroke) in enumerate(row["db"]):
        x = db_start + i * gap
        db(d, x, db_y, 104, 72, name, db_fill, db_stroke)
    arrow(d, 1125, y + 42, db_start, y + 42, row["color"], 3 if row.get("highlight") else 2)

d.rounded_rectangle((56, 928, 970, 962), radius=8, fill="#ffffff", outline=C["stroke"], width=1)
d.rounded_rectangle((78, 938, 98, 952), radius=3, fill=C["orange"], outline=C["orange"])
text(d, (112, 950), "橘色底列：賣家中心優惠券功能重點程式碼區塊", 16, C["muted"], "lm")
d.rounded_rectangle((520, 938, 540, 952), radius=3, fill=C["teal"], outline=C["teal"])
text(d, (554, 950), "其他色彩：賣家中心各功能資料流，不含其他組別說明", 16, C["muted"], "lm")

OUT_DIR.mkdir(parents=True, exist_ok=True)
img.save(PNG_PATH)
print(PNG_PATH)
