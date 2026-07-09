<#
  EMS - start the entire stack natively (no Docker).

  Order: MySQL -> Eureka (wait healthy) -> business/auth services -> API Gateway.
  Idempotent: a service already listening on its port is skipped.
  Per-process logs are written to .\run-logs\<name>.out.log / .err.log

  Usage:   powershell -ExecutionPolicy Bypass -File .\start-all.ps1
#>

# ---- Configurable tool locations ----
$JAVA_HOME  = "C:\zulu21.50.19-ca-jdk21.0.11-win_x64"
$MYSQL_HOME = "C:\mysql-8.4.5-winx64"
$ROOT       = "C:\SpringBoot"

$JAVA   = "$JAVA_HOME\bin\java.exe"
$LOGDIR = "$ROOT\run-logs"
New-Item -ItemType Directory -Force -Path $LOGDIR | Out-Null

# ---- helpers ----
function Test-Port([int]$p) {
    (Test-NetConnection -ComputerName 127.0.0.1 -Port $p -WarningAction SilentlyContinue).TcpTestSucceeded
}

function Wait-Health([string]$name, [int]$port, [int]$maxTries = 60) {
    for ($i = 0; $i -lt $maxTries; $i++) {
        try {
            if ((Invoke-RestMethod "http://localhost:$port/actuator/health" -TimeoutSec 2).status -eq "UP") {
                Write-Host "    $name is UP" -ForegroundColor Green; return $true
            }
        } catch {}
        Start-Sleep -Seconds 2
    }
    Write-Host "    WARNING: $name did not report UP within timeout (check run-logs\$name.err.log)" -ForegroundColor Yellow
    return $false
}

function Start-Jar([string]$name, [string]$dir, [int]$port, [string]$xmx = "360m") {
    if (Test-Port $port) { Write-Host "    [$name] port $port already in use - skipping" -ForegroundColor DarkYellow; return }
    $jar = Get-ChildItem "$ROOT\$dir\target\*.jar" -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -notlike "*.original" -and $_.Name -notlike "*sources*" -and $_.Name -notlike "*javadoc*" } |
        Select-Object -First 1
    if (-not $jar) { Write-Host "    [$name] JAR not found in $dir\target - run package-all.ps1 first" -ForegroundColor Red; return }
    Start-Process -FilePath $JAVA `
        -ArgumentList @("-Xmx$xmx", "-jar", $jar.FullName) `
        -WindowStyle Hidden `
        -RedirectStandardOutput "$LOGDIR\$name.out.log" `
        -RedirectStandardError  "$LOGDIR\$name.err.log" | Out-Null
    Write-Host "    [$name] launched on port $port"
}

Write-Host "=== EMS start-all ===" -ForegroundColor Cyan
if (-not (Test-Path $JAVA))  { Write-Host "JDK 21 not found at $JAVA_HOME" -ForegroundColor Red; exit 1 }

# ---- 1) MySQL ----
Write-Host "[1/4] MySQL..."
if (Test-Port 3306) {
    Write-Host "    MySQL already running on 3306"
} else {
    $freshInit = $false
    if (-not (Test-Path "$MYSQL_HOME\data\mysql")) {
        Write-Host "    initializing data dir (insecure)..."
        & "$MYSQL_HOME\bin\mysqld.exe" --initialize-insecure --datadir="$MYSQL_HOME\data" 2>$null
        $freshInit = $true
    }
    Start-Process -FilePath "$MYSQL_HOME\bin\mysqld.exe" `
        -ArgumentList @("--datadir=$MYSQL_HOME\data") `
        -WindowStyle Hidden `
        -RedirectStandardOutput "$LOGDIR\mysql.out.log" `
        -RedirectStandardError  "$LOGDIR\mysql.err.log" | Out-Null
    for ($i = 0; $i -lt 30; $i++) { if (Test-Port 3306) { break }; Start-Sleep -Seconds 1 }
    if ($freshInit) {
        # Set the root password to 'root' to match service configs (only on first init).
        & "$MYSQL_HOME\bin\mysql.exe" -u root --skip-password `
            -e "ALTER USER 'root'@'localhost' IDENTIFIED BY 'root'; FLUSH PRIVILEGES;" 2>$null
    }
    Write-Host "    MySQL started"
}

# ---- 2) Eureka ----
Write-Host "[2/4] Eureka server..."
Start-Jar "eureka-server" "eureka-server" 8763 "320m"
Wait-Health "eureka-server" 8763 | Out-Null

# ---- 3) Business + auth services ----
Write-Host "[3/4] Business services..."
Start-Jar "auth-service"         "auth-service"         8081
Start-Jar "department-service"   "department-service"   8083
Start-Jar "employee-service"     "employee-service"     8082
Start-Jar "payroll-service"      "payroll-service"      8084
Start-Jar "leave-service"        "leave-service"        8085
Start-Jar "notification-service" "notification-service" 8086

# ---- 4) Gateway ----
Write-Host "[4/4] API Gateway..."
Start-Jar "api-gateway" "api-gateway" 8080 "320m"

# ---- readiness summary ----
Write-Host "`nWaiting for services to report healthy..."
$svc = [ordered]@{ "auth"=8081; "department"=8083; "employee"=8082; "payroll"=8084; "leave"=8085; "notification"=8086; "api-gateway"=8080 }
foreach ($k in $svc.Keys) { Wait-Health $k $svc[$k] 60 | Out-Null }

Write-Host "`n=== EMS is up ===" -ForegroundColor Cyan
Write-Host "  Eureka dashboard : http://localhost:8763"
Write-Host "  API Gateway      : http://localhost:8080  (single entry point, /api/**)"
Write-Host "  Swagger (example): http://localhost:8081/swagger-ui.html"
Write-Host "  Default admin    : admin / Admin@123"
Write-Host "  Logs             : $LOGDIR"
Write-Host "  Stop everything  : powershell -ExecutionPolicy Bypass -File .\stop-all.ps1"
