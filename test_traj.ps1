try {
    $login = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body '{"username":"monitor","password":"123456"}' -ContentType 'application/json'
    $token = $login.data.token
    
    $completed = Invoke-RestMethod -Uri 'http://localhost:8080/api/monitor/completed-plans' -Headers @{Authorization="Bearer $token"}
    Write-Output "Completed count: $($completed.data.Count)"
    
    if ($completed.data.Count -gt 0) {
        $planId = $completed.data[0].planId
        Write-Output "Testing trajectory for planId=$planId..."
        $traj = Invoke-RestMethod -Uri "http://localhost:8080/api/monitor/$planId/trajectory" -Headers @{Authorization="Bearer $token"}
        Write-Output "Trajectory points: $($traj.data.Count)"
        if ($traj.data -is [array] -and $traj.data.Count -gt 0) {
            $p = $traj.data[0]
            Write-Output "Fields: $($p.PSObject.Properties.Name -join ', ')"
            Write-Output "First: lng=$($p.longitude) lat=$($p.latitude) h=$($p.height) s=$($p.speed) b=$($p.battery)"
        }
    }
    
    # Also test plans 14, 15
    Write-Output "---"
    Write-Output "Testing trajectory for planId=14..."
    $traj2 = Invoke-RestMethod -Uri "http://localhost:8080/api/monitor/14/trajectory" -Headers @{Authorization="Bearer $token"}
    Write-Output "Plan 14 points: $($traj2.data.Count)"
    
    Write-Output "Testing trajectory for planId=15..."
    $traj3 = Invoke-RestMethod -Uri "http://localhost:8080/api/monitor/15/trajectory" -Headers @{Authorization="Bearer $token"}
    Write-Output "Plan 15 points: $($traj3.data.Count)"
    
} catch {
    Write-Output "Error: $($_.Exception.Message)"
    try {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        Write-Output "Body: $($reader.ReadToEnd())"
    } catch {}
}
