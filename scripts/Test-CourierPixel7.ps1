param(
    [Parameter(Mandatory = $true)][string]$FixtureFile,
    [string]$Serial = 'emulator-5554',
    [string]$Adb = 'C:\Users\edasu\AppData\Local\Android\Sdk\platform-tools\adb.exe',
    [int]$RestorePort = 5063
)
$ErrorActionPreference = 'Stop'
$workspace = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$output = Join-Path $workspace 'outputs/pixel7-ui-tests'
New-Item -ItemType Directory -Force -Path $output | Out-Null
if ($Serial -notmatch '^emulator-[0-9]+$') { throw 'This script only operates an emulator, never a physical phone.' }
$emulated = (& $Adb -s $Serial shell getprop ro.kernel.qemu | Out-String).Trim()
if ($emulated -ne '1') { throw 'An online Android emulator is required.' }
$fixtureJson = [IO.File]::ReadAllText((Resolve-Path -LiteralPath $FixtureFile).Path)
$fixture = $fixtureJson | ConvertFrom-Json
foreach ($role in @('adminEmail','courierEmail','producerEmail','customerEmail')) {
    if ($fixture.$role -notmatch '@pixel7\.test$') { throw 'Only a disposable Pixel7 DeviceFixture is supported.' }
}
if ([int]$fixture.port -lt 1024 -or [int]$fixture.port -gt 65535) { throw 'Invalid device test API port.' }
foreach ($apk in @('HomemadeFood-kurye-debug.apk','HomemadeFood-pixel7-test.apk')) {
    & $Adb -s $Serial install -r (Join-Path $workspace "outputs/$apk")
    if ($LASTEXITCODE -ne 0) { throw 'Failed to install test application.' }
}
$encoded = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($fixtureJson))
try {
    & $Adb -s $Serial shell input keyevent KEYCODE_WAKEUP
    & $Adb -s $Serial shell input keyevent KEYCODE_MENU
    & $Adb -s $Serial reverse tcp:5062 ("tcp:" + $fixture.port)
    $results = & $Adb -s $Serial shell am instrument -w -r -e class com.homemadefood.app.ExternalDeliveryInstrumentedTest -e fixture $encoded com.homemadefood.app.test/androidx.test.runner.AndroidJUnitRunner 2>&1
    $results | Tee-Object -FilePath (Join-Path $output 'instrumentation-results.txt')
    $joined = $results | Out-String
    if ($joined -notmatch 'OK \(11 tests\)' -or $joined -match 'FAILURES!!!|INSTRUMENTATION_FAILED') {
        throw 'Pixel7 courier UI checks failed; inspect the instrumentation result file.'
    }
} finally {
    $fixtureJson = $null; $fixture = $null; $encoded = $null
    $screenshots = & $Adb -s $Serial shell ls '/sdcard/Android/data/com.homemadefood.app/files/pixel7-*.png' 2>$null
    foreach ($screenshot in $screenshots) {
        $remotePath = ([string]$screenshot).Trim()
        if ($remotePath -match '^/sdcard/Android/data/com\.homemadefood\.app/files/pixel7-[a-z-]+\.png$') {
            & $Adb -s $Serial pull $remotePath $output | Out-Null
        }
    }
    & $Adb -s $Serial reverse tcp:5062 ("tcp:" + $RestorePort)
}
