param([switch]$TestPack, [switch]$GuideViewers)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    New-Item -Force -ItemType Directory .deps | Out-Null
    $files = @{
        'drivebywire' = 'https://cdn.modrinth.com/data/KsqvI0hD/versions/zdSwg9kS/drivebywire-0.3.0.jar'
        'sable' = 'https://cdn.modrinth.com/data/T9PomCSv/versions/vmXpTRHT/sable-neoforge-1.21.1-2.0.7.jar'
        'ntmspace' = 'https://mediafilez.forgecdn.net/files/10535/137/ntmspace-neoforge-1.0.6-1.21.1.jar'
        'hbm' = 'https://mediafilez.forgecdn.net/files/10534/741/hbm-neoforge-1.0.9-1.21.1.jar'
        'golemcore' = 'https://mediafilez.forgecdn.net/files/10534/503/golemcore-neoforge-1.0.9-1.21.1.jar'
        'create' = 'https://mediafilez.forgecdn.net/files/7963/363/create-1.21.1-6.0.10.jar'
        'aero' = 'https://cdn.modrinth.com/data/oWaK0Q19/versions/demX2roU/create-aeronautics-bundled-1.21.1-1.3.3.jar'
    }
    # These stable filenames may already hold older builds in an existing checkout.
    $pinnedHashes = @{
        'sable' = 'AB8727C58C190263D93C7B2B1F0E2FB0A541A1905AD3B3E999A5C254EE2B7716'
        'ntmspace' = 'BF0CB6225ECC085D3E42DABA775128813FB6D73E1E328AF34408597EAB3E81C0'
        'hbm' = 'BBDD4C74224D109C3EEBBA244FB5B4E90176AB5D4D0760ACA55A20EFFF99ECE8'
        'golemcore' = '679B24338276054F0A269DAE14C02EB84721D107B78A9B264BB45C390003EBDF'
        'aero' = 'F430C52EEDC1A20F7458C9F5B07CC212FE90869BD302C69C6DEDF7B75A2A5C9F'
        'gemrender' = '5CBB7110572D789187DF32673F2ACB402BAA03FD16A2643197443B008037D6C7'
        'hbmsable' = 'C08C1424F1E9F75A071F57F214A767B85DAD0EB7AA36BDED506993759F98F181'
        'sodium-pack' = '2CB5842101F43D21EBEAA03DC0CF3CD5C88E3893306D00431F276DDFA599BB9A'
    }
    # Older managed builds can also be installed under their original filenames.
    $retiredHashes = @(
        '9C199157843BF953A47DFF625FC5BB41C01A90538D35AD18E6996BBCB8A617C2' # Sable 2.0.6
        '4E491098A172A10DD77B6A9F6AE2F46FD5C0A8B220A1DE78B0D69A168B53AFAA' # NTM Space 1.0.4
        'C428C4D585C08960842C1935209D0A2F8721EC5064210FD6602ABFEC42606A33' # Continuum 1.0.7
        '0E53B8E9665858C4743EC6C363C4D3B97318CF35D45291FB455F56F2DD5C9C0E' # Golem Core 1.0.7
        'A3F330D4757640F8715D991A43EEDB826E4D0E51558D859C843AE6693BD35F1E' # Aeronautics 1.3.2
        'FA42B3C6197D846DD47FC3076DC33BADDFF9BECD9415C22DA67E51037E064B63' # GemRender 0.1.22
        '42FD0CC478A37587C7D37252612D32E4D292D6B2934FC823823E7F0892FDC5E1' # Continuum x Sable 1.4
        'E5A7860E39D617FD3AAB3914AAB4338008CBAD1B6E20942A89FF5337ECBB4643' # Continuum x Sable 1.4.1
        '575D187B15328D7BDDD8A9B1BEE64333C22C14735F5780EC49EAC0CD5503C08D' # Sodium 0.8.13
    )
    if ($TestPack) {
        $files += @{
            "typewriter" = "https://cdn.modrinth.com/data/lDYpnxit/versions/Zu7emlh1/drivebywire-typewriter-1.2.0.jar"
            "gemrender" = "https://mediafilez.forgecdn.net/files/10498/807/gemrender-0.2.1.jar"
            "hbmsable" = "https://mediafilez.forgecdn.net/files/10554/278/hbm-continuum-x-sable-1.21.1-1.4.2.jar"
            "jei" = "https://mediafilez.forgecdn.net/files/9318/777/jei-1.21.1-neoforge-19.70.0.458.jar"
            "mezzconfig" = "https://cdn.modrinth.com/data/7tEfOcA7/versions/sPQlt1iR/mezz_config-1.21.1-neoforge-0.6.11-standalone.jar"
            "iris-pack" = "https://cdn.modrinth.com/data/YL57xq9U/versions/KduFYu4t/iris-neoforge-1.8.14-beta.1%2Bmc1.21.1.jar"
            "sodium-pack" = "https://cdn.modrinth.com/data/AANobbMI/versions/npJ9iftz/sodium-neoforge-0.8.15%2Bmc1.21.1.jar"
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
        $installedHashes = @{}
        foreach ($mod in Get-ChildItem $directory -File -Filter *.jar) {
            $hash = (Get-FileHash -LiteralPath $mod.FullName -Algorithm SHA256).Hash
            if ($TestPack -and $hash -in $retiredHashes) {
                Move-Item -Force -LiteralPath $mod.FullName -Destination "$($mod.FullName).disabled"
            } else {
                $installedHashes[$hash] = $true
            }
        }
        foreach ($name in $modDirectories[$directory]) {
            $source = ".deps/$name.jar"
            $dest = "$directory/$name.jar"
            $hash = (Get-FileHash $source -Algorithm SHA256).Hash
            if (!$installedHashes.ContainsKey($hash)) {
                Copy-Item $source $dest
                $installedHashes[$hash] = $true
            } elseif ($pinnedHashes.ContainsKey($name) -and (Test-Path $dest) -and (Get-FileHash $dest -Algorithm SHA256).Hash -ne $hash) {
                Move-Item -Force -LiteralPath $dest -Destination "$dest.disabled"
            }
        }
    }
    Push-Location .deps
    try {
        jar xf sable.jar META-INF/jarjar/veil-neoforge-1.21.1-4.6.0.jar META-INF/jarjar/sable-companion-common-1.21.1-1.6.0.jar
        jar xf create.jar META-INF/jarjar
        jar xf aero.jar META-INF/jarjar
    } finally { Pop-Location }
} finally { Pop-Location }
