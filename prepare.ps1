param([switch]$TestPack, [switch]$GuideViewers)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    New-Item -Force -ItemType Directory .deps | Out-Null
    $files = @{
        'drivebywire' = 'https://cdn.modrinth.com/data/KsqvI0hD/versions/zdSwg9kS/drivebywire-0.3.0.jar'
        'sable' = 'https://cdn.modrinth.com/data/T9PomCSv/versions/fg9dTRz9/sable-neoforge-1.21.1-2.0.6.jar'
        'ntmspace' = 'https://mediafilez.forgecdn.net/files/9929/101/ntmspace-neoforge-1.0.4-1.21.1.jar'
        'hbm' = 'https://mediafilez.forgecdn.net/files/9928/884/hbm-neoforge-1.0.7-1.21.1.jar'
        'golemcore' = 'https://mediafilez.forgecdn.net/files/9928/728/golemcore-neoforge-1.0.7-1.21.1.jar'
    }
    # These stable filenames may already hold older builds in an existing checkout.
    $pinnedHashes = @{
        'ntmspace' = '4E491098A172A10DD77B6A9F6AE2F46FD5C0A8B220A1DE78B0D69A168B53AFAA'
        'hbm' = 'C428C4D585C08960842C1935209D0A2F8721EC5064210FD6602ABFEC42606A33'
        'golemcore' = '0E53B8E9665858C4743EC6C363C4D3B97318CF35D45291FB455F56F2DD5C9C0E'
        'hbmsable' = 'E5A7860E39D617FD3AAB3914AAB4338008CBAD1B6E20942A89FF5337ECBB4643'
    }
    if ($TestPack) {
        $files += @{
            "typewriter" = "https://cdn.modrinth.com/data/lDYpnxit/versions/Zu7emlh1/drivebywire-typewriter-1.2.0.jar"
            "create" = "https://mediafilez.forgecdn.net/files/7963/363/create-1.21.1-6.0.10.jar"
            "aero" = "https://cdn.modrinth.com/data/oWaK0Q19/versions/44pLdPGg/create-aeronautics-bundled-1.21.1-1.3.2.jar"
            "gemrender" = "https://mediafilez.forgecdn.net/files/9668/87/gemrender-0.1.22.jar"
            "hbmsable" = "https://mediafilez.forgecdn.net/files/9980/259/hbm-continuum-x-sable-1.21.1-1.4.1.jar"
            "jei" = "https://mediafilez.forgecdn.net/files/9318/777/jei-1.21.1-neoforge-19.70.0.458.jar"
            "mezzconfig" = "https://cdn.modrinth.com/data/7tEfOcA7/versions/sPQlt1iR/mezz_config-1.21.1-neoforge-0.6.11-standalone.jar"
            "iris-pack" = "https://cdn.modrinth.com/data/YL57xq9U/versions/KduFYu4t/iris-neoforge-1.8.14-beta.1%2Bmc1.21.1.jar"
            "sodium-pack" = "https://cdn.modrinth.com/data/AANobbMI/versions/uMOpc5uV/sodium-neoforge-0.8.13%2Bmc1.21.1.jar"
        }
    }
    $guideFiles = @{
        'guideme-21.1.22' = 'https://cdn.modrinth.com/data/Ck4E7v7R/versions/QeYKsstN/guideme-21.1.22.jar'
        'oracle_index-neoforge-1.4.1' = 'https://cdn.modrinth.com/data/J8MMsNrL/versions/8UTmNa3g/oracle_index-neoforge-1.4.1.jar'
    }
    if ($GuideViewers) {
        $guideFiles['architectury-13.0.12-neoforge'] = 'https://cdn.modrinth.com/data/lhGA9TYQ/versions/xGfBrBzj/architectury-13.0.12-neoforge.jar'
    }
    $files += $guideFiles
    foreach ($name in $files.Keys) {
        $dest = ".deps/$name.jar"
        $expectedHash = $pinnedHashes[$name]
        if (!(Test-Path $dest) -or ($expectedHash -and (Get-FileHash $dest -Algorithm SHA256).Hash -ne $expectedHash)) {
            curl.exe -fLsS --retry 3 $files[$name] -o "$dest.tmp"
            if ($LASTEXITCODE) { throw "Dependency download failed for $name" }
            if ($expectedHash -and (Get-FileHash "$dest.tmp" -Algorithm SHA256).Hash -ne $expectedHash) {
                Remove-Item -LiteralPath "$dest.tmp"
                throw "Dependency checksum mismatch for $name"
            }
            Move-Item -Force -LiteralPath "$dest.tmp" -Destination $dest
        }
    }
    $modDirectories = @{}
    if ($TestPack) {
        $modDirectories['run/mods'] = $files.Keys | Where-Object {
            $_ -notin 'iris-pack','sodium-pack' -and !$guideFiles.ContainsKey($_)
        }
        $modDirectories['client-run/mods'] = $files.Keys | Where-Object { $GuideViewers -or !$guideFiles.ContainsKey($_) }
    } elseif ($GuideViewers) {
        $modDirectories['client-run/mods'] = $guideFiles.Keys
    }
    foreach ($directory in $modDirectories.Keys) {
        New-Item -Force -ItemType Directory $directory | Out-Null
        if ($TestPack) {
            # The 1.4 bridge cannot load with Space 1.0.4. Retire copies installed under either name.
            foreach ($name in 'hbmsable.jar','hbm-continuum-x-sable-1.21.1-1.4.jar') {
                $bridge = "$directory/$name"
                if ((Test-Path $bridge) -and (Get-FileHash $bridge -Algorithm SHA256).Hash -eq '42FD0CC478A37587C7D37252612D32E4D292D6B2934FC823823E7F0892FDC5E1') {
                    Move-Item -Force -LiteralPath $bridge -Destination "$bridge.disabled"
                }
            }
        }
        foreach ($name in $modDirectories[$directory]) {
            $source = ".deps/$name.jar"
            $dest = "$directory/$name.jar"
            $hash = (Get-FileHash $source -Algorithm SHA1).Hash
            $exists = Get-ChildItem $directory -Filter *.jar | Where-Object { (Get-FileHash $_.FullName -Algorithm SHA1).Hash -eq $hash } | Select-Object -First 1
            if (!$exists) {
                Copy-Item $source $dest
            } elseif ($pinnedHashes.ContainsKey($name) -and (Test-Path $dest) -and (Get-FileHash $dest -Algorithm SHA1).Hash -ne $hash) {
                Remove-Item -LiteralPath $dest
            }
        }
    }
    Push-Location .deps
    try {
        if ($TestPack) { jar xf sable.jar META-INF/jarjar/veil-neoforge-1.21.1-4.3.2.jar; jar xf create.jar META-INF/jarjar; jar xf aero.jar META-INF/jarjar }
        jar xf sable.jar META-INF/jarjar/sable-companion-common-1.21.1-1.6.0.jar } finally { Pop-Location }
} finally { Pop-Location }
