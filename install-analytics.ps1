$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
function Write-Text($path,$text) {
    [System.IO.File]::WriteAllText((Join-Path $PSScriptRoot $path), $text, [System.Text.UTF8Encoding]::new($false))
}
$pom = Get-Content pom.xml -Raw
if ($pom -notmatch '<module>analytics-service</module>') {
    if ($pom -notmatch '</modules>') { throw 'Parent modules section not found' }
    $pom = $pom.Replace('</modules>', '<module>analytics-service</module></modules>')
    Write-Text 'pom.xml' $pom
}
$p = 'order-query-service/pom.xml'
$pom = Get-Content $p -Raw
if ($pom -notmatch '<artifactId>spring-kafka</artifactId>') {
    $pom = $pom.Replace('</dependencies>', '<dependency><groupId>org.springframework.kafka</groupId><artifactId>spring-kafka</artifactId></dependency></dependencies>')
    Write-Text $p $pom
}
$p = 'order-query-service/src/main/resources/application.properties'
$props = Get-Content $p -Raw
if ($props -notmatch 'order-kafka-publisher.mode') {
    $props += "`r`naxon.eventhandling.processors.order-kafka-publisher.mode=tracking`r`nspring.kafka.bootstrap-servers=`${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}`r`nspring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer`r`nspring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer`r`n"
    Write-Text $p $props
}
$p = 'gateway-service/src/main/resources/application.properties'
$props = Get-Content $p -Raw
if ($props -notmatch 'lb://analytics-service') {
    $props += "`r`nspring.cloud.gateway.routes[6].id=analytics-service`r`nspring.cloud.gateway.routes[6].uri=lb://analytics-service`r`nspring.cloud.gateway.routes[6].predicates[0]=Path=/api/analytics,/api/analytics/**`r`nspring.cloud.gateway.routes[6].predicates[1]=Method=GET`r`n"
    Write-Text $p $props
}
if (Test-Path .gitignore) {
    $ignore=Get-Content .gitignore -Raw
    if ($ignore -notmatch 'kafka-streams-state/') { Write-Text '.gitignore' ($ignore + "`r`nkafka-streams-state/`r`n") }
}
Write-Host 'Analytics module and dependencies added. Existing Guava fix preserved.' -ForegroundColor Green
