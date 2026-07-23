from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import math

OUT_DIR = Path(r"C:\Users\User\Documents\專題練習\outputs")
PNG_PATH = OUT_DIR / "林敬凱-賣家中心前後端架構圖.png"

W, H = 1600, 900
C = {
    "bg": "#07111f",
    "grid": "#162235",
    "panel": "#2f3739",
    "panel2": "#3b4344",
    "box": "#151a1f",
    "stroke": "#8a949b",
    "text": "#f2f7f8",
    "muted": "#b9c4c8",
    "teal": "#00a6a6",
    "teal_dark": "#073d40",
    "amber": "#f4a62a",
    "amber_dark": "#4a3007",
    "blue": "#173b7a",
    "db": "#1b2026",
    "soft": "#20262b",
}

FONT = Path(r"C:\Windows\Fonts\NotoSansTC-VF.ttf")

def font(size, bold=False):
    return ImageFont.truetype(str(FONT), size=size)

def text(draw, xy, value, size=20, fill=None, anchor="mm", bold=False):
    draw.text(xy, value, font=font(size, bold), fill=fill or C["text"], anchor=anchor)

def multiline(draw, x, y, lines, size=16, fill=None, anchor="mm", gap=22):
    for i, line in enumerate(lines):
        text(draw, (x, y + i * gap), line, size, fill or C["muted"], anchor)

def rr(draw, box, fill, outline=None, width=2, radius=0):
    draw.rounded_rectangle(box, radius=radius, fill=fill, outline=outline, width=width)

def arrow(draw, p1, p2, fill, width=2):
    x1, y1 = p1
    x2, y2 = p2
    draw.line((x1, y1, x2, y2), fill=fill, width=width)
    angle = math.atan2(y2 - y1, x2 - x1)
    size = 11
    pts = [
        (x2, y2),
        (x2 - size * math.cos(angle - math.pi / 6), y2 - size * math.sin(angle - math.pi / 6)),
        (x2 - size * math.cos(angle + math.pi / 6), y2 - size * math.sin(angle + math.pi / 6)),
    ]
    draw.polygon(pts, fill=fill)

def node(draw, x, y, w, h, title, sub=None, style="normal"):
    sub = sub or []
    styles = {
        "normal": (C["box"], C["stroke"], C["text"]),
        "owned": (C["teal_dark"], C["teal"], "#e8ffff"),
        "key": (C["amber_dark"], C["amber"], "#fff7df"),
        "muted": (C["soft"], "#59636a", C["muted"]),
    }
    fill, stroke, title_color = styles[style]
    rr(draw, (x, y, x + w, y + h), fill, stroke, 3 if style != "normal" else 2, 2)
    ty = y + 31 if sub else y + h / 2
    text(draw, (x + w / 2, ty), title, 18, title_color, "mm", True)
    if sub:
        multiline(draw, x + w / 2, y + 60, sub, 14, C["muted"], "mm", 19)

def db(draw, x, y, w, h, title, style="normal"):
    fill = C["db"]
    stroke = C["stroke"]
    if style == "owned":
        fill, stroke = C["teal_dark"], C["teal"]
    if style == "key":
        fill, stroke = C["amber_dark"], C["amber"]
    draw.ellipse((x, y, x + w, y + 32), fill=fill, outline=stroke, width=2)
    draw.rectangle((x, y + 16, x + w, y + h - 16), fill=fill)
    draw.line((x, y + 16, x, y + h - 16), fill=stroke, width=2)
    draw.line((x + w, y + 16, x + w, y + h - 16), fill=stroke, width=2)
    draw.ellipse((x, y + h - 32, x + w, y + h), fill=fill, outline=stroke, width=2)
    text(draw, (x + w / 2, y + h / 2), title, 15 if len(title) > 9 else 17, C["text"], "mm", True)

img = Image.new("RGB", (W, H), C["bg"])
d = ImageDraw.Draw(img)

for gx in range(0, W, 24):
    for gy in range(0, H, 24):
        d.ellipse((gx + 1, gy + 1, gx + 3, gy + 3), fill=C["grid"])

text(d, (52, 48), "林敬凱｜賣家中心前端、後端及資料庫系統架構圖", 30, "#d9ecff", "la", True)

rr(d, (26, 92, 286, 822), C["panel"], "#6d777b", 2, 0)
rr(d, (332, 92, 1212, 822), C["panel2"], "#6d777b", 2, 0)
rr(d, (1270, 92, 1540, 822), C["panel"], "#6d777b", 2, 0)
text(d, (156, 126), "Frontend", 19)
text(d, (772, 126), "Backend", 19)
text(d, (1405, 126), "Database", 19)

node(d, 70, 168, 170, 72, "SellerDashboard", ["商家首頁"], "owned")
node(d, 70, 288, 170, 72, "ProductManage", ["商品 / SKU / 圖片"], "owned")
node(d, 70, 408, 170, 72, "OrderManage", ["訂單 / 出貨"], "owned")
node(d, 70, 528, 170, 72, "CouponManage", ["優惠券"], "key")
node(d, 70, 648, 170, 72, "SalesAnalysis", ["營收 / 熱門商品"], "owned")

node(d, 370, 142, 170, 58, "JWT Filter", ["驗證賣家身分"], "muted")
rows = [
    (236, "SellerAPI", "SellerService", "SellerRepository", "owned"),
    (336, "ProductAPI", "ProductService", "ProductRepository", "owned"),
    (436, "SellerOrderAPI", "OrderService", "OrderRepository", "muted"),
    (536, "CouponAPI", "CouponService", "CouponRepository", "key"),
    (636, "DashboardAPI", "DashboardService", "統計查詢", "owned"),
]
for y, api, svc, repo, style in rows:
    node(d, 380, y, 170, 58, api, [], style)
    node(d, 610, y, 170, 58, svc, ["重點負責"] if svc == "CouponService" else (["串接 D 組"] if svc == "OrderService" else []), style)
    node(d, 850, y, 190, 58, repo, ["Order / SKU 彙整"] if repo == "統計查詢" else [], style)

db(d, 1325, 174, 130, 76, "Seller", "owned")
db(d, 1288, 298, 130, 76, "Product", "owned")
db(d, 1440, 298, 130, 76, "ProductSku", "owned")
db(d, 1288, 410, 130, 76, "Order", "normal")
db(d, 1440, 410, 130, 76, "Shipment", "normal")
db(d, 1325, 534, 130, 76, "Coupon", "key")
db(d, 1325, 650, 130, 76, "CouponMember", "key")

for p2 in [(370, 171), (370, 171), (370, 171), (370, 171), (370, 171)]:
    pass
arrow(d, (240, 204), (370, 171), C["teal"], 2)
arrow(d, (240, 324), (370, 171), C["teal"], 2)
arrow(d, (240, 444), (370, 171), C["stroke"], 2)
arrow(d, (240, 564), (370, 171), C["amber"], 2)
arrow(d, (240, 684), (370, 171), C["teal"], 2)

for y, color in [(236, C["teal"]), (336, C["teal"]), (436, C["stroke"]), (536, C["amber"]), (636, C["teal"])]:
    arrow(d, (455, 200), (455, y), color, 2)

for y, color in [(265, C["teal"]), (365, C["teal"]), (465, C["stroke"]), (565, C["amber"]), (665, C["teal"])]:
    arrow(d, (550, y), (610, y), color, 3 if color == C["amber"] else 2)
    arrow(d, (780, y), (850, y), color, 3 if color == C["amber"] else 2)

arrow(d, (1040, 265), (1325, 212), C["teal"], 2)
arrow(d, (1040, 365), (1288, 336), C["teal"], 2)
arrow(d, (1040, 365), (1440, 336), C["teal"], 2)
arrow(d, (1040, 465), (1288, 448), C["stroke"], 2)
arrow(d, (1040, 465), (1440, 448), C["stroke"], 2)
arrow(d, (1040, 565), (1325, 572), C["amber"], 3)
arrow(d, (1040, 565), (1325, 688), C["amber"], 3)
arrow(d, (1040, 665), (1288, 448), C["teal"], 2)
arrow(d, (1040, 665), (1440, 336), C["teal"], 2)

rr(d, (360, 732, 1180, 808), "#111923", "#3b4650", 2, 4)
rr(d, (390, 750, 410, 768), C["teal"], C["teal"], 1, 2)
text(d, (420, 765), "林敬凱主要負責：Seller / Product / Dashboard 相關前後端", 17, C["muted"], "lm")
rr(d, (390, 780, 410, 798), C["amber"], C["amber"], 1, 2)
text(d, (420, 795), "重點標示：CouponAPI / CouponService / CouponRepository", 17, C["muted"], "lm")

OUT_DIR.mkdir(parents=True, exist_ok=True)
img.save(PNG_PATH)
print(PNG_PATH)
