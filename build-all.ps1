$ErrorActionPreference = "Stop"
$versions = @("1.21.11", "26.1", "26.1.1", "26.1.2", "26.2", "26.3", "26.4")
$outDir = Join-Path $PSScriptRoot "build\releases"
New-Item -ItemType Directory -Force -Path $outDir | Out-Null
Remove-Item "$outDir\*.jar" -Force -ErrorAction SilentlyContinue

foreach ($v in $versions) {
	Write-Host "=== Building PreUse Utilities for Minecraft $v ==="
	& "$PSScriptRoot\gradlew.bat" build --no-daemon "-Ptarget_mc=$v"
	if ($LASTEXITCODE -ne 0) {
		throw "Build failed for Minecraft $v"
	}
	$jar = Get-ChildItem "$PSScriptRoot\build\libs\preuseutilities-*+mc$v.jar" | Where-Object { $_.Name -notlike "*-sources.jar" } | Select-Object -First 1
	if (-not $jar) {
		throw "Output jar not found for Minecraft $v"
	}
	Copy-Item $jar.FullName $outDir -Force
}

Write-Host "=== Built all jars in $outDir ==="
Get-ChildItem $outDir | Select-Object Name, Length
