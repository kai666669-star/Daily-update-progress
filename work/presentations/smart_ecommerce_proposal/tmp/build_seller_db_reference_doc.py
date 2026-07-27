from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_ALIGN_VERTICAL, WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor


OUTPUT = "outputs/賣家中心資料表與外鍵關係對照文件.docx"


def set_cell_shading(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = tc_pr.find(qn("w:shd"))
    if shd is None:
        shd = OxmlElement("w:shd")
        tc_pr.append(shd)
    shd.set(qn("w:fill"), fill)


def set_cell_margins(table, top=80, start=120, bottom=80, end=120):
    tbl_pr = table._tbl.tblPr
    tbl_cell_mar = tbl_pr.find(qn("w:tblCellMar"))
    if tbl_cell_mar is None:
        tbl_cell_mar = OxmlElement("w:tblCellMar")
        tbl_pr.append(tbl_cell_mar)
    for m, v in {"top": top, "start": start, "bottom": bottom, "end": end}.items():
        node = tbl_cell_mar.find(qn(f"w:{m}"))
        if node is None:
            node = OxmlElement(f"w:{m}")
            tbl_cell_mar.append(node)
        node.set(qn("w:w"), str(v))
        node.set(qn("w:type"), "dxa")


def set_table_widths(table, widths):
    table.alignment = WD_TABLE_ALIGNMENT.LEFT
    table.autofit = False
    tbl_pr = table._tbl.tblPr
    tbl_w = tbl_pr.find(qn("w:tblW"))
    if tbl_w is None:
        tbl_w = OxmlElement("w:tblW")
        tbl_pr.append(tbl_w)
    tbl_w.set(qn("w:w"), str(sum(widths)))
    tbl_w.set(qn("w:type"), "dxa")
    tbl_ind = tbl_pr.find(qn("w:tblInd"))
    if tbl_ind is None:
        tbl_ind = OxmlElement("w:tblInd")
        tbl_pr.append(tbl_ind)
    tbl_ind.set(qn("w:w"), "120")
    tbl_ind.set(qn("w:type"), "dxa")
    tbl_grid = table._tbl.tblGrid
    if tbl_grid is None:
        tbl_grid = OxmlElement("w:tblGrid")
        table._tbl.insert(0, tbl_grid)
    for child in list(tbl_grid):
        tbl_grid.remove(child)
    for width in widths:
        grid_col = OxmlElement("w:gridCol")
        grid_col.set(qn("w:w"), str(width))
        tbl_grid.append(grid_col)
    for row in table.rows:
        for idx, cell in enumerate(row.cells):
            cell.width = Inches(widths[idx] / 1440)
            tc_pr = cell._tc.get_or_add_tcPr()
            tc_w = tc_pr.find(qn("w:tcW"))
            if tc_w is None:
                tc_w = OxmlElement("w:tcW")
                tc_pr.append(tc_w)
            tc_w.set(qn("w:w"), str(widths[idx]))
            tc_w.set(qn("w:type"), "dxa")


def set_borders(table, color="9AA6B2", size="6"):
    tbl_pr = table._tbl.tblPr
    borders = tbl_pr.find(qn("w:tblBorders"))
    if borders is None:
        borders = OxmlElement("w:tblBorders")
        tbl_pr.append(borders)
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        tag = f"w:{edge}"
        element = borders.find(qn(tag))
        if element is None:
            element = OxmlElement(tag)
            borders.append(element)
        element.set(qn("w:val"), "single")
        element.set(qn("w:sz"), size)
        element.set(qn("w:space"), "0")
        element.set(qn("w:color"), color)


def style_cell(cell, bold=False, fill=None, align=None):
    if fill:
        set_cell_shading(cell, fill)
    cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
    for paragraph in cell.paragraphs:
        if align is not None:
            paragraph.alignment = align
        paragraph.paragraph_format.space_after = Pt(0)
        paragraph.paragraph_format.line_spacing = 1.15
        for run in paragraph.runs:
            run.font.name = "Microsoft JhengHei"
            run._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft JhengHei")
            run.font.size = Pt(9.5)
            if bold:
                run.bold = True
                run.font.color.rgb = RGBColor(31, 77, 120)


def add_table(doc, headers, rows, widths):
    table = doc.add_table(rows=1, cols=len(headers))
    table.style = "Table Grid"
    hdr_cells = table.rows[0].cells
    for idx, header in enumerate(headers):
        hdr_cells[idx].text = header
        style_cell(hdr_cells[idx], bold=True, fill="E8EEF5", align=WD_ALIGN_PARAGRAPH.CENTER)
    for row in rows:
        cells = table.add_row().cells
        for idx, value in enumerate(row):
            cells[idx].text = value
            style_cell(cells[idx], align=WD_ALIGN_PARAGRAPH.LEFT)
    set_table_widths(table, widths)
    set_cell_margins(table)
    set_borders(table)
    doc.add_paragraph()
    return table


def add_heading(doc, text, level):
    paragraph = doc.add_heading(text, level=level)
    for run in paragraph.runs:
        run.font.name = "Microsoft JhengHei"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft JhengHei")
        run.font.color.rgb = RGBColor(46, 116, 181 if level < 3 else 120)
    return paragraph


def add_body(doc, text):
    paragraph = doc.add_paragraph(text)
    paragraph.paragraph_format.space_after = Pt(6)
    paragraph.paragraph_format.line_spacing = 1.25
    for run in paragraph.runs:
        run.font.name = "Microsoft JhengHei"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft JhengHei")
        run.font.size = Pt(11)
    return paragraph


def add_bullet(doc, text):
    paragraph = doc.add_paragraph(style="List Bullet")
    paragraph.add_run(text)
    paragraph.paragraph_format.left_indent = Inches(0.375)
    paragraph.paragraph_format.first_line_indent = Inches(-0.188)
    paragraph.paragraph_format.space_after = Pt(4)
    paragraph.paragraph_format.line_spacing = 1.25
    for run in paragraph.runs:
        run.font.name = "Microsoft JhengHei"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft JhengHei")
        run.font.size = Pt(11)


def build_document():
    doc = Document()
    section = doc.sections[0]
    section.page_width = Inches(8.5)
    section.page_height = Inches(11)
    section.top_margin = Inches(1)
    section.bottom_margin = Inches(1)
    section.left_margin = Inches(1)
    section.right_margin = Inches(1)
    section.header_distance = Inches(0.492)
    section.footer_distance = Inches(0.492)

    styles = doc.styles
    normal = styles["Normal"]
    normal.font.name = "Microsoft JhengHei"
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft JhengHei")
    normal.font.size = Pt(11)
    normal.paragraph_format.space_after = Pt(6)
    normal.paragraph_format.line_spacing = 1.25

    title = doc.add_paragraph()
    title.paragraph_format.space_after = Pt(4)
    title.alignment = WD_ALIGN_PARAGRAPH.LEFT
    run = title.add_run("賣家中心資料表與外鍵關係對照文件")
    run.font.name = "Microsoft JhengHei"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft JhengHei")
    run.font.size = Pt(22)
    run.bold = True
    run.font.color.rgb = RGBColor(11, 37, 69)

    subtitle = doc.add_paragraph("範圍：整理 Seller、Coupon、CouponMember 三張核心資料表，並新增 SellerAnalytics 作為 Dashboard / 銷售分析頁的統計資料表；其他資料庫只保留 ID 欄位作為未來串接依據。")
    subtitle.paragraph_format.space_after = Pt(10)
    for run in subtitle.runs:
        run.font.name = "Microsoft JhengHei"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft JhengHei")
        run.font.size = Pt(10)
        run.font.color.rgb = RGBColor(85, 85, 85)

    add_heading(doc, "一、資料表總覽", 1)
    add_table(
        doc,
        ["資料表", "主鍵", "主要用途", "在賣家中心扮演的角色"],
        [
            ["Seller", "SellerID", "儲存賣家店鋪基本資料", "賣家中心核心識別來源"],
            ["Coupon", "CouponID", "儲存賣家建立的優惠券規則", "優惠券管理的主資料表"],
            ["CouponMember", "CouponMemberID", "儲存會員領取與使用優惠券紀錄", "優惠券使用狀態追蹤表"],
            ["SellerAnalytics", "AnalyticsID", "儲存賣家 Dashboard 與銷售分析統計", "Dashboard / 銷售分析頁資料來源"],
        ],
        [1800, 1700, 2850, 3010],
    )

    add_heading(doc, "二、Seller 賣家資料表", 1)
    add_body(doc, "Seller 用來記錄每一個賣家的店鋪資訊。賣家中心進入後，系統會先透過 SellerID 找到該賣家的店鋪資料，再讓賣家維護店名、介紹、Logo 與狀態。")
    add_table(
        doc,
        ["欄位", "型別建議", "鍵值", "說明"],
        [
            ["SellerID", "int", "PK", "賣家編號，主鍵，自動遞增。其他賣家中心功能可用此欄位判斷資料屬於哪位賣家。"],
            ["MemberID", "int", "FK 欄位", "對應會員帳號的 ID。此文件不展開 Member 表，只保留欄位讓未來登入會員與賣家店鋪可以串接。"],
            ["StoreName", "varchar(100)", "-", "店鋪名稱，例如品牌名稱或商家名稱。"],
            ["StoreDescription", "varchar(500)", "-", "店鋪介紹、品牌描述或賣場說明。"],
            ["StoreLogo", "varchar(255)", "-", "店鋪 Logo 圖片路徑或網址。"],
            ["Status", "varchar(30)", "-", "店鋪狀態，例如 Active、Inactive、Pending。"],
            ["CreatedAt", "datetime", "-", "資料建立時間。"],
            ["UpdatedAt", "datetime", "-", "資料最後更新時間。"],
        ],
        [1600, 1650, 1150, 4960],
    )

    add_heading(doc, "三、Coupon 優惠券資料表", 1)
    add_body(doc, "Coupon 是優惠券管理的主資料表。每一筆 Coupon 代表賣家建立的一張優惠券，包含折扣方式、折扣值、最低消費、使用期間、發放上限與適用範圍。")
    add_table(
        doc,
        ["欄位", "型別建議", "鍵值", "說明"],
        [
            ["CouponID", "int", "PK", "優惠券編號，主鍵，自動遞增。CouponMember 會透過此欄位知道會員領取的是哪張券。"],
            ["SellerID", "int", "FK 欄位", "建立此優惠券的賣家 ID。此欄位對應 Seller.SellerID，表示一位賣家可以建立多張優惠券。"],
            ["Code", "varchar(100)", "-", "優惠券代碼，例如 SELLER100、NEWYEAR10。"],
            ["Name", "varchar(100)", "-", "優惠券名稱，例如滿千折百、全館九折。"],
            ["DiscountType", "varchar(30)", "-", "折扣類型，例如 Amount 代表固定金額折扣，Percent 代表百分比折扣。"],
            ["Value", "decimal(18,2)", "-", "折扣值。若 DiscountType 是 Amount，Value 可代表 100 元；若是 Percent，Value 可代表 10%。"],
            ["MinPurchase", "decimal(18,2)", "-", "最低消費金額，訂單金額達到門檻才可使用。"],
            ["StartTime", "datetime", "-", "優惠券開始可使用時間。"],
            ["EndTime", "datetime", "-", "優惠券結束時間，超過後不可使用。"],
            ["LimitCount", "int", "-", "優惠券可發放或可使用的總上限。"],
            ["UsedCount", "int", "-", "目前已使用數量，可用來檢查是否超過 LimitCount。"],
            ["ScopeType", "varchar(30)", "-", "適用範圍。All 表示全店可用，Category 表示指定分類可用，Product 表示指定商品可用。"],
            ["CategoryID", "int", "FK 欄位", "指定分類 ID。只有 ScopeType = Category 時需要填入；此文件不展開 Category 表。"],
            ["ProductID", "int", "FK 欄位", "指定商品 ID。只有 ScopeType = Product 時需要填入；此文件不展開 Product 表。"],
            ["Status", "varchar(30)", "-", "優惠券狀態，例如 Active、Inactive、Expired。"],
            ["CreatedAt", "datetime", "-", "資料建立時間。"],
            ["UpdatedAt", "datetime", "-", "資料最後更新時間。"],
        ],
        [1550, 1550, 1150, 5110],
    )

    add_heading(doc, "四、CouponMember 優惠券領取紀錄表", 1)
    add_body(doc, "CouponMember 用來記錄某位會員是否領取過某張優惠券，以及是否已經使用。它不是優惠券本身，而是會員與優惠券之間的領取及使用紀錄。")
    add_table(
        doc,
        ["欄位", "型別建議", "鍵值", "說明"],
        [
            ["CouponMemberID", "int", "PK", "優惠券領取紀錄編號，主鍵，自動遞增。"],
            ["CouponID", "int", "FK 欄位", "對應 Coupon.CouponID，表示這筆紀錄屬於哪一張優惠券。"],
            ["MemberID", "int", "FK 欄位", "領取優惠券的會員 ID。此文件不展開 Member 表，只保留欄位供未來會員系統串接。"],
            ["IsUsed", "bit", "-", "是否已使用。0 代表尚未使用，1 代表已使用。"],
            ["UsedTime", "datetime", "-", "優惠券實際使用時間，尚未使用時可為空。"],
            ["ReceivedTime", "datetime", "-", "會員領取優惠券的時間。"],
        ],
        [1600, 1650, 1150, 4960],
    )

    add_heading(doc, "五、SellerAnalytics 銷售分析統計表", 1)
    add_body(doc, "SellerAnalytics 用來保存賣家中心 Dashboard 與銷售分析頁需要顯示的統計數字，例如營收、訂單數、商品數、待出貨數與優惠券使用數。這張表可以視為可選但建議建立的統計表，讓 Dashboard 查詢時不必每次重新計算所有訂單與商品資料。")
    add_table(
        doc,
        ["欄位", "型別建議", "鍵值", "說明"],
        [
            ["AnalyticsID", "int", "PK", "統計資料編號，主鍵，自動遞增。"],
            ["SellerID", "int", "FK 欄位", "對應 Seller.SellerID，表示這筆統計資料屬於哪一位賣家。"],
            ["TotalRevenue", "decimal(18,2)", "-", "統計期間內的總營收，可顯示在 Dashboard 或銷售分析頁。"],
            ["OrderCount", "int", "-", "統計期間內的訂單數。"],
            ["ProductCount", "int", "-", "目前該賣家的商品數，可由商品資料統計後寫入。"],
            ["PendingShipmentCount", "int", "-", "待出貨訂單數，可提供賣家快速掌握出貨壓力。"],
            ["CouponUsedCount", "int", "-", "優惠券使用次數，可由 CouponMember 或訂單結帳紀錄統計後寫入。"],
            ["StatDate", "date", "-", "統計日期，例如每日一筆統計資料。"],
            ["CreatedAt", "datetime", "-", "資料建立時間。"],
            ["UpdatedAt", "datetime", "-", "資料最後更新時間。"],
        ],
        [1600, 1650, 1150, 4960],
    )

    doc.add_section(WD_SECTION.NEW_PAGE)
    add_heading(doc, "六、外鍵關係對照表", 1)
    add_body(doc, "以下是日後最需要對照的外鍵關係。注意：本文件只整理關係方向，不展開其他資料表的完整欄位。")
    add_table(
        doc,
        ["本資料表", "外鍵欄位", "未來對應來源", "關係意思", "是否在本文件展開"],
        [
            ["Seller", "MemberID", "Member.MemberID", "一個會員帳號可以對應一個賣家店鋪；用於登入後找到賣家資料。", "否，只保留 ID"],
            ["Coupon", "SellerID", "Seller.SellerID", "一位賣家可以建立多張優惠券；每張優惠券都屬於某位賣家。", "是，Seller 有整理"],
            ["Coupon", "CategoryID", "Category.CategoryID", "當 ScopeType = Category 時，優惠券只適用於指定分類。", "否，只保留 ID"],
            ["Coupon", "ProductID", "Product.ProductID", "當 ScopeType = Product 時，優惠券只適用於指定商品。", "否，只保留 ID"],
            ["CouponMember", "CouponID", "Coupon.CouponID", "一張優惠券可以被多位會員領取，因此會產生多筆 CouponMember 紀錄。", "是，Coupon 有整理"],
            ["CouponMember", "MemberID", "Member.MemberID", "一位會員可以領取多張優惠券；用於記錄誰領了券、是否已使用。", "否，只保留 ID"],
            ["SellerAnalytics", "SellerID", "Seller.SellerID", "一位賣家可以有多筆不同日期或期間的 Dashboard 統計資料。", "是，Seller 有整理"],
        ],
        [1350, 1500, 1850, 3500, 1160],
    )

    add_heading(doc, "七、關係方向簡圖", 1)
    add_body(doc, "用文字來看，可以把三張表的核心關係理解成下面這樣：")
    add_table(
        doc,
        ["關係", "解讀"],
        [
            ["Seller 1 -> 多 Coupon", "一個賣家可以建立多張優惠券，但一張優惠券只屬於一個賣家。"],
            ["Coupon 1 -> 多 CouponMember", "一張優惠券可以被多位會員領取，因此會產生多筆領取紀錄。"],
            ["Member 1 -> 多 CouponMember", "一位會員可以領取多張優惠券，但 Member 表不在本次文件中展開。"],
            ["Coupon.ScopeType -> CategoryID / ProductID", "ScopeType 決定優惠券適用範圍。若是分類券才看 CategoryID；若是商品券才看 ProductID。"],
            ["Seller 1 -> 多 SellerAnalytics", "一位賣家可以依日期或統計期間產生多筆 Dashboard / 銷售分析資料。"],
        ],
        [2600, 6760],
    )

    add_heading(doc, "八、欄位設計重點", 1)
    add_bullet(doc, "SellerID 是賣家中心最重要的核心 ID，用來判斷資料屬於哪一位賣家。")
    add_bullet(doc, "CouponID 是優惠券本身的主鍵，代表一張優惠券規則。")
    add_bullet(doc, "CouponMemberID 是會員領券紀錄的主鍵，代表某位會員和某張優惠券之間的一筆紀錄。")
    add_bullet(doc, "MemberID、CategoryID、ProductID 目前先只當欄位，不在本文件展開其他資料表。")
    add_bullet(doc, "ScopeType 可以讓 Coupon 同時支援全店、分類、商品三種優惠券，不必先新增 CouponProduct 或 CouponCategory 中介表。")
    add_bullet(doc, "SellerAnalytics 是 Dashboard / 銷售分析頁的統計表，可用 SellerID 區分不同賣家的營運數據。")

    add_heading(doc, "九、報告說法", 1)
    add_body(
        doc,
        "我的賣家中心資料庫主要建置 Seller、Coupon、CouponMember 三張核心表，另外新增 SellerAnalytics 作為 Dashboard 與銷售分析頁的統計資料表。Seller 負責賣家店鋪資料，Coupon 負責賣家建立的優惠券規則，CouponMember 負責記錄會員領取與使用優惠券的狀態，SellerAnalytics 則保存營收、訂單數、商品數、待出貨數與優惠券使用數等統計資料。"
        "在外鍵設計上，Coupon 透過 SellerID 連到 Seller，表示優惠券是由哪位賣家建立；CouponMember 透過 CouponID 連到 Coupon，表示會員領取的是哪張優惠券；SellerAnalytics 透過 SellerID 連到 Seller，表示統計資料屬於哪位賣家。"
        "其他像 MemberID、CategoryID、ProductID 先只保留欄位，未來需要串接會員、分類或商品資料時再接上其他組的資料表。"
    )

    doc.save(OUTPUT)


if __name__ == "__main__":
    build_document()
