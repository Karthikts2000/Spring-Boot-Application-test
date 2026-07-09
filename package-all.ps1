$env:JAVA_HOME = "C:\zulu21.50.19-ca-jdk21.0.11-win_x64"
$env:Path = "$env:JAVA_HOME\bin;C:\apache-maven-3.9.9\bin;$env:Path"
$services = @("eureka-server","api-gateway","auth-service","department-service","employee-service","payroll-service","leave-service","notification-service")
foreach ($s in $services) {
  mvn -B -q -f "C:\SpringBoot\$s\pom.xml" clean package -DskipTests 2>&1 | Out-File "C:\SpringBoot\$s\package.log"
  $jar = Get-ChildItem "C:\SpringBoot\$s\target\*.jar" -ErrorAction SilentlyContinue | Where-Object { $_.Name -notlike "*sources*" -and $_.Name -notlike "*.original" } | Select-Object -First 1
  if ($jar) { "OK $s -> $($jar.Name)" } else { "FAIL $s (exit $LASTEXITCODE)" }
}
