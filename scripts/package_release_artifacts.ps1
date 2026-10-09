param()

$baseDir = "C:\Users\vlad\Downloads\Click"
$outDir = "$baseDir\app\build\outputs\release_packages"

if (-not (Test-Path $outDir)) {
    New-Item -ItemType Directory -Force -Path $outDir | Out-Null
}

$srcApk = "$baseDir\app\build\outputs\apk\release\app-release.apk"
$srcAab = "$baseDir\app\build\outputs\bundle\release\app-release.aab"
$srcApks = "$baseDir\app\build\intermediates\apks_from_bundle\release\makeApkFromBundleForRelease\bundle.apks"

Copy-Item $srcApk "$outDir\app-release.apk" -Force
Copy-Item $srcAab "$outDir\app-release.aab" -Force
Copy-Item $srcApks "$outDir\app-release.apks" -Force

$tempApkm = "$outDir\temp_apkm"
if (Test-Path $tempApkm) {
    Remove-Item -Recurse -Force $tempApkm
}
New-Item -ItemType Directory -Force -Path $tempApkm | Out-Null

Add-Type -AssemblyName System.IO.Compression.FileSystem
[System.IO.Compression.ZipFile]::ExtractToDirectory("$outDir\app-release.apks", $tempApkm)

# Move splits to root of apkm
$splitsDir = "$tempApkm\splits"
if (Test-Path $splitsDir) {
    Get-ChildItem $splitsDir | ForEach-Object {
        Move-Item $_.FullName $tempApkm -Force
    }
    Remove-Item -Recurse -Force $splitsDir
}

$infoJson = @{
    pname = "com.click"
    versioncode = "100"
    versionname = "1.0.0"
    min_api = "33"
    target_api = "35"
    split_types = @("base", "config.arm64_v8a")
} | ConvertTo-Json

Set-Content -Path "$tempApkm\info.json" -Value $infoJson

$destApkm = "$outDir\app-release.apkm"
if (Test-Path $destApkm) {
    Remove-Item -Force $destApkm
}
[System.IO.Compression.ZipFile]::CreateFromDirectory($tempApkm, $destApkm)
Remove-Item -Recurse -Force $tempApkm

Get-ChildItem $outDir | Select-Object Name, Length
