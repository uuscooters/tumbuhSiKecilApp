param(
    [switch]$BackendOnly,
    [switch]$Offline
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot

# 1. Resolve JAVA_HOME (JDK 21)
if (-not $env:JAVA_HOME -or -not (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
    $jdkCandidate = Get-ChildItem "$env:USERPROFILE\.jdks" -Directory -Filter "ms-21*" -ErrorAction SilentlyContinue |
        Select-Object -First 1
    if ($jdkCandidate) {
        $env:JAVA_HOME = $jdkCandidate.FullName
    }
}
if ($env:JAVA_HOME) {
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}

# 2. Resolve Maven binary
$mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source
if (-not $mvnCmd) {
    $mvnCmd = Get-ChildItem -Recurse "$env:USERPROFILE\.m2\wrapper\dists" -Filter "mvn.cmd" -ErrorAction SilentlyContinue |
        Select-Object -First 1 -ExpandProperty FullName
}
if (-not $mvnCmd) {
    throw "Maven (mvn.cmd) tidak ditemukan di PATH maupun ~/.m2/wrapper/dists."
}

# 3. Attach ByteBuddy agent if cached (avoids Mockito Java 21 NamedPipe self-attach hang in Windows sandbox)
$byteBuddyJar = Get-ChildItem -Recurse "$env:USERPROFILE\.m2\repository\net\bytebuddy\byte-buddy-agent" -Filter "byte-buddy-agent-*.jar" -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -notmatch '-(sources|javadoc)\.jar$' } |
    Sort-Object FullName -Descending |
    Select-Object -First 1 -ExpandProperty FullName
if ($byteBuddyJar) {
    $env:MAVEN_OPTS = "-javaagent:$byteBuddyJar"
}

Write-Host "==> Running Backend Tests..."
Push-Location "$repoRoot\Be\tumbuih-si-kecil-backend"
try {
    $mvnArgs = @("test", "-B", "-Daether.syncContext.named.factory=rwlock-local", "-DforkCount=0")
    if ($Offline) {
        $mvnArgs += "-o"
    }
    & $mvnCmd @mvnArgs
    if ($LASTEXITCODE -ne 0) {
        exit $LASTEXITCODE
    }
} finally {
    Pop-Location
}

if (-not $BackendOnly) {
    Write-Host "==> Running Mobile Static Analysis & Tests..."
    Push-Location "$repoRoot\MobileApp\tumbuh_sikecil_app"
    try {
        flutter analyze --no-fatal-infos
        if ($LASTEXITCODE -ne 0) {
            exit $LASTEXITCODE
        }
        flutter test --no-pub
        if ($LASTEXITCODE -ne 0) {
            exit $LASTEXITCODE
        }
    } finally {
        Pop-Location
    }
}

Write-Host "==> All checks passed!"
