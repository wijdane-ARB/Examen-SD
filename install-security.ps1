$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$modules = @('gateway-service','analytics-service','customer-command-service','customer-query-service','inventory-command-service','inventory-query-service','order-command-service','order-query-service')
$utf8 = New-Object System.Text.UTF8Encoding($false)
foreach ($m in $modules) {
    $pom = Join-Path $PWD "$m/pom.xml"
    $s = [IO.File]::ReadAllText($pom)
    if ($s -notmatch 'spring-boot-starter-oauth2-resource-server') {
        $s = $s.Replace('<dependencies>', '<dependencies><dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-oauth2-resource-server</artifactId></dependency>')
        [IO.File]::WriteAllText($pom,$s,$utf8)
    }
    $props = Join-Path $PWD "$m/src/main/resources/application.properties"
    $s = [IO.File]::ReadAllText($props)
    if ($s -notmatch 'spring.security.oauth2.resourceserver.jwt.issuer-uri') {
        $s += "`r`n" + @'
spring.security.oauth2.resourceserver.jwt.issuer-uri=${KEYCLOAK_ISSUER:http://localhost:8180/realms/examen-sd}
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=${KEYCLOAK_JWKS:http://localhost:8180/realms/examen-sd/protocol/openid-connect/certs}
'@ + "`r`n"
        [IO.File]::WriteAllText($props,$s,$utf8)
    }
    Write-Host "Secured $m"
}
