param(
    [string]$Version = "1.5.8-love",
    [int]$VersionCode = 23,
    [string]$Notes = "1. 完整同步主线 v1.5.8 全部核心升级：新增「不在最近任务中显示（防误划清理）」开关、:island 独立轻量守护进程与跨进程数据库同步`n2. 升级 GitHub Pages 10 倍速直连下载 + 多 CDN 自动容灾，打开软件与切回前台均自动静默检测新版本`n3. 专属「森语轻记」视觉与文案（胡森茂 × 黄语嫣 / 小黄），含森叶樱心图标、5 套低饱和皮肤、农历腊月二十生日提醒与可选灵动岛",
    [switch]$SkipBuild
)

$ErrorActionPreference = 'Stop'
$git = "C:\Program Files\Git\cmd\git.exe"
if (!(Test-Path $git)) { $git = "git" }
$gh = "$env:LOCALAPPDATA\Programs\gh\bin\gh.exe"
if (!(Test-Path $gh)) { $gh = (Get-Command gh -ErrorAction SilentlyContinue).Source }
if (!$gh) { $gh = "C:\Program Files\GitHub CLI\gh.exe" }
if (!(Test-Path $gh)) {
    throw "未检测到 GitHub CLI (gh)。请先运行一次：winget install GitHub.cli，再执行 gh auth login 登录你的 GitHub 账号。"
}

$repo = "sssjhn-998/qingji-todo-love"
$cleanVer = $Version.Replace("-love", "")
$tag = "v$Version"
$otaTag = "ota-v$cleanVer"

Set-Location $PSScriptRoot
$token = (& $gh auth token 2>$null)
if (!$token) {
    Write-Host "请先在浏览器中完成 GitHub 授权登录..." -ForegroundColor Yellow
    & $gh auth login -h github.com -p https -w
    $token = (& $gh auth token).Trim()
} else {
    $token = $token.Trim()
}
if (!$token) { throw "GitHub 授权失败，请重试 gh auth login" }
$authRemote = "https://x-access-token:${token}@github.com/$repo.git"

# 1. 如独立仓库 sssjhn-998/qingji-todo-love 尚不存在，自动创建公开仓库（GitHub Pages + jsDelivr 加速必需）
$prevEap = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
& $gh repo view $repo *> $null
$repoExists = ($LASTEXITCODE -eq 0)
$ErrorActionPreference = $prevEap
if (-not $repoExists) {
    Write-Host "正在自动创建独立仓库 https://github.com/$repo ..." -ForegroundColor Cyan
    & $gh repo create $repo --public --description "轻记 · 专属定制版（OPPO A1 ColorOS + 独立高速 OTA）"
}

# 2. 编译签名 Release APK
if (-not $SkipBuild) {
    $env:JAVA_HOME = 'D:\android-dev\jdk-17'
    $env:ANDROID_HOME = 'D:\android-dev\android-sdk'
    $env:ANDROID_SDK_ROOT = 'D:\android-dev\android-sdk'
    $env:GRADLE_USER_HOME = 'D:\android-dev\.gradle'
    $env:PATH = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;D:\android-dev\gradle-8.9\bin;$env:PATH"
    & '.\gradlew.bat' assembleRelease --no-daemon
    Copy-Item 'app\build\outputs\apk\release\app-release.apk' "轻记专属版-OPPO-A1-v$cleanVer-release.apk" -Force
}

$srcApk = Join-Path $PSScriptRoot "轻记专属版-OPPO-A1-v$cleanVer-release.apk"
if (-not (Test-Path $srcApk)) { throw "未找到安装包：$srcApk" }
$apkName = "qingji-love-v$cleanVer.apk"
$sha256 = (Get-FileHash -Algorithm SHA256 $srcApk).Hash.ToLower()

# 3. 提交并推送源码到独立仓库 main 分支（完全不影响原 vivo 主线仓库）
& $git add -A
$staged = & $git diff --cached --name-only
if ($staged) {
    & $git commit -m "release: $tag (standalone love edition with fast auto-OTA)"
}
& $git push -f $authRemote HEAD:main

# 4. 发布独立 ota 分支 + 不可变标签（GitHub Pages 零延迟检测 + jsDelivr 国内高速 CDN 下载）
$tmpOta = Join-Path $env:TEMP "qingji_love_ota_branch"
if (Test-Path $tmpOta) { Remove-Item -Recurse -Force $tmpOta }
New-Item -ItemType Directory -Force -Path $tmpOta | Out-Null

Copy-Item $srcApk (Join-Path $tmpOta $apkName) -Force
$manifest = [ordered]@{
    versionCode  = $VersionCode
    versionName  = $Version
    releaseNotes = $Notes
    apkUrl       = "https://sssjhn-998.github.io/qingji-todo-love/$apkName"
    sha256       = $sha256
    forceUpdate  = $false
} | ConvertTo-Json -Depth 3
[System.IO.File]::WriteAllText((Join-Path $tmpOta "version.json"), $manifest, [System.Text.UTF8Encoding]::new($false))
[System.IO.File]::WriteAllText((Join-Path $tmpOta ".nojekyll"), "", [System.Text.UTF8Encoding]::new($false))

Push-Location $tmpOta
& $git init -b ota
& $git config user.name "sssjhn-998"
& $git config user.email "sssjhn-998@users.noreply.github.com"
& $git add version.json .nojekyll $apkName
& $git commit -m "ota: publish love edition $tag ($sha256)"
& $git push -f $authRemote ota
& $git tag -f $otaTag
& $git push -f $authRemote $otaTag
Pop-Location
Remove-Item -Recurse -Force $tmpOta

# 5. 自动开启 GitHub Pages（源：ota 分支根目录），实现 15 秒零缓存实时检测
$prevEap = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
$pagesBody = '{"source":{"branch":"ota","path":"/"}}'
$pagesBody | & $gh api -X POST "repos/$repo/pages" --input - *> $null

# 6. 同步发布 GitHub Release
& $gh release delete $tag --repo $repo --yes *> $null
$ErrorActionPreference = $prevEap
& $gh release create $tag $srcApk --repo $repo --title "森语轻记 $tag" --notes $Notes

# 7. 刷新 jsDelivr CDN 缓存
curl.exe -s "https://purge.jsdelivr.net/gh/$repo@ota/version.json" | Out-Null

Write-Host ""
Write-Host "✓ 专属版独立仓库与高速 OTA 发布完成！" -ForegroundColor Green
Write-Host "  独立仓库：https://github.com/$repo" -ForegroundColor Cyan
Write-Host "  固定高速检测源：https://sssjhn-998.github.io/qingji-todo-love/version.json" -ForegroundColor Cyan
Write-Host "  国内 CDN 直链：https://fastly.jsdelivr.net/gh/$repo@$otaTag/$apkName" -ForegroundColor Cyan