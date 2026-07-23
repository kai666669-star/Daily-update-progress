from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import math

OUT_DIR = Path(r"C:\Users\User\Documents\專題練習\outputs")
PNG_PATH = OUT_DIR / "林敬凱-賣家中心技術應用圖.png"
FONT = Path(r"C:\Windows\Fonts\NotoSansTC-VF.ttf")

W, H = 1600, 900
C = {
    "bg": "#f8fafc",
    "ink": "#16212b",
    "muted": "#43505d",
    "line": "#c8d3dd",
    "card": "#ffffff",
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
    "red": "#d94b4b",
    "red_fill": "#fff0f0",
}


def font(size):
    return ImageFont.truetype(str(FONT), size=size)


def text(d, xy, s, size=20, fill=None, anchor="mm"):
    d.text(xy, s, font=font(size), fill=fill or C["ink"], anchor=anchor)


def rounded(d, xy, fill, outline=None, width=2, radius=18):
    d.rounded_rectangle(xy, radius=radius, fill=fill, outline=outline or C["line"], width=width)


def draw_icon(d, cx, cy, kind, color):
    # Icon canvas: 52 x 52 centered at cx/cy.
    x, y = cx - 26, cy - 26
    if kind == "monitor":
        d.rounded_rectangle((x + 6, y + 9, x + 46, y + 34), radius=4, outline=color, width=3)
        d.line((cx, y + 34, cx, y + 42), fill=color, width=3)
        d.line((x + 16, y + 44, x + 36, y + 44), fill=color, width=3)
    elif kind == "js":
        d.rounded_rectangle((x + 8, y + 8, x + 44, y + 44), radius=5, outline=color, width=3)
        text(d, (cx, cy + 6), "JS", 20, color)
    elif kind == "api":
        d.line((x + 10, cy, x + 42, cy), fill=color, width=3)
        d.polygon([(x + 42, cy), (x + 32, cy - 7), (x + 32, cy + 7)], fill=color)
        d.arc((x + 6, y + 8, x + 28, y + 30), 90, 270, fill=color, width=3)
        d.arc((x + 24, y + 22, x + 46, y + 44), -90, 90, fill=color, width=3)
    elif kind == "chart":
        d.line((x + 10, y + 42, x + 44, y + 42), fill=color, width=3)
        for i, h in enumerate([18, 28, 35]):
            bx = x + 14 + i * 11
            d.rounded_rectangle((bx, y + 42 - h, bx + 7, y + 42), radius=2, fill=color)
    elif kind == "leaf":
        d.ellipse((x + 11, y + 12, x + 42, y + 38), outline=color, width=3)
        d.line((x + 18, y + 35, x + 39, y + 15), fill=color, width=3)
        d.line((x + 21, y + 31, x + 31, y + 31), fill=color, width=2)
    elif kind == "shield":
        pts = [(cx, y + 7), (x + 42, y + 16), (x + 37, y + 37), (cx, y + 46), (x + 15, y + 37), (x + 10, y + 16)]
        d.line(pts + [pts[0]], fill=color, width=3)
        d.line((x + 20, cy, x + 25, cy + 6, x + 35, cy - 7), fill=color, width=3)
    elif kind == "layers":
        for off in [0, 8, 16]:
            d.polygon([(cx, y + 8 + off), (x + 44, y + 18 + off), (cx, y + 28 + off), (x + 8, y + 18 + off)], outline=color)
            d.line([(cx, y + 8 + off), (x + 44, y + 18 + off), (cx, y + 28 + off), (x + 8, y + 18 + off), (cx, y + 8 + off)], fill=color, width=2)
    elif kind == "db":
        d.ellipse((x + 10, y + 8, x + 42, y + 20), outline=color, width=3)
        d.rectangle((x + 10, y + 14, x + 42, y + 38), outline=color, width=3)
        d.ellipse((x + 10, y + 32, x + 42, y + 44), outline=color, width=3)
    elif kind == "docker":
        for r in range(2):
            for col in range(3):
                d.rectangle((x + 10 + col * 10, y + 16 + r * 10, x + 18 + col * 10, y + 24 + r * 10), outline=color, width=2)
        d.arc((x + 13, y + 26, x + 46, y + 47), 0, 180, fill=color, width=3)
        d.line((x + 8, y + 36, x + 43, y + 36), fill=color, width=3)
    elif kind == "git":
        pts = [(x + 14, y + 14), (x + 38, y + 38)]
        d.line(pts, fill=color, width=3)
        d.line((x + 26, y + 26, x + 38, y + 14), fill=color, width=3)
        for px, py in [(x + 14, y + 14), (x + 26, y + 26), (x + 38, y + 38), (x + 38, y + 14)]:
            d.ellipse((px - 5, py - 5, px + 5, py + 5), fill=color)
    elif kind == "coupon":
        d.rounded_rectangle((x + 8, y + 16, x + 44, y + 38), radius=5, outline=color, width=3)
        d.line((x + 20, y + 18, x + 20, y + 36), fill=color, width=2)
        text(d, (x + 32, y + 30), "%", 20, color)


def tech_card(d, x, y, w, h, kind, title, body, color, fill):
    rounded(d, (x, y, x + w, y + h), C["card"], C["line"], 2, 18)
    d.ellipse((x + 22, y + 20, x + 82, y + 80), fill=fill, outline=color, width=2)
    draw_icon(d, x + 52, y + 50, kind, color)
    text(d, (x + 104, y + 34), title, 22, color, "la")
    # Manual line wrapping: body is already split with \n.
    for i, line in enumerate(body.split("\n")):
        text(d, (x + 104, y + 66 + i * 22), line, 15, C["muted"], "la")


img = Image.new("RGB", (W, H), C["bg"])
d = ImageDraw.Draw(img)

text(d, (64, 58), "林敬凱｜賣家中心會運用到的技術", 38, C["ink"], "la")
text(d, (64, 100), "依賣家中心功能分成前端畫面、API 串接、後端商業邏輯、資料庫與部署管理", 21, C["muted"], "la")
d.line((64, 132, 1536, 132), fill=C["line"], width=2)

sections = [
    ("前端畫面與互動", 76, 178, C["teal"], C["teal_fill"], [
        ("monitor", "Vue.js 3", "Dashboard、商品管理、\n訂單出貨與優惠券頁"),
        ("js", "JavaScript", "表單驗證、狀態更新、\n畫面互動邏輯"),
        ("api", "Axios / AJAX", "呼叫 REST API，\n傳送 JWT 與 JSON"),
        ("chart", "ECharts", "營收、訂單數、\n熱門商品排行榜"),
    ]),
    ("後端 API 與安全", 442, 178, C["blue"], C["blue_fill"], [
        ("leaf", "Spring Boot", "建立 Seller / Product / Coupon\n與 Dashboard API"),
        ("api", "RESTful API", "GET / POST / PUT / PATCH\n對應後台操作"),
        ("shield", "Spring Security + JWT", "驗證登入狀態，\n確認賣家身份"),
    ]),
    ("資料存取與交易邏輯", 808, 178, C["green"], C["green_fill"], [
        ("layers", "Service Layer", "商品上下架、出貨更新、\n優惠券與統計邏輯"),
        ("layers", "Hibernate / JPA", "Entity / Repository 對應\nSeller、Product 等表"),
        ("db", "SQL Server", "儲存商家、商品、訂單、\n出貨與優惠券資料"),
    ]),
    ("開發與部署管理", 1174, 178, C["orange"], C["orange_fill"], [
        ("docker", "Docker", "統一前端、後端、資料庫\n開發與展示環境"),
        ("git", "Git / GitHub", "版本控管、分支整合、\n追蹤開發進度"),
        ("coupon", "Coupon 重點功能", "CouponAPI / Service / Repo\n是展示重點"),
    ]),
]

for title, x, y, color, fill, cards in sections:
    rounded(d, (x, y, x + 316, y + 610), "#ffffff", C["line"], 2, 22)
    d.rounded_rectangle((x, y, x + 316, y + 58), radius=22, fill=fill, outline=color, width=2)
    text(d, (x + 158, y + 36), title, 24, color)
    for i, (kind, t, body) in enumerate(cards):
        tech_card(d, x + 20, y + 86 + i * 126, 276, 104, kind, t, body, color, fill)

rounded(d, (88, 820, 1512, 868), "#ffffff", C["line"], 2, 14)
text(d, (122, 849), "簡報說明：", 21, C["orange"], "lm")
text(d, (238, 849), "這些技術分別支援賣家中心的畫面操作、API 串接、後端邏輯、資料表存取與專題展示部署。", 21, C["ink"], "lm")

OUT_DIR.mkdir(parents=True, exist_ok=True)
img.save(PNG_PATH)
print(PNG_PATH)
