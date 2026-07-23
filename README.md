# Proj-JK

六人專題 Git 協作儲存庫。

本階段只建立 Git／GitHub 工作流程，不包含功能程式碼或資料庫內容。

## 分支用途

- `main`：穩定、可展示版本，不直接開發。
- `develop`：日常整合與測試版本。
- `feature/<組員>-<工作>`：功能分支，例如 `feature/A-member-login`。
- `fix/<組員>-<問題>`：一般錯誤修正。
- `hotfix/<問題>`：已發布版本的緊急修正。
- `docs/<主題>`：文件調整。

標準合併方向：

```text
feature / fix → develop → main
```

## 第一次開始

```bash
git clone https://github.com/kai666669-star/Proj-JK.git
cd Proj-JK
git switch develop
git pull origin develop
```

## 每項工作的基本流程

1. 在 GitHub 建立 Issue。
2. 從最新 `develop` 建立自己的分支。
3. 小範圍 Commit 並 Push。
4. 建立指向 `develop` 的 Pull Request。
5. 至少由一名組員 Review。
6. 通過後以 Squash and merge 合併。
7. 刪除完成的功能分支並同步 `develop`。

完整操作方式請閱讀 [Git 工作流程](docs/GIT_WORKFLOW.md)。

提交與 PR 規則請閱讀 [協作規範](CONTRIBUTING.md)。
