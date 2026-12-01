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

function Test-Json {
    param([string]$Name, [int]$Expected, [string]$Url, [scriptblock]$Assertion)
    try {
        $response = Invoke-WebRequest -Uri $Url -Method Get -UseBasicParsing -ErrorAction Stop
        $actual = [int]$response.StatusCode
        $body = $response.Content | ConvertFrom-Json
        $pass = ($actual -eq $Expected) -and (& $Assertion $body)
    } catch {
        $actual = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
        $pass = $false
    }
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
$results += Test-Status "Explicit positive quantity" 400 "$BaseUrl/api/invoice?quantity=%2B5&price=250&discount=100"
$results += Test-Status "Explicit positive price" 400 "$BaseUrl/api/invoice?quantity=5&price=%2B250&discount=100"
$results += Test-Status "Explicit positive discount" 400 "$BaseUrl/api/invoice?quantity=5&price=250&discount=%2B100"
$results += Test-Status "Three decimal measurement quantity" 400 "$BaseUrl/api/invoice?quantity=2.500&price=250&discount=100&unit=kg"
$results += Test-Json "Default unit compatibility" 200 "$BaseUrl/api/invoice?quantity=5&price=250&discount=100" { param($body) $body.unit -eq "pcs" -and $body.quantity -eq 5 }
$results += Test-Json "Integer pieces" 200 "$BaseUrl/api/invoice?quantity=5&price=250&discount=100&unit=pcs" { param($body) $body.unit -eq "pcs" -and $body.quantity -eq 5 }
$results += Test-Status "Fractional pieces rejected" 400 "$BaseUrl/api/invoice?quantity=5.5&price=250&discount=100&unit=pcs"
$results += Test-Json "Decimal kilograms" 200 "$BaseUrl/api/invoice?quantity=2.50&price=250&discount=100&unit=kg" { param($body) $body.unit -eq "kg" -and $body.quantity -eq 2.5 -and $body.subtotal -eq 625.00 }
$results += Test-Json "Decimal grams" 200 "$BaseUrl/api/invoice?quantity=2.50&price=250&discount=100&unit=g" { param($body) $body.unit -eq "g" -and $body.quantity -eq 2.5 }
$results += Test-Json "Decimal pounds" 200 "$BaseUrl/api/invoice?quantity=2.50&price=250&discount=100&unit=lb" { param($body) $body.unit -eq "lb" -and $body.quantity -eq 2.5 }
$results += Test-Json "Decimal litres" 200 "$BaseUrl/api/invoice?quantity=2.50&price=250&discount=100&unit=L" { param($body) $body.unit -eq "L" -and $body.quantity -eq 2.5 }
$results += Test-Status "Invalid unit" 400 "$BaseUrl/api/invoice?quantity=5&price=250&discount=100&unit=box"

if ($results -contains $false) { exit 1 }
