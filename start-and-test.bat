@echo off
chcp 65001 >nul
title 脉动商城 - 一键启动测试系统
color 0A

echo ══════════════════════════════════════════════════════════
echo           🚀 脉动商城 - 自动化启动与测试系统
echo ══════════════════════════════════════════════════════════
echo.

:: 检查Node.js
echo [1/6] 检查开发环境...
node --version >nul 2>nul
if %errorlevel% neq 0 (
    echo [❌] 未检测到Node.js，请先安装Node.js
    pause
    exit /b 1
)
echo [✓] Node.js 已安装

:: 检查Java
java -version >nul 2>&1 | findstr "version" >nul
if %errorlevel% neq 0 (
    echo [❌] 未检测到Java，请先安装JDK 17+
    pause
    exit /b 1
)
echo [✓] Java 已安装

:: 检查Maven
mvn -version >nul 2>&1 | findstr "Apache Maven" >nul
if %errorlevel% neq 0 (
    echo [⚠] 未检测到Maven，尝试使用Maven Wrapper...
)

echo.
echo [2/6] 初始化数据库...
mysql -u root -p123456 community_groupon < backend\src\main\resources\db\init_new_tables.sql 2>nul
if %errorlevel% equ 0 (
    echo [✓] 数据库初始化成功
) else (
    echo [ℹ] 数据库初始化跳过（表可能已存在，或MySQL未启动）
    echo     后端启动时会自动初始化
)

echo.
echo [3/6] 安装前端依赖（如需要）...
if not exist "frontend\node_modules" (
    echo 正在执行 npm install...
    cd frontend
    call npm install
    cd ..
) else (
    echo [✓] 前端依赖已就绪
)

echo.
echo [4/6] 编译后端项目（首次较慢）...
cd backend
call mvn clean compile -DskipTests -q
if %errorlevel% neq 0 (
    echo [❌] 后端编译失败！
    cd ..
    pause
    exit /b 1
)
echo [✓] 后端编译成功
cd ..

echo.
echo ══════════════════════════════════════════════════════════
echo                    🎯 启动服务中...
echo ══════════════════════════════════════════════════════════
echo.

:: 启动后端（新窗口）
echo [5/6] 启动后端服务 (端口:8081)...
start "脉动商城-后端服务" cmd /k "cd backend && mvn spring-boot:run"

:: 等待后端启动
echo ⏳ 等待后端服务启动 (约15秒)...
timeout /t 15 /nobreak >nul

:: 启动前端（新窗口）
echo [6/6] 启动前端开发服务器 (端口:5173)...
start "脉动商城-前端服务" cmd /k "cd frontend && npm run dev"

echo.
echo ══════════════════════════════════════════════════════════
echo              ✨ 启动完成！正在打开浏览器...
echo ══════════════════════════════════════════════════════════
echo.

:: 等待前端启动
timeout /t 8 /nobreak >nul

:: 打开浏览器
start http://localhost:5173/mobile/profile

echo.
echo 📍 服务地址：
echo    前端：http://localhost:5173
echo    后端：http://localhost:8081
echo.
echo 🔑 测试账号：
echo    管理员：admin / 123456
echo    用户：user1 / 123456
echo.
echo 📋 测试清单：
echo    □ 手机端首页：http://localhost:5173/mobile/home
echo    □ 秒杀活动：http://localhost:5173/mobile/seckill
echo    □ 购物车：http://localhost:5173/mobile/cart
echo    □ 个人中心：http://localhost:5173/mobile/profile
echo    □ 我的收藏：http://localhost:5173/mobile/favorites
echo    □ 优惠券中心：http://localhost:5173/mobile/coupons
echo    □ 系统设置：http://localhost:5173/mobile/settings
echo    □ VIP会员：http://localhost:5173/mobile/vip
echo    □ 订单管理：http://localhost:5173/mobile/orders
echo    ────────────────────────────────────────
echo    □ PC后台：http://localhost:5173/dashboard
echo    □ 商品管理：http://localhost:5173/products
echo    □ 秒杀管理：http://localhost:5173/seckill-activities
echo    □ 订单管理：http://localhost:5173/orders
echo    □ 用户管理：http://localhost:5173/users
echo    □ 系统设置：http://localhost:5173/system-settings
echo.
echo 💡 提示：按任意键显示API测试命令...
pause >nul

echo.
echo ══════════════════════════════════════════════════════════
echo               🔍 API接口快速测试
echo ══════════════════════════════════════════════════════════
echo.
echo 测试用户信息：
curl http://localhost:8081/api/users/info?userId=2
echo.
echo 测试购物车：
curl http://localhost:8081/api/cart?userId=2
echo.
echo 测试钱包余额：
curl http://localhost:8081/api/wallet/balance?userId=2
echo.
echo 测试收藏夹：
curl http://localhost:8081/api/favorites?userId=2
echo.
echo 测试优惠券：
curl http://localhost:8081/api/coupons?userId=2
echo.
echo 测试秒杀活动列表：
curl http://localhost:8081/api/seckill/activities
echo.

pause
