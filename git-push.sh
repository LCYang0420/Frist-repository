#!/bin/bash

echo "MP3 Converter Git Push Script"
echo "================================"

# 提示用户输入GitHub Personal Access Token
read -p "请输入你的GitHub Personal Access Token: " token

# 配置Git使用token
echo "Configuring Git..."
git config user.name "LCYang0420"
git config user.email "lcy0420@example.com"

# 更新远程仓库URL使用token
git remote set-url origin https://${token}@github.com/LCYang0420/Frist-repository.git

echo "Pushing to GitHub..."
git push -u origin master

if [ $? -eq 0 ]; then
    echo "✅ 代码已成功推送到GitHub！"
else
    echo "❌ 推送失败，请检查token是否有效或网络连接"
fi