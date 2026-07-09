<#
  EMS - stop the entire stack started by start-all.ps1.

  Stops every EMS service JVM (java.exe running a jar under C:\SpringBoot\...\target)
  and the MySQL server from C:\mysql-8.4.5-winx64 (graceful shutdown, then force).

  Usage:   powershell -ExecutionPolicy Bypass -File .\stop-all.ps1
#>

$MYSQL_HOME = "C:\mysql-8.4.5-winx64"
$ROOT       = "C:\SpringBoot"

Write-Host "=== EMS stop-all ===" -ForegroundColor Cyan

# ---- 1) Stop EMS service JVMs ----
$javas = Get-CimInstance Win32_Process -Filter "Name='java.exe'" -ErrorAction SilentlyContinue |
    Where-Object { $_.CommandLine -and $_.CommandLine -match [regex]::Escape($ROOT) -and $_.CommandLine -match "target" }

if ($javas) {
    foreach ($p in $javas) {
        # Extract the service folder name from the command line for a friendly log.
        $svc = if ($p.CommandLine -match "SpringBoot\\([^\\]+)\\target") { $Matches[1] } else { "service" }
        Write-Host "  stopping $svc (java PID $($p.ProcessId))"
        Stop-Process -Id $p.ProcessId -Force -ErrorAction SilentlyContinue
    }
} else {
    Write-Host "  no EMS service JVMs found running"
}

# ---- 2) Stop MySQL ----
$mysqld = Get-CimInstance Win32_Process -Filter "Name='mysqld.exe'" -ErrorAction SilentlyContinue |
    Where-Object { $_.CommandLine -and $_.CommandLine -match "mysql-8.4.5-winx64" }

if ($mysqld) {
    Write-Host "  shutting down MySQL (graceful)..."
    & "$MYSQL_HOME\bin\mysqladmin.exe" -u root -proot shutdown 2>$null
    Start-Sleep -Seconds 3
    # Force-kill any mysqld still lingering.
    Get-CimInstance Win32_Process -Filter "Name='mysqld.exe'" -ErrorAction SilentlyContinue |
        Where-Object { $_.CommandLine -and $_.CommandLine -match "mysql-8.4.5-winx64" } |
        ForEach-Object { Write-Host "  force-stopping mysqld PID $($_.ProcessId)"; Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
} else {
    Write-Host "  MySQL (this instance) not running"
}

Write-Host "`n=== EMS stopped ===" -ForegroundColor Cyan
