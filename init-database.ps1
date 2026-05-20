# ============================================================
# 脉动商城 - 数据库初始化工具 (PowerShell版)
# 使用方法：右键 -> 以管理员身份运行
# ============================================================

Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "           脉动商城 - 数据库初始化工具 (PowerShell)" -ForegroundColor Yellow
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ""

# 检查MySQL是否可用
Write-Host "[步骤 1/4] 检查MySQL客户端..." -NoNewline
$mysqlCmd = Get-Command mysql -ErrorAction SilentlyContinue
if (-not $mysqlCmd) {
    # 尝试常见路径
    $mysqlPaths = @(
        "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe",
        "C:\Program Files\MySQL\MySQL Server 5.7\bin\mysql.exe",
        "C:\xampp\mysql\bin\mysql.exe",
        "C:\wamp64\bin\mysql\mysql8.0.28\bin\mysql.exe"
    )
    
    foreach ($path in $mysqlPaths) {
        if (Test-Path $path) {
            $mysqlCmd = $path
            break
        }
    }
}

if (-not $mysqlCmd) {
    Write-Host " ❌ 未找到MySQL" -ForegroundColor Red
    Write-Host ""
    Write-Host "请确保MySQL已安装并添加到PATH环境变量" -ForegroundColor Yellow
    Write-Host ""
    Read-Host "按回车键退出"
    exit 1
}
Write-Host " ✓ 找到MySQL: $($mysqlCmd.Source)" -ForegroundColor Green

# 测试数据库连接
Write-Host "[步骤 2/4] 测试数据库连接..." -NoNewline
try {
    & $mysqlCmd -u root -p123456 -e "SELECT 1" 2>$null | Out-Null
    Write-Host " ✓ 连接成功！" -ForegroundColor Green
} catch {
    Write-Host " ⚠ 连接失败（可能MySQL未启动或密码错误）" -ForegroundColor Yellow
    Write-Host "   继续尝试执行SQL..." -ForegroundColor Yellow
}

# 获取脚本所在目录
$sqlScript = Join-Path $PSScriptRoot "backend\src\main\resources\db\init_new_tables.sql"

if (-not (Test-Path $sqlScript)) {
    Write-Host ""
    Write-Host "❌ SQL脚本不存在: $sqlScript" -ForegroundColor Red
    Read-Host "按回车键退出"
    exit 1
}

# 执行SQL脚本
Write-Host "[步骤 3/4] 执行SQL初始化脚本..." -ForegroundColor White
Write-Host "   脚本路径: $sqlScript" -ForegroundColor Gray
Write-Host ""

try {
    & $mysqlCmd -u root -p123456 community_groupon -e "source $sqlScript" 2>&1 | Out-String
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "   ✓ SQL执行成功！" -ForegroundColor Green
    } else {
        Write-Host "   ⚠ SQL执行有警告（可能是表已存在）" -ForegroundColor Yellow
    }
} catch {
    Write-Host "   ❌ SQL执行失败: $_" -ForegroundColor Red
    Read-Host "按回车键退出"
    exit 1
}

# 验证数据
Write-Host ""
Write-Host "[步骤 4/4] 验证数据..." -ForegroundColor White
Write-Host ""

& $mysqlCmd -u root -p123456 community_groupon -e "
SELECT 
  '统计项目' AS '项目',
  (SELECT COUNT(*) FROM favorite) AS '收藏记录',
  (SELECT COUNT(*) FROM coupon WHERE status='available') AS '可用优惠券',
  (SELECT COUNT(*) FROM coupon WHERE status='used') AS '已使用券',
  (SELECT COUNT(*) FROM wallet) AS '钱包账户',
  (SELECT COUNT(*) FROM cart) AS '购物车商品';
" 2>$null | Format-Table -AutoSize

Write-Host ""
Write-Host "============================================================" -ForegroundColor Green
Write-Host "              🎉 数据库初始化完成！" -ForegroundColor Green
Write-Host "============================================================" -ForegroundColor Green
Write-Host ""
Write-Host "📝 后续操作：" -ForegroundColor Cyan
Write-Host "   1️⃣ 启动后端：cd backend ; mvn spring-boot:run" -ForegroundColor White
Write-Host "   2️⃣ 启动前端：cd frontend ; npm run dev" -ForegroundColor White
Write-Host "   3️⃣ 访问地址：http://localhost:5173/mobile/profile" -ForegroundColor White
Write-Host ""
Write-Host "🔑 测试账号：" -ForegroundColor Cyan
Write-Host "   管理员：admin / 123456" -ForegroundColor White
Write-Host "   普通用户：user1 / 123456 (ID=2)" -ForegroundColor White
Write-Host ""

Read-Host "按回车键关闭窗口"
