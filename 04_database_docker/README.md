# dino-go MSSQL Docker 執行環境

此目錄目前只啟動 SQL Server 2022 Developer Edition 容器，不會自動建立任何專案資料庫，也不會自動執行建表 SQL。

> Developer Edition 僅供開發與測試，不可當正式商用環境。

## 路徑會影響資料庫嗎？

`compose.yaml` 放在 `D:\專題\04_database_docker` 不會影響 SQL Server 的連線方式、功能或資料庫名稱。執行 Docker 指令時進入這個目錄即可。

本設定使用 Docker named volume `dino-go-sqlserver-data`：

- `compose.yaml` 只是啟動設定檔。
- SQL Server 實際資料由 Docker 管理，不會直接寫在此目錄。
- 日後再移動 `compose.yaml` 不會自動搬移或刪除 named volume。
- 把專案檔放到 D 槽，不等於 Docker 的 images、containers 和 volumes 也改存 D 槽。

若目的是節省 C 槽空間，需在安裝 Docker Desktop 時設定 WSL data root，或安裝後於 Docker Desktop 支援的設定中搬移 disk image location；不要手動搬移 Docker 的 VHDX 檔案。

## 第一次啟動

需先安裝 Docker Desktop，使用 Linux containers，並預留至少 2 GB RAM 給 SQL Server。

在 PowerShell 執行：

```powershell
Set-Location 'D:\專題\04_database_docker'
Copy-Item .env.example .env
notepad .env
docker compose pull
docker compose up -d
docker compose ps
```

在 `.env` 設定一組未曾使用於其他服務的 `MSSQL_SA_PASSWORD`。此密碼不可提交到 Git，也不應分享給一般組員。

啟動後只會有 SQL Server 系統資料庫，專案資料庫等 dino-go 名稱、ERD 與 migration 順序定案後再建立。

## 目前的連線限制

`.env.example` 預設 `MSSQL_BIND_IP=127.0.0.1`，因此只有 Docker 主機本身能連線：

```text
Server: localhost,1433
Authentication: SQL Server Authentication
Login: sa
```

專案資料庫尚未建立時，不建議先對區網公開 1433，也不要讓組員共用 `sa`。

日後要讓組員連線時，再同時完成：

1. 建立正式專案資料庫。
2. 建立非 `sa` 的開發帳號與最小必要權限。
3. 將 `MSSQL_BIND_IP` 改為主機區網 IP 或 `0.0.0.0`。
4. Windows 防火牆只允許區網或私有 VPN 網段連入。
5. 不要將 TCP 1433 直接 port-forward 到公網。

## 日常操作

```powershell
# 啟動
docker compose up -d

# 停止，保留 named volume
docker compose stop

# 查看狀態與 log
docker compose ps
docker compose logs --tail 100 database

# 刪除容器，但保留 named volume
docker compose down
```

`docker compose down -v` 會同時刪除 `dino-go-sqlserver-data` 與其內所有資料，日後有專案資料後不要隨意執行。

## 官方參考

- [Docker：Volumes](https://docs.docker.com/engine/storage/volumes/)
- [Docker Desktop：Settings and disk image location](https://docs.docker.com/desktop/settings-and-maintenance/settings/)
- [Microsoft：Configure SQL Server containers](https://learn.microsoft.com/sql/linux/containers/configure)
