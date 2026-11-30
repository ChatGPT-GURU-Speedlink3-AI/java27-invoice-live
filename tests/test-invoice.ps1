param(
    [string]$BaseUrl = "http://127.0.0.1:8080"
)

function Test-Status {
    param([string]$Name, [int]$Expected, [string]$Url)
    try {
        $response = Invoke-WebRequest -Uri $Url -Method Get -UseBasicParsing -ErrorAction Stop
        $actual = [int]$response.StatusCode
    } catch {
        $errorResponse = $_.Exception.Response
        $actual = if ($null -ne $errorResponse) { [int]$errorResponse.StatusCode } else { 0 }
    }
    $pass = $actual -eq $Expected
    Write-Host ("{0}: {1} (expected {2}, got {3})" -f $Name, $(if ($pass) {"PASS"} else {"FAIL"}), $Expected, $actual)
    return $pass
}

$results = @()
$results += Test-Status "Frontend load" 200 "$BaseUrl/"
$results += Test-Status "Health endpoint" 200 "$BaseUrl/health"
$results += Test-Status "Valid invoice" 200 "$BaseUrl/api/invoice?quantity=5&price=250&discount=100"
$results += Test-Status "Negative quantity" 400 "$BaseUrl/api/invoice?quantity=-1&price=250&discount=100"
$results += Test-Status "Negative price" 400 "$BaseUrl/api/invoice?quantity=5&price=-250&discount=100"
$results += Test-Status "Negative discount" 400 "$BaseUrl/api/invoice?quantity=5&price=250&discount=-100"
$results += Test-Status "Discount exceeds subtotal" 400 "$BaseUrl/api/invoice?quantity=5&price=250&discount=1300"
$results += Test-Status "Missing input" 400 "$BaseUrl/api/invoice?quantity=5&price=250"
$results += Test-Status "Invalid numeric input" 400 "$BaseUrl/api/invoice?quantity=abc&price=250&discount=100"

if ($results -contains $false) { exit 1 }
