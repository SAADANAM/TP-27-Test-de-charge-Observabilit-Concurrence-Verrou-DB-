param(
  [int]$BookId = 1,
  [int]$RequestCount = 50
)

$TargetPorts = @(8081, 8083, 8084)

Write-Host "== Load Test Started =="
Write-Host "BookId=$BookId Requests=$RequestCount"
Write-Host "TargetPorts=$($TargetPorts -join ',')"
Write-Host ""

$jobList = @()

for ($i=1; $i -le $RequestCount; $i++) {
  $selectedPort = $TargetPorts[$i % 3]
  $targetUrl = "http://localhost:$selectedPort/api/books/$BookId/borrow"

  $jobList += Start-Job -ScriptBlock {
    param($u, $p)
    try {
      $response = Invoke-WebRequest -Uri $u -Method POST -UseBasicParsing
      [PSCustomObject]@{ Port=$p; Status=$response.StatusCode; Body=$response.Content }
    } catch {
      if ($_.Exception.Response -ne $null) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        $streamReader = New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $streamReader.ReadToEnd()
        [PSCustomObject]@{ Port=$p; Status=$statusCode; Body=$responseBody }
      } else {
        [PSCustomObject]@{ Port=$p; Status=-1; Body=$_.Exception.Message }
      }
    }
  } -ArgumentList $targetUrl, $selectedPort
}

$testResults = $jobList | Wait-Job | Receive-Job
$jobList | Remove-Job

$successCount  = ($testResults | Where-Object {$_.Status -eq 200}).Count
$conflictCount = ($testResults | Where-Object {$_.Status -eq 409}).Count
$otherCount    = $RequestCount - $successCount - $conflictCount

Write-Host "== Test Results =="
Write-Host "Success (200):  $successCount"
Write-Host "Conflict (409): $conflictCount"
Write-Host "Other:          $otherCount"