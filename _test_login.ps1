$body = '{"email":"admin@appdatban.com","password":"admin123"}'
try {
    $r = Invoke-WebRequest -Uri 'http://localhost/backend/login.php' -Method POST -ContentType 'application/json' -Body $body -TimeoutSec 10 -UseBasicParsing
    Write-Output ("STATUS: " + $r.StatusCode)
    Write-Output ("BODY: " + $r.Content)
} catch {
    Write-Output ("ERROR: " + $_.Exception.Message)
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        Write-Output ("RESPONSE: " + $reader.ReadToEnd())
    }
}
