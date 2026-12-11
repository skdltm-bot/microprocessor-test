$ErrorActionPreference = 'Continue'
$report = Join-Path $PSScriptRoot ('board-diagnostics-' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '.txt')
'SM9 motor/Text LCD read-only diagnostic report' | Out-File -LiteralPath $report -Encoding UTF8
function Add-Report([string]$value) {
    $value | Out-File -LiteralPath $report -Append -Encoding UTF8
}
function Read-Adb([string]$title, [string[]]$command, [string]$filter = '') {
    Add-Report "`r`n=== $title ==="
    $lines = @(& $script:adb -s $script:serial @command 2>&1 | ForEach-Object { $_.ToString() })
    Add-Report ('adb exit code: ' + $LASTEXITCODE)
    if ($filter) {
        $lines = @($lines | Select-String -Pattern $filter | Select-Object -Last 100 | ForEach-Object { $_.ToString() })
    }
    if ($lines.Count -eq 0) { Add-Report '(no matching output)' }
    else { Add-Report ($lines -join "`r`n") }
}

$candidates = @()
$found = Get-Command adb.exe -ErrorAction SilentlyContinue
if ($found) { $candidates += $found.Source }
foreach ($sdk in @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT, "$env:LOCALAPPDATA\Android\Sdk_new", "$env:LOCALAPPDATA\Android\Sdk")) {
    if ($sdk) { $candidates += Join-Path $sdk 'platform-tools\adb.exe' }
}
foreach ($directory in @((Get-Location).Path, $PSScriptRoot, (Split-Path -Parent $PSScriptRoot))) {
    $properties = Join-Path $directory 'local.properties'
    if (Test-Path -LiteralPath $properties) {
        $sdkLine = Get-Content -LiteralPath $properties -Encoding UTF8 | Where-Object { $_ -match '^sdk\.dir=' } | Select-Object -First 1
        if ($sdkLine) {
            $sdkValue = $sdkLine.Substring(8).Replace('\:', ':').Replace('\\', '\')
            $candidates += Join-Path $sdkValue 'platform-tools\adb.exe'
        }
    }
}
$script:adb = $candidates | Where-Object { Test-Path -LiteralPath $_ -PathType Leaf } | Select-Object -First 1
if (-not $script:adb) {
    Add-Report 'ADB NOT FOUND. Run from the Android project folder or install Android SDK platform-tools.'
    Write-Host 'ADB NOT FOUND. Send this report:' $report
    exit 1
}
Add-Report ('ADB: ' + $script:adb)
$deviceLines = @(& $script:adb devices -l 2>&1 | ForEach-Object { $_.ToString() })
Add-Report ($deviceLines -join "`r`n")
$connected = @($deviceLines | Where-Object { $_ -match '^\S+\s+device(?:\s|$)' })
if ($connected.Count -ne 1) {
    Add-Report 'Expected exactly one authorized Android device. Check USB/debug authorization and rerun.'
    Write-Host 'Device not ready. Send this report:' $report
    exit 2
}
$script:serial = ($connected[0] -split '\s+')[0]
Read-Adb 'Android version' @('shell','getprop','ro.build.version.release')
Read-Adb 'Kernel' @('shell','uname','-a')
Read-Adb 'ADB shell identity' @('shell','id')
Read-Adb 'App version' @('shell','dumpsys','package','com.example.monster_game') 'versionCode|versionName|codePath|userId'
Read-Adb 'Device files' @('shell','ls','-l','/dev/sm9s5422_step','/dev/sm9s5422_motor','/dev/sm9s5422_textlcd','/dev/sm9s5422_led','/dev/sm9s5422_segment','/dev/sm9s5422_piezo')
Read-Adb 'Loaded modules' @('shell','cat','/proc/modules')
Read-Adb 'Kernel hardware errors' @('shell','dmesg') 'gpio|motor|step|textlcd|lcd|pin|request|busy|fail|denied'
Read-Adb 'GPIO ownership (may require an already-root shell)' @('shell','cat','/sys/kernel/debug/gpio')
Read-Adb 'App hardware logs' @('logcat','-d','-t','250','-s','RescueBoard:I','RescueFND:I','RescueInput:I','AndroidRuntime:E','*:S')
Read-Adb 'ADC4 current sample' @('shell','cat','/sys/devices/12d10000.adc/iio:device0/in_voltage4_raw')
Add-Report "`r`nEnd. No modules, permissions, app installation, GPIO output or power settings were changed."
Write-Host ''
Write-Host 'DONE. Send the generated text report:'
Write-Host $report
