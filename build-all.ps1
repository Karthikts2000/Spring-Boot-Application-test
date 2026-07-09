$ErrorActionPreference = "Continue"
$env:JAVA_HOME = "C:\zulu21.50.19-ca-jdk21.0.11-win_x64"
$env:Path = "$env:JAVA_HOME\bin;C:\apache-maven-3.9.9\bin;$env:Path"
$services = @("eureka-server","api-gateway","auth-service","department-service","employee-service","payroll-service","leave-service","notification-service")
$log = "C:\SpringBoot\build-results.txt"
"BUILD RUN $(Get-Date -Format o)" | Out-File $log
foreach ($s in $services) {
  $dir = "C:\SpringBoot\$s"
  "=== BUILDING $s ===" | Tee-Object -FilePath $log -Append
  mvn -B -q -f "$dir\pom.xml" clean test 2>&1 | Out-File "$dir\build.log"
  $code = $LASTEXITCODE
  if ($code -eq 0) { "RESULT ${s}: SUCCESS" | Tee-Object -FilePath $log -Append }
  else { "RESULT ${s}: FAILED (exit $code)" | Tee-Object -FilePath $log -Append }
}
"BUILD RUN COMPLETE $(Get-Date -Format o)" | Tee-Object -FilePath $log -Append
