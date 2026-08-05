# E 賣家中心 VS Code 專案

這個專案依照 `E賣家中心_初學者作業流程.md` 建立，採用前後端分離：

- `backend/`：Spring Boot、Spring Data JPA、Hibernate、Spring AI
- `frontend/`：Vue 3、Vite、Axios
- `.vscode/`：VS Code 工作區設定與建議外掛

## 建議開發順序

1. 先確認 SQL Server 已有 `member`、`category`、`product` 等共用表。
2. 參考 `docs/sql/e_seller_center_schema.sql` 建立 E 模組資料表。
3. 在 `backend/src/main/resources/application.yml` 設定資料庫連線環境變數。
4. 從 `Coupon` 的 Entity、Repository、Service、Controller 開始測 API。
5. 啟動 `frontend` 並串接優惠券列表、新增、啟用、停用。
6. 後續再補上真實訂單統計與 Spring AI 分析。

## 用 VS Code 開啟

可以直接開啟 `E賣家中心.code-workspace`，裡面已經把根目錄、後端與前端分成三個工作區資料夾。

## 後端啟動

```powershell
cd backend
mvn spring-boot:run
```

常用環境變數：

```powershell
$env:DB_URL="jdbc:sqlserver://localhost:1433;databaseName=dinogo;encrypt=true;trustServerCertificate=true"
$env:DB_USERNAME="sa"
$env:DB_PASSWORD="your_password"
$env:OPENAI_API_KEY="your_openai_api_key"
```

## 前端啟動

```powershell
cd frontend
npm install
npm run dev
```

前端預設透過 Vite proxy 呼叫後端 `http://localhost:8080`。

## 最小展示 API

- `GET /api/seller/coupons?sellerId=1`
- `POST /api/seller/coupons?sellerId=1`
- `PATCH /api/seller/coupons/{couponId}/activate?sellerId=1`
- `PATCH /api/seller/coupons/{couponId}/disable?sellerId=1`
- `GET /api/seller/ai-sales-analysis/latest?sellerId=1`
- `POST /api/seller/ai-sales-analysis/generate?sellerId=1`
