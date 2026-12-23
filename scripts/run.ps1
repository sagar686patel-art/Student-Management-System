$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$classes = Join-Path $root 'build\classes'
$sources = Get-ChildItem -Path (Join-Path $root 'src\main\java') -Filter '*.java' -Recurse

New-Item -ItemType Directory -Force -Path $classes | Out-Null
javac -encoding UTF-8 -d $classes $sources.FullName
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

$dataFile = Join-Path $root 'data\students.csv'
java -cp $classes com.internnova.studentmanager.App $dataFile
exit $LASTEXITCODE
