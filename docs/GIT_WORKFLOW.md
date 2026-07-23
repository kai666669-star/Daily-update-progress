# Git 工作流程與操作手冊

## 1. 第一次設定

確認 Git 身分：

```bash
git config --global user.name "你的 GitHub 名稱"
git config --global user.email "你的 GitHub Email"
```

複製專案並切換到整合分支：

```bash
git clone https://github.com/kai666669-star/Proj-JK.git
cd Proj-JK
git switch develop
git pull origin develop
```

## 2. 開始一項工作

先在 GitHub 建立 Issue，寫清楚目的、負責人及驗收條件。

```bash
git switch develop
git pull origin develop
git switch -c feature/A-short-description
```

將 `A` 換成自己的代號，將 `short-description` 換成簡短工作名稱。

## 3. 查看與提交變更

```bash
git status
git diff
git add <本次相關檔案>
git diff --staged
git commit -m "feat(member): 完成會員登入流程"
```

只加入本次工作相關檔案。不要在不確定內容時直接使用 `git add .`。

第一次推送新分支：

```bash
git push -u origin feature/A-short-description
```

同一分支後續推送：

```bash
git push
```

## 4. 建立 Pull Request

前往 GitHub，建立：

```text
base: develop ← compare: feature/A-short-description
```

填寫 PR 範本、連結 Issue，並邀請至少一名組員 Review。

## 5. 回應 Review

需要修改時，仍在原功能分支調整：

```bash
git switch feature/A-short-description
git add <修改檔案>
git commit -m "fix(member): 依審查意見修正驗證流程"
git push
```

Push 後 PR 會自動更新，不需要重新建立 PR。

## 6. 合併後同步

確認 PR 已合併後：

```bash
git switch develop
git pull origin develop
git branch -d feature/A-short-description
```

刪除遠端分支可在 GitHub PR 頁面點選 **Delete branch**。

## 7. 同步 develop 並處理衝突

功能分支開發期間若 `develop` 已更新：

```bash
git switch develop
git pull origin develop
git switch feature/A-short-description
git merge develop
```

發生衝突時：

1. 執行 `git status` 查看衝突檔案。
2. 與該檔案負責人確認保留內容。
3. 編輯並移除衝突標記。
4. 重新執行測試。
5. 執行以下指令完成合併：

```bash
git add <已處理的衝突檔案>
git commit
git push
```

不要直接刪除不理解的另一方內容。

## 8. 取消尚未提交的變更

先查看狀態：

```bash
git status
git diff
```

取消單一檔案尚未暫存的修改：

```bash
git restore <檔案>
```

取消暫存但保留檔案修改：

```bash
git restore --staged <檔案>
```

這些操作可能丟失內容，執行前必須確認檔案範圍。

## 9. 建立穩定版本

整合測試通過後，D 建立 `develop → main` PR。合併後：

```bash
git switch main
git pull origin main
git tag -a v0.1.0 -m "第一階段穩定版本"
git push origin v0.1.0
```

版本建議：

- `v0.1.0`：第一個可整合展示版本
- `v0.2.0`：新增一批功能
- `v0.2.1`：修正該版本問題

## 10. 每日自我檢查

開始工作：

```bash
git switch develop
git pull origin develop
git switch <自己的功能分支>
git merge develop
```

結束工作：

```bash
git status
git diff
git add <相關檔案>
git commit -m "類型(範圍): 說明"
git push
```

## 11. GitHub 管理員設定

在 GitHub 的 **Settings → Branches / Rules** 對 `main` 與 `develop` 設定：

- Require a pull request before merging
- Require at least 1 approval
- Dismiss stale approvals when new commits are pushed
- Require conversation resolution before merging
- Block force pushes
- Block branch deletion

`main` 原則上只接受 `develop` 提出的階段性 PR。

