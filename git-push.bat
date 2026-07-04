@echo off
echo MP3 Converter Git Push Script
echo ==============================

REM 提示用户输入GitHub Personal Access Token
set /p token=请输入你的GitHub Personal Access Token:

echo 配置Git...
git config user.name "LCYang0420"
git config user.email "lcy0420@example.com"

REM 更新远程仓库URL使用token
git remote set-url origin https://%token%@github.com/LCYang0420/Frist-repository.git

echo 推送到GitHub...
git push -u origin master

if %errorlevel% equ 0 (
    echo ✅ 代码已成功推送到GitHub！
) else (
    echo ❌ 推送失败，请检查token是否有效或网络连接
    echo.
    echo 你也可以手动执行以下命令：
    echo git remote set-url origin https://你的token@github.com/LCYang0420/Frist-repository.git
    echo git push -u origin master
)