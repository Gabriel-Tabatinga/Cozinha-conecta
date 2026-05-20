# Código backend

\code\back\cozinhaconecta

mvn clean install

mvn spring-boot:run


Teste para as mesas

# -------------------------------
# Configurações iniciais
# -------------------------------
$apiUrlLogin = "http://localhost:9090/auth/login"
$apiUrlMesas = "http://localhost:9090/api/mesas"

# Credenciais do ADMIN
$cred = @{
    username = "ADMIN"
    password = "ADMIN123"
} | ConvertTo-Json

# -------------------------------
# 1️⃣ Login e obtenção do token
# -------------------------------
Write-Host "Fazendo login..."
$loginResponse = Invoke-RestMethod -Uri $apiUrlLogin -Method Post -Body $cred -ContentType "application/json"
$token = $loginResponse.token
Write-Host "Token obtido:" $token
Write-Host ""

# -------------------------------
# 2️⃣ Criar mesas
# -------------------------------
$mesasParaCriar = @(
    @{ numero = "1"; status = "LIVRE"; capacidade = 4 },
    @{ numero = "2"; status = "LIVRE"; capacidade = 2 },
    @{ numero = "3"; status = "OCUPADA"; capacidade = 6 },
    @{ numero = "4"; status = "LIVRE"; capacidade = 4 }
)

foreach ($mesa in $mesasParaCriar) {
    $mesaJson = $mesa | ConvertTo-Json
    try {
        $response = Invoke-RestMethod -Uri $apiUrlMesas -Method Post -Body $mesaJson -ContentType "application/json" -Headers @{ Authorization = "Bearer $token" }
        Write-Host "Mesa criada:" $response.numero
    } catch {
        Write-Host "Erro ao criar mesa $($mesa.numero): $($_.Exception.Message)"
    }
}
Write-Host ""

# -------------------------------
# 3️⃣ Listar mesas
# -------------------------------
Write-Host "Listando mesas cadastradas..."
try {
    $mesas = Invoke-RestMethod -Uri $apiUrlMesas -Method Get -Headers @{ Authorization = "Bearer $token" }
    $mesas | ConvertTo-Json -Depth 3 | Write-Host
} catch {
    Write-Host "Erro ao listar mesas: $($_.Exception.Message)"
}
