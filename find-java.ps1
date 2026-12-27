$ErrorActionPreference = 'SilentlyContinue'
$candidates = [System.Collections.Generic.List[string]]::new()

function Add-JavaCandidate([string]$p) {
    if ($p -and (Test-Path -LiteralPath $p -PathType Leaf)) {
        $full = (Resolve-Path -LiteralPath $p).Path
        if (-not $candidates.Contains($full)) { $candidates.Add($full) }
    }
}
function Test-Java21([string]$java) {
    if (-not $java) { return $false }
    $line = (& $java -version 2>&1 | Select-Object -First 1).ToString()
    return ($line -match '(?i)\bversion\s+"?(?:1\.)?21(?:[.\-+_"]|\b)')
}
foreach ($root in @($env:JAVA_HOME, $env:JDK_HOME)) {
    if ($root) {
        Add-JavaCandidate (Join-Path $root 'bin\java.exe')
        Add-JavaCandidate (Join-Path $root 'java.exe')
    }
}
foreach ($entry in ($env:Path -split ';')) {
    if ($entry) { Add-JavaCandidate (Join-Path $entry.Trim('"') 'java.exe') }
}
$registryRoots = @('HKLM:\SOFTWARE\JavaSoft\JDK','HKLM:\SOFTWARE\JavaSoft\Java Development Kit','HKLM:\SOFTWARE\Eclipse Adoptium','HKLM:\SOFTWARE\Microsoft\JDK','HKLM:\SOFTWARE\Amazon Corretto','HKLM:\SOFTWARE\Azul Systems\Zulu')
foreach ($rk in $registryRoots) {
    if (Test-Path $rk) {
        $keys = @(Get-Item $rk) + @(Get-ChildItem $rk -Recurse)
        foreach ($key in $keys) {
            $v = Get-ItemProperty $key.PSPath
            foreach ($home in @($v.JavaHome, $v.InstallationPath, $v.Path)) {
                if ($home) { Add-JavaCandidate (Join-Path $home 'bin\java.exe') }
            }
        }
    }
}
$pf86 = [Environment]::GetEnvironmentVariable('ProgramFiles(x86)')
$roots = @((Join-Path $env:ProgramFiles 'Java'),(Join-Path $env:ProgramFiles 'Eclipse Adoptium'),(Join-Path $env:ProgramFiles 'Microsoft'),(Join-Path $env:ProgramFiles 'Amazon Corretto'),(Join-Path $env:ProgramFiles 'Zulu'),(Join-Path $pf86 'Java'),(Join-Path $env:LOCALAPPDATA 'Programs\Eclipse Adoptium'),(Join-Path $env:LOCALAPPDATA 'Programs\Microsoft'))
foreach ($root in $roots) {
    if ($root -and (Test-Path $root)) {
        foreach ($dir in Get-ChildItem $root -Directory) { Add-JavaCandidate (Join-Path $dir.FullName 'bin\java.exe') }
    }
}
foreach ($java in $candidates) {
    if (Test-Java21 $java) { Write-Output $java; exit 0 }
}

Write-Host 'Select the folder where JDK 21 is installed...' -ForegroundColor Cyan
try {
    Add-Type -AssemblyName System.Windows.Forms
    $dialog = New-Object System.Windows.Forms.FolderBrowserDialog
    $dialog.Description = 'Choose your JDK 21 installation folder (the folder containing bin\java.exe)'
    $dialog.ShowNewFolderButton = $false
    if ($dialog.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) {
        $selected = $dialog.SelectedPath
        Add-JavaCandidate (Join-Path $selected 'bin\java.exe')
        Add-JavaCandidate (Join-Path $selected 'java.exe')
        if (Test-Path $selected) {
            Get-ChildItem -LiteralPath $selected -Filter java.exe -File -Recurse -ErrorAction SilentlyContinue |
                ForEach-Object { Add-JavaCandidate $_.FullName }
        }
        foreach ($java in $candidates) {
            if (Test-Java21 $java) { Write-Output $java; exit 0 }
        }
    }
} catch {}

Write-Error 'Java 21 was not selected or could not be verified.'
exit 1
