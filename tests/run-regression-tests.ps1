$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$work = Join-Path $root '.regression-run'
$classes = Join-Path $work 'classes'
$regressionDb = Join-Path $work 'regression.db'
$crudDb = Join-Path $work 'master-crud.db'
$patientRegistrationDb = Join-Path $work 'patient-registration.db'
$libraryPath = (Join-Path $root 'lib\*')
$javaFxLib = 'C:\javafx-sdk-21.0.12\lib'
$jdk = Get-ChildItem 'C:\Program Files\Java' -Directory -Filter 'jdk-*' -ErrorAction SilentlyContinue |
    Sort-Object Name -Descending | Select-Object -First 1
if (-not $jdk) { throw 'A JDK installation was not found under C:\Program Files\Java.' }
$javac = Join-Path $jdk.FullName 'bin\javac.exe'
$java = Join-Path $jdk.FullName 'bin\java.exe'

if (Test-Path -LiteralPath $work) { throw "Test work folder already exists; inspect it before running: $work" }
New-Item -ItemType Directory -Path $classes -Force | Out-Null

$sources = Get-ChildItem (Join-Path $root 'src') -Recurse -Filter '*.java' |
    ForEach-Object { $_.FullName }
$sources += Join-Path $PSScriptRoot 'RegressionTests.java'
$sources += Join-Path $PSScriptRoot 'MasterCrudTests.java'
$sources += Join-Path $PSScriptRoot 'PatientRegistrationTests.java'
$sources += Join-Path $PSScriptRoot 'TicketDisplayTests.java'

if (Test-Path -LiteralPath $javaFxLib) {
    & $javac -encoding UTF-8 --module-path $javaFxLib --add-modules javafx.controls,javafx.fxml `
        -cp $libraryPath -d $classes $sources
} else {
    $sources = $sources | Where-Object { $_ -notmatch '[\\/]view[\\/]' -and $_ -notmatch '[\\/]Main\.java$' }
    & $javac -encoding UTF-8 -cp $libraryPath -d $classes $sources
}
if ($LASTEXITCODE -ne 0) { throw "javac failed with exit code $LASTEXITCODE" }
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

$resolvedWork = [System.IO.Path]::GetFullPath($work)
$resolvedRoot = [System.IO.Path]::GetFullPath($root)
if (-not $resolvedWork.StartsWith($resolvedRoot, [System.StringComparison]::OrdinalIgnoreCase)) {
    throw "Refusing to clean path outside project: $resolvedWork"
}
Remove-Item -LiteralPath $resolvedWork -Recurse -Force
