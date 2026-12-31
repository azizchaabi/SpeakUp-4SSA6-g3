$secret = Read-Host "Client Secret de apiGateway"
$password = Read-Host "Mot de passe de ahmed et amine"
$tokenUrl = "http://localhost:8080/realms/SpeakUp/protocol/openid-connect/token"
$api = "http://localhost:8888/api/evaluations"

function Get-Token($user) {
    (Invoke-RestMethod -Method Post -Uri $tokenUrl -Body @{
        grant_type = "password"; client_id = "apiGateway"; client_secret = $secret
        username = $user; password = $password }).access_token
}

function Test-Call($label, $expected, $method, $url, $token) {
    $options = @("-s", "-o", "NUL", "-w", "%{http_code}", "-X", $method)
    if ($token) { $options += @("-H", "Authorization: Bearer $token") }
    $code = curl.exe @options $url
    Write-Host "$label : $code (attendu $expected)"
}

$admin = Get-Token "ahmed"
$user = Get-Token "amine"
Test-Call "Sans token, GET" 401 "GET" $api $null
Test-Call "amine (user), GET" 200 "GET" $api $user
Test-Call "amine (user), DELETE" 403 "DELETE" "$api/999999" $user
Test-Call "ahmed (admin), GET" 200 "GET" $api $admin
Test-Call "ahmed (admin), DELETE id inexistant" 404 "DELETE" "$api/999999" $admin

Write-Host "--- Acces direct au microservice (8082) ---"
$direct = "http://localhost:8082/api/evaluations"
Test-Call "Sans token, GET" 401 "GET" $direct $null
Test-Call "amine (user), GET" 200 "GET" $direct $user
Test-Call "amine (user), DELETE" 403 "DELETE" "$direct/999999" $user
Test-Call "ahmed (admin), DELETE id inexistant" 404 "DELETE" "$direct/999999" $admin
