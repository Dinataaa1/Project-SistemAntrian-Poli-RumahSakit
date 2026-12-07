$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$work = Join-Path ([System.IO.Path]::GetTempPath()) ('hospital-regression-' + [guid]::NewGuid().ToString('N'))
$classes = Join-Path $work 'classes'
$regressionDb = Join-Path $work 'regression.db'
$crudDb = Join-Path $work 'master-crud.db'
$patientRegistrationDb = Join-Path $work 'patient-registration.db'
$medicalRecordDb = Join-Path $work 'medical-record.db'
$audioMonitorDb = Join-Path $work 'audio-monitor.db'
$audioMonitorLog = Join-Path $work 'audio-monitor-diagnostics.log'
$libraryPath = (Join-Path $root 'lib\*')
$javaFxRoot = $env:JAVA_FX_HOME
if ([string]::IsNullOrWhiteSpace($javaFxRoot)) {
    throw 'JAVA_FX_HOME belum diatur. Atur ke folder root JavaFX SDK (folder yang berisi subfolder lib).'
}
$javaFxLib = Join-Path $javaFxRoot 'lib'
if (-not (Test-Path -LiteralPath (Join-Path $javaFxLib 'javafx.controls.jar'))) {
    throw "JavaFX SDK tidak ditemukan di '$javaFxLib'. Atur JAVA_FX_HOME ke folder root SDK."
}

$javac = $null
$java = $null
if (-not [string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
    $candidateJavac = Join-Path $env:JAVA_HOME 'bin\javac.exe'
    $candidateJava = Join-Path $env:JAVA_HOME 'bin\java.exe'
    if ((Test-Path -LiteralPath $candidateJavac) -and (Test-Path -LiteralPath $candidateJava)) {
        $javac = $candidateJavac
        $java = $candidateJava
    }
}
if (-not $javac) {
    $javacCommand = Get-Command 'javac.exe' -ErrorAction SilentlyContinue
    $javaCommand = Get-Command 'java.exe' -ErrorAction SilentlyContinue
    if ($javacCommand) { $javac = $javacCommand.Source }
    if ($javaCommand) { $java = $javaCommand.Source }
}
if (-not $javac -or -not $java) { throw 'JDK tidak ditemukan. Atur JAVA_HOME atau tambahkan javac dan java ke PATH.' }

if (Test-Path -LiteralPath $work) { throw "Test work folder already exists; inspect it before running: $work" }
New-Item -ItemType Directory -Path $classes -Force | Out-Null

$sources = Get-ChildItem (Join-Path $root 'src') -Recurse -Filter '*.java' |
    ForEach-Object { $_.FullName }
$sources += Join-Path $PSScriptRoot 'RegressionTests.java'
$sources += Join-Path $PSScriptRoot 'MasterCrudTests.java'
$sources += Join-Path $PSScriptRoot 'PatientRegistrationTests.java'
$sources += Join-Path $PSScriptRoot 'TicketDisplayTests.java'
$sources += Join-Path $PSScriptRoot 'MedicalRecordTests.java'
$sources += Join-Path $PSScriptRoot 'view\AudioMonitorTests.java'

if (Test-Path -LiteralPath $javaFxLib) {
    & $javac -encoding UTF-8 --module-path $javaFxLib --add-modules javafx.controls,javafx.fxml `
        -cp $libraryPath -d $classes $sources
} else {
    $sources = $sources | Where-Object { $_ -notmatch '[\\/]view[\\/]' -and $_ -notmatch '[\\/]Main\.java$' }
    & $javac -encoding UTF-8 -cp $libraryPath -d $classes $sources
}
if ($LASTEXITCODE -ne 0) { throw "javac failed with exit code $LASTEXITCODE" }

$viewOutput = Join-Path $classes 'view'
New-Item -ItemType Directory -Path $viewOutput -Force | Out-Null
Copy-Item -LiteralPath (Join-Path $root 'src\view\Tampilan.fxml') -Destination $viewOutput -Force
Copy-Item -LiteralPath (Join-Path $root 'src\view\MonitorAntrian.fxml') -Destination $viewOutput -Force
Copy-Item -LiteralPath (Join-Path $root 'src\view\RiwayatPemeriksaan.fxml') -Destination $viewOutput -Force

if (Test-Path -LiteralPath $javaFxLib) {
    & $java "-Drumahsakit.db.path=$regressionDb" --module-path $javaFxLib --add-modules javafx.controls,javafx.fxml `
        -cp "$classes;$libraryPath" RegressionTests
} else {
    & $java "-Drumahsakit.db.path=$regressionDb" -cp "$classes;$libraryPath" RegressionTests
}
if ($LASTEXITCODE -ne 0) { throw "Regression tests failed with exit code $LASTEXITCODE" }

if (Test-Path -LiteralPath $javaFxLib) {
    & $java "-Drumahsakit.db.path=$crudDb" --module-path $javaFxLib --add-modules javafx.controls,javafx.fxml `
        -cp "$classes;$libraryPath" MasterCrudTests
} else {
    & $java "-Drumahsakit.db.path=$crudDb" -cp "$classes;$libraryPath" MasterCrudTests
}
if ($LASTEXITCODE -ne 0) { throw "Master CRUD tests failed with exit code $LASTEXITCODE" }

if (Test-Path -LiteralPath $javaFxLib) {
    & $java "-Drumahsakit.db.path=$patientRegistrationDb" --module-path $javaFxLib --add-modules javafx.controls,javafx.fxml `
        -cp "$classes;$libraryPath" PatientRegistrationTests
} else {
    & $java "-Drumahsakit.db.path=$patientRegistrationDb" -cp "$classes;$libraryPath" PatientRegistrationTests
}
if ($LASTEXITCODE -ne 0) { throw "Patient registration tests failed with exit code $LASTEXITCODE" }

if (Test-Path -LiteralPath $javaFxLib) {
    & $java --module-path $javaFxLib --add-modules javafx.controls,javafx.fxml `
        -cp "$classes;$libraryPath" TicketDisplayTests
} else {
    & $java -cp "$classes;$libraryPath" TicketDisplayTests
}
if ($LASTEXITCODE -ne 0) { throw "Ticket display tests failed with exit code $LASTEXITCODE" }

if (Test-Path -LiteralPath $javaFxLib) {
    & $java "-Drumahsakit.db.path=$medicalRecordDb" --module-path $javaFxLib --add-modules javafx.controls,javafx.fxml `
        -cp "$classes;$libraryPath" MedicalRecordTests
} else {
    & $java "-Drumahsakit.db.path=$medicalRecordDb" -cp "$classes;$libraryPath" MedicalRecordTests
}
if ($LASTEXITCODE -ne 0) { throw "Medical record tests failed with exit code $LASTEXITCODE" }

if (Test-Path -LiteralPath $javaFxLib) {
    & $java "-Drumahsakit.db.path=$audioMonitorDb" "-Drs.diagnostics.log.path=$audioMonitorLog" `
        --module-path $javaFxLib --add-modules javafx.controls,javafx.fxml `
        -cp "$classes;$libraryPath" view.AudioMonitorTests
} else {
    & $java "-Drumahsakit.db.path=$audioMonitorDb" "-Drs.diagnostics.log.path=$audioMonitorLog" `
        -cp "$classes;$libraryPath" view.AudioMonitorTests
}
if ($LASTEXITCODE -ne 0) { throw "Audio/monitor tests failed with exit code $LASTEXITCODE" }

$resolvedWork = [System.IO.Path]::GetFullPath($work)
$resolvedTempRoot = [System.IO.Path]::GetFullPath([System.IO.Path]::GetTempPath()).TrimEnd('\') + '\'
if (-not $resolvedWork.StartsWith($resolvedTempRoot, [System.StringComparison]::OrdinalIgnoreCase) -or
    $resolvedWork -eq $resolvedTempRoot.TrimEnd('\')) {
    throw "Refusing to clean path outside the unique test temp folder: $resolvedWork"
}
Remove-Item -LiteralPath $resolvedWork -Recurse -Force
