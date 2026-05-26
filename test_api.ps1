# Login and test API with token
try {
    $loginBody = @{username='monitor';password='123456'} | ConvertTo-Json
    $login = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $loginBody -ContentType 'application/json'
    Write-Output "Login response: $($login | ConvertTo-Json -Depth 3)"
    $token = $login.data.token
    Write-Output "Token: $token"
    Write-Output "---"
    
    # Test with token
    $headers = @{Authorization="Bearer $token"}
    $r = Invoke-RestMethod -Uri 'http://localhost:8080/api/monitor/approved-plans' -Method Get -Headers $headers
    Write-Output "Monitor API SUCCESS"
    Write-Output ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Output "Error: $($_.Exception.Message)"
    if ($_.Exception.Response) {
        Write-Output "Status: $($_.Exception.Response.StatusCode.value__)"
    }
}
