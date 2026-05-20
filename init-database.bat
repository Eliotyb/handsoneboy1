@echo off
chcp 65001 >nul
echo ============================================================
echo           脉动商城 - 数据库初始化工具
echo ============================================================
echo.

:: 检查MySQL是否在PATH中
where mysql >nul 2>nul
if %errorlevel% neq 0 (
    echo [错误] 未找到MySQL命令，请确保：
    echo   1. MySQL已安装
    echo   2. MySQL的bin目录已添加到系统PATH环境变量
    echo.
    echo   常见MySQL安装路径：
    echo   - C:\Program Files\MySQL\MySQL Server 8.0\bin
    echo   - C:\xampp\mysql\bin
    echo.
    pause
    exit /b 1
)

echo [步骤 1/3] 检查数据库连接...
mysql -u root -p123456 -e "SELECT 1" >nul 2>nul
if %errorlevel% neq 0 (
    echo [警告] 无法连接到数据库，请检查：
    echo   - MySQL服务是否已启动？
    echo   - 用户名/密码是否正确 (root/123456)
    echo.
    choice /C YN /M "是否继续尝试初始化"
    if errorlevel 2 exit /b 1
)

echo [✓] 数据库连接成功！
echo.

echo [步骤 2/3] 执行SQL初始化脚本...
echo 正在创建表结构并插入示例数据...
echo.

:: 执行SQL脚本（使用完整路径）
pushd "%~dp0..\src\main\resources\db"
mysql -u root -p123456 community_groupon < init_new_tables.sql 2>&1
popd

if %errorlevel% equ 0 (
    echo.
    echo [✓] SQL脚本执行成功！
) else (
    echo.
    echo [✗] SQL脚本执行失败，请检查上面的错误信息
    pause
    exit /b 1
)

echo.
echo [步骤 3/3] 验证数据...
echo.
mysql -u root -p123456 community_groupon -e "
SELECT 
  '数据统计' AS '项目',
  (SELECT COUNT(*) FROM favorite) AS '收藏记录',
  (SELECT COUNT(*) FROM coupon WHERE status='available') AS '可用优惠券',
  (SELECT COUNT(*) FROM wallet) AS '钱包账户',
  (SELECT COUNT(*) FROM cart) AS '购物车商品';
"

echo.
echo ============================================================
echo              🎉 数据库初始化完成！
echo ============================================================
echo.
echo 现在你可以：
echo   1. 启动后端服务：cd backend && mvn spring-boot:run
echo   2. 启动前端服务：cd frontend && npm run dev
echo   3. 访问：http://localhost:5173/mobile/profile
echo.
echo 测试账号：
echo   - 管理员：admin / 123456
echo   - 普通用户：user1 / 123456 (ID=2)
echo.
pause
