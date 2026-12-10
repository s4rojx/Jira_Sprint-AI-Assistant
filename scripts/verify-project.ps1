param(
  [string]$ResultFile = "docs/TEST_RESULTS_LOCAL.md"
)

$ErrorActionPreference = 'Stop'
$started = Get-Date
$results = [System.Collections.Generic.List[string]]::new()

function Run-Step([string]$label, [string]$command, [string]$workingDirectory) {
  Push-Location $workingDirectory
  try {
    & powershell.exe -NoProfile -Command $command
    if ($LASTEXITCODE -ne 0) { throw "$label failed with exit code $LASTEXITCODE" }
    $script:results.Add("| $label | `$command` | PASS |")
  } catch {
    $script:results.Add("| $label | `$command` | FAIL: $($_.Exception.Message) |")
    throw
  } finally { Pop-Location }
}

$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
try {
  Run-Step 'Frontend tests' 'npm test -- --run' (Join-Path $root 'src/main/frontend')
  Run-Step 'Frontend build' 'npm run build' (Join-Path $root 'src/main/frontend')
  Run-Step 'Backend tests' 'mvn clean test -B' $root
} finally {
  $elapsed = ((Get-Date) - $started).ToString('hh\:mm\:ss')
  $content = @("# Local verification", "", "Generated: $(Get-Date -Format o)", "Duration: $elapsed", "", "| Check | Command | Result |", "|---|---|---|") + $results
  Set-Content -Path (Join-Path $root $ResultFile) -Value $content -Encoding utf8
}
