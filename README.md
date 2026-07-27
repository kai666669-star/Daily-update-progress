# Daily Update Progress

This repository is used to sync daily Codex project progress between computers.

## Branches

- `main`: shared stable progress branch.
- `ispn`: daily progress from the ISPN computer or environment.
- `JK` / `KJ`: optional branches for other computers or environments.

For one person using three computers, keeping one branch per computer is useful while work may happen independently on each machine. When the same progress is confirmed, merge the active computer branch back into `main`.

## Daily Workflow

```powershell
git pull
# work with Codex
.\sync.ps1
```

On another computer:

```powershell
git clone https://github.com/kai666669-star/Daily-update-progress.git
```
