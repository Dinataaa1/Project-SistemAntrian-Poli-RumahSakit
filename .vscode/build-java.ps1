$ErrorActionPreference = 'Stop'

$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$sourceRoot = Join-Path $projectRoot 'src'
$outputRoot = Join-Path $projectRoot 'out'
$libraryPath = Join-Path $projectRoot 'lib\*'

$javaFxRoot = $env:JAVA_FX_HOME
if ([string]::IsNullOrWhiteSpace($javaFxRoot)) {
    throw 'JAVA_FX_HOME belum diatur. Atur ke folder root JavaFX SDK (folder yang berisi subfolder lib).'
}
$javaFxLib = Join-Path $javaFxRoot 'lib'
if (-not (Test-Path -LiteralPath (Join-Path $javaFxLib 'javafx.controls.jar'))) {
    throw "JavaFX SDK tidak ditemukan di '$javaFxLib'. Atur JAVA_FX_HOME ke folder root SDK."
}

# Stage JavaFX jars under an ignored VS Code directory so output cleanup by the
# Java language server cannot remove them before it resolves the classpath.
$javaFxClasspathRoot = Join-Path $PSScriptRoot '.javafx'
New-Item -ItemType Directory -Path $javaFxClasspathRoot -Force | Out-Null
$javaFxJars = @(Get-ChildItem -LiteralPath $javaFxLib -File -Filter 'javafx.*.jar')
if ($javaFxJars.Count -eq 0) { throw "Tidak ada JAR JavaFX di '$javaFxLib'." }
foreach ($javaFxJar in $javaFxJars) {
    Copy-Item -LiteralPath $javaFxJar.FullName -Destination $javaFxClasspathRoot -Force
}

$javac = $null
if (-not [string]::IsNullOrWhiteSpace($env:JAVA_HOME) -and
    (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin\javac.exe'))) {
    $javac = Join-Path $env:JAVA_HOME 'bin\javac.exe'
} else {
    $javaInstallRoot = Join-Path $env:ProgramFiles 'Java'
    $jdk = Get-ChildItem -LiteralPath $javaInstallRoot -Directory -Filter 'jdk-*' -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1
    if ($jdk) {
        $javac = Join-Path $jdk.FullName 'bin\javac.exe'
    } else {
        $javacCommand = Get-Command 'javac.exe' -ErrorAction SilentlyContinue
        if ($javacCommand) { $javac = $javacCommand.Source }
    }
}
if (-not $javac -or -not (Test-Path -LiteralPath $javac)) {
    throw 'JDK tidak ditemukan. Atur JAVA_HOME atau tambahkan javac ke PATH.'
}

$javaSources = @(Get-ChildItem -LiteralPath $sourceRoot -Recurse -File -Filter '*.java' |
    ForEach-Object { $_.FullName })
if ($javaSources.Count -eq 0) { throw "Tidak ada source Java di $sourceRoot." }
New-Item -ItemType Directory -Path $outputRoot -Force | Out-Null

& $javac -encoding UTF-8 --module-path $javaFxLib --add-modules 'javafx.controls,javafx.fxml,javafx.media' `
    -cp $libraryPath -d $outputRoot $javaSources
if ($LASTEXITCODE -ne 0) { throw "Kompilasi Java gagal dengan exit code $LASTEXITCODE." }

$resourceFiles = @(Get-ChildItem -LiteralPath $sourceRoot -Recurse -File |
    Where-Object { $_.Extension -ne '.java' })
foreach ($resource in $resourceFiles) {
    $relativePath = $resource.FullName.Substring($sourceRoot.TrimEnd('\').Length + 1)
    $destination = Join-Path $outputRoot $relativePath
    $destinationDirectory = Split-Path -Parent $destination
    New-Item -ItemType Directory -Path $destinationDirectory -Force | Out-Null
    Copy-Item -LiteralPath $resource.FullName -Destination $destination -Force
}

Write-Host "Build berhasil: $($javaSources.Count) source Java dikompilasi ke out; $($resourceFiles.Count) resource disalin."
