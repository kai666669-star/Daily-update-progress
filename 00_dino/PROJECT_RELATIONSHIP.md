# DINO 專案結構關係說明

這份文件依照目前專案目錄與主要檔案整理，說明各層之間的彼此關係，方便你在後續開發時知道哪些檔案負責什麼。

## 1. 專案整體架構

DINO 是一個以 Spring Boot 為核心的 Java 後端專案，現在已經擴充出一個前後端分離的電商平台雛形。

整體流程可以概念化為：

- 前端頁面在 `src/main/resources/static/index.html`
- 前端透過 JavaScript 呼叫後端 REST API
- 後端 Controller 接收請求
- Service 負責商業邏輯
- Domain 負責資料模型
- `application.yaml` 作為全域設定
- `pom.xml` 管理依賴與專案組建

---

## 2. 根目錄責任

### `pom.xml`
- Maven 專案入口
- 管理 Spring Boot、JPA、Security、H2、測試依賴
- 決定專案如何編譯與執行

### `compose.yaml`
- Docker Compose 設定檔
- 主要用來協助啟動外部容器服務

### `HELP.md`
- Spring Boot / Maven 使用說明補充文件

### `mvnw` / `mvnw.cmd`
- Maven Wrapper
- 不用全域安裝 Maven，也可以直接用這個執行器

---

## 3. `src/main/java` 主要程式關係

### `DinoApplication.java`
- 專案啟動入口
- 使用 `@SpringBootApplication`
- 讓整個 Spring Boot 應用程式開始執行

### `config/`
- 放系統設定類別
- 例如 `SecurityConfig.java`
- 負責設定安全規則、跨域、授權入口等

### `controller/`
- 放 API 控制器
- 例如 `ShopController.java`
- 負責接收前端請求，轉交給 Service

### `service/`
- 放商業邏輯
- 例如 `ShopService.java`
- 負責商品列表、加入購物車、結帳計算

### `domain/`
- 放資料模型（DTO / Record）
- 例如：
  - `Product.java`：商品資料
  - `CartItem.java`：購物車商品項目
  - `OrderRequest.java`：下單請求
  - `OrderResponse.java`：下單回覆

這幾個資料類別是前後端傳遞資料的契約。

---

## 4. `src/main/resources` 資源關係

### `application.yaml`
- 應用程式設定檔
- 設定專案名稱、資料來源、Server Port、H2 設定等
- 也會影響整個 Spring Boot 啟動行為

### `static/`
- 放靜態前端檔案
- 目前主要是 `index.html`
- 前端頁面直接由 Spring Boot 提供

### `templates/`
- Thymeleaf 模板資料夾
- 目前是空的，代表目前前端是以靜態頁面方式啟動

---

## 5. 前後端關係圖

```text
Browser
  ↓
index.html
  ↓ (fetch / ajax)
ShopController
  ↓
ShopService
  ↓
Product / CartItem / OrderRequest / OrderResponse
```

### 各層角色說明

1. `index.html`
   - 使用前端 JavaScript
   - 透過 `/api/products`、`/api/cart`、`/api/checkout` 呼叫後端

2. `ShopController`
   - 讓前端資料對應到後端 API 路徑
   - 例如 GET、POST 請求

3. `ShopService`
   - 實際控制商業流程
   - 與購物車、商品目錄、結帳計算關聯

4. `domain` 資料模型
   - 定義前端與後端交換資料的格式

---

## 6. 測試結構關係

### `src/test/java/com/dinogo/dino/`
- 放測試類別
- 目前主要是：
  - `DinoApplicationTests.java`
  - `ShopControllerTest.java`

### 測試角色
- `DinoApplicationTests.java`
  - 檢查 Spring Boot 應用程式是否能正常啟動

- `ShopControllerTest.java`
  - 驗證商店邏輯是否可被呼叫與執行

---

## 7. 哪些檔案最重要

如果你要維持一個「最小可運行版」電商專案，最值得保留的是：

- `pom.xml`
- `application.yaml`
- `DinoApplication.java`
- `SecurityConfig.java`
- `ShopController.java`
- `ShopService.java`
- `Product.java`
- `CartItem.java`
- `OrderRequest.java`
- `OrderResponse.java`
- `index.html`

---

## 8. 檔案間的關係總結

- `pom.xml` 決定專案依賴與建置方式
- `DinoApplication.java` 啟動整個 app
- `application.yaml` 設定系統參數
- `SecurityConfig.java` 控制 API 是否可被前端直接訪問
- `ShopController.java` 暴露 API 路由
- `ShopService.java` 處理商業邏輯
- `domain/` 定義資料結構
- `static/index.html` 作為前端展示 UI
- `test/` 用來驗證程式是否運作正常

---

## 9. 建議你後續的開發路徑

你現在的架構已經很清楚：

- 前端：HTML + JavaScript
- 後端：Spring Boot Controller / Service / Domain
- 資料：目前用記憶體模擬商品內容
- 目標：之後可再接資料庫、會員登入、訂單系統

如果你未來要升級成正式電商平台，可以在這個架構上延伸：

- `Entity + Repository`：資料庫化
- `User`、`Order`、`Payment` 類別：會員與訂單系統
- `Admin`：後台管理頁面
- `JWT / OAuth`：身份驗證

---

## 10. 結論

這個專案的核心關係可以用一句話概括：

> 前端頁面透過 API 呼叫 Controller，Controller 交給 Service 處理商業邏輯，Service 使用 Domain 資料模型回應前端，而 `pom.xml` 與 `application.yaml` 則是整個專案的建置與啟動基礎。
