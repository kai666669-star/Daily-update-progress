# Git 協作規範

## A–F Git 責任

| 組員 | Git 重點責任 |
|---|---|
| A | 儲存庫管理、分支規則、權限與機密資訊檢查 |
| B | 共用介面變更紀錄、跨模組影響確認 |
| C | 前端整合 PR、畫面與操作測試證據 |
| D | `develop` 整合、版本標籤與展示版本管理 |
| E | 版本化檔案順序與結構變更紀錄 |
| F | Issue／PR 文件、測試清單與 Release Notes |

Git 工作仍由每位組員親自完成；上述是額外的維護責任，不代表由單一組員代替全組操作。

## 分支命名

```text
feature/A-short-description
fix/C-cart-quantity
hotfix/login-error
docs/git-workflow
```

- 使用小寫英文及連字號。
- 功能與一般修正應包含組員代號。
- 一個分支只處理一個 Issue。

## Commit 訊息

格式：

```text
類型(範圍): 簡短說明
```

常用類型：

- `feat`：新增功能
- `fix`：修正問題
- `docs`：文件修改
- `test`：測試調整
- `refactor`：重構但不改變功能
- `chore`：設定或維護工作

範例：

```text
feat(member): 完成會員登入流程
fix(cart): 修正重複加入商品
docs(git): 更新分支操作說明
test(order): 補充訂單流程測試
```

避免使用 `修改`、`update`、`final`、`完成` 等無法判斷內容的訊息。

## Pull Request 規則

- PR 原則上合併至 `develop`，不得直接將功能分支合併至 `main`。
- 填寫完整 PR 範本並連結 Issue。
- 至少指定一名 Reviewer。
- 跨模組變更需邀請受影響模組的組員 Review。
- 新增 Commit 後必須重新確認測試結果。
- 通過後使用 **Squash and merge**。
- 合併後刪除遠端功能分支。

## Review 配對建議

- A ↔ F：權限、安全、通知與文件
- B ↔ C：商品資料與購物操作整合
- D ↔ E：訂單流程、版本與結構變更

## 禁止事項

- 禁止直接 Push 至 `main`。
- 禁止共用 GitHub 帳號。
- 禁止提交密碼、Token、API Key 或正式連線資訊。
- 禁止對共用分支執行 `git push --force`。
- 禁止未溝通就改寫其他人的 Commit 歷史。
- 禁止把多個不相關工作放在同一個 PR。
- 不理解影響時，禁止使用 `git reset --hard` 或強制刪除分支。

