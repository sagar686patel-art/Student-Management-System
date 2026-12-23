$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$classes = Join-Path $root 'build\test-classes'
$mainSources = Get-ChildItem -Path (Join-Path $root 'src\main\java') -Filter '*.java' -Recurse
$testSources = Get-ChildItem -Path (Join-Path $root 'src\test\java') -Filter '*.java' -Recurse
$allSources = @($mainSources.FullName) + @($testSources.FullName)

New-Item -ItemType Directory -Force -Path $classes | Out-Null
javac -encoding UTF-8 -d $classes $allSources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

java -ea -cp $classes com.internnova.studentmanager.StudentServiceTest
exit $LASTEXITCODE
