<#
Guarda una copia de la base y de la lista de tarjetas en backups/<fecha>/, que no se sube a Git.
Comprueba que la copia se pueda leer y deja las 2 más recientes. Se recupera con restore.ps1.
Si la base tiene menos repasos que alguna copia guardada, o no se puede comprobar, pregunta antes de seguir.

Uso: .\infra\backup.ps1
Los parámetros son para copiar otra base, como una de prueba, y van los tres juntos.

Este archivo se guarda en UTF-8 con BOM: sin esa marca, PowerShell 5.1 lee mal los acentos.
#>
param(
    [string]$Container = 'tutor-idiomas-postgres-1',
    [string]$CardsFile = "$PSScriptRoot\..\content\cards.json",
    [string]$BackupsFolder = "$PSScriptRoot\..\backups"
)

# Stop: ante un error de PowerShell, no sigue con la línea siguiente.
$ErrorActionPreference = 'Stop'
$copiesToKeep = 2
$insideContainer = '/tmp/tutor-backup.dump'
# Archivo de cada copia con su cantidad de repasos. Así se sabe sin abrir la copia de la base.
$reviewsFile = 'reviews.txt'

# Ejecuta docker y se detiene con ese mensaje si falla. Hace falta porque PowerShell sigue de largo cuando
# falla un programa externo.
function Invoke-Docker([string[]]$Arguments, [string]$Problem) {
    docker @Arguments
    # $LASTEXITCODE: el número con el que terminó el último programa. 0 quiere decir que salió bien.
    if ($LASTEXITCODE -ne 0) { throw $Problem }
}

# Se detiene si el archivo no es una lista de tarjetas en JSON, o si está vacía.
function Assert-CardListIsReadable([string]$Path) {
    try {
        $cards = Get-Content -LiteralPath $Path -Raw -Encoding UTF8 | ConvertFrom-Json
    } catch {
        throw "La lista de tarjetas no se puede leer: $Path"
    }
    if (@($cards).Count -eq 0) { throw "La lista de tarjetas está vacía: $Path" }
}

# Devuelve las carpetas de las copias terminadas, de la más nueva a la más vieja.
function Get-Backups {
    Get-ChildItem -LiteralPath $BackupsFolder -Directory -ErrorAction SilentlyContinue |
        Where-Object Name -Match '^\d{4}-\d\d-\d\d_\d\d-\d\d-\d\d$' |
        Sort-Object Name -Descending
}

# Devuelve cuántos repasos tiene una copia, o $null si falta reviews.txt o no tiene un solo número entero.
function Get-ReviewCount([string]$Folder) {
    $text = "$(Get-Content -LiteralPath (Join-Path $Folder $reviewsFile) -ErrorAction SilentlyContinue)".Trim()
    # -as [long]: lo convierte en número, o en $null si no entra. Como texto, "9" sería mayor que "10".
    if ($text -match '^[0-9]+$') { $text -as [long] }
}

# Escribe un valor entre comillas simples, para que el comando sirva aunque la ruta tenga espacios.
function Format-Quoted([string]$Value) { "'$($Value -replace "'", "''")'" }

# Arma el comando que recupera esa copia, en la misma base que se está copiando.
function Get-RestoreCommand([string]$Name) {
    $command = ".\infra\restore.ps1 -Backup $Name"
    if ($isOtherDatabase) {
        $command += " -Container $(Format-Quoted $Container) -CardsFile $(Format-Quoted $CardsFile) -BackupsFolder $(Format-Quoted $BackupsFolder)"
    }
    $command
}

# Muestra los repasos de la base y de cada copia, explica qué se puede perder y se detiene si no se confirma.
function Confirm-FewerReviews([long]$ReviewCount, $Backups, $AtRisk, $BackupsToDelete) {
    if ($AtRisk | Where-Object { $null -ne $_.Reviews }) {
        Write-Host 'CUIDADO: la base tiene menos repasos que alguna de las copias guardadas.'
    } else {
        Write-Host 'CUIDADO: no se pudo comprobar si la base tiene menos repasos que alguna de las copias guardadas.'
    }
    Write-Host "  La base ahora: $ReviewCount"
    foreach ($backup in $Backups) {
        $reviews = if ($null -eq $backup.Reviews) { "no se pudo comprobar (falta $reviewsFile o no se entiende)" } else { $backup.Reviews }
        Write-Host "  Copia $($backup.Name): $reviews"
    }
    Write-Host 'Si la base se borró, la app volvió a cargar las tarjetas, pero sin tu progreso. Si recuperaste a propósito una copia más vieja, es normal que tenga menos.'
    if ($BackupsToDelete) {
        Write-Host "Si seguís, se guarda una copia de la base como está ahora y se borra para siempre: $($BackupsToDelete.Name -join ', ')."
    } else {
        Write-Host 'Si seguís, se guarda una copia de la base como está ahora. No se borra ninguna, pero la próxima copia borra la más vieja.'
    }
    # Primero la que tiene más repasos y, si empatan, la más nueva. Las que no se conocen cuentan como -1 y van al final.
    $best = $AtRisk | Sort-Object { if ($null -eq $_.Reviews) { -1 } else { $_.Reviews } }, Name -Descending | Select-Object -First 1
    Write-Host "Si te falta progreso, no sigas. Para recuperarlo, ejecutá: $(Get-RestoreCommand $best.Name)"
    if ((Read-Host 'Para hacer la copia igual, escribí COPIAR. Para salir, apretá Enter') -ne 'COPIAR') {
        throw 'No lo confirmaste. No se creó ni se borró nada.'
    }
}

# Los parámetros van los tres juntos o ninguno: se comprueba abajo.
$isOtherDatabase = $PSBoundParameters.Count -gt 0
$unfinished = $null
$copiedInside = $false
try {
    # Sin esto, una copia de la base de prueba podría desplazar a las de la base real.
    if ($PSBoundParameters.Count -notin 0, 3) {
        throw 'Para copiar otra base, indicá los tres parámetros: -Container, -CardsFile y -BackupsFolder.'
    }
    if ((docker inspect --format '{{.State.Running}}' $Container) -ne 'true') {
        throw "El contenedor $Container no está encendido. Abrí Docker y ejecutá: docker compose -f infra/docker-compose.yml up -d --wait"
    }
    Assert-CardListIsReadable $CardsFile

    # Una base vacía daría una copia válida, pero inútil, que borraría una buena.
    $countRows = 'SELECT (SELECT count(*) FROM word_card), (SELECT count(*) FROM card_progress), (SELECT count(*) FROM review_record)'
    $rows = Invoke-Docker @('exec', $Container, 'psql', '-U', 'tutor_owner', '-d', 'tutor', '-At', '-F', ' ', '-c', $countRows) `
        'No se pudieron leer las tablas de la base. Puede que todavía esté arrancando: esperá unos segundos y probá de nuevo. No se guardó ninguna copia ni se borró nada.'
    $cardCount, $progressCount, $reviewCount = $rows -split ' '
    if ($cardCount -eq '0') { throw 'La base no tiene ninguna tarjeta: no se hace la copia.' }

    # Una base borrada vuelve a tener tarjetas al abrir la app. Dos copias así borrarían las que tienen el progreso.
    # @(...): convierte el resultado en una lista, aunque haya una sola copia o ninguna.
    # @{ n = ...; e = ... }: agrega a cada copia un dato calculado, su cantidad de repasos.
    $backups = @(Get-Backups | Select-Object Name, @{ n = 'Reviews'; e = { Get-ReviewCount $_.FullName } })
    $atRisk = @($backups | Where-Object { $null -eq $_.Reviews -or $_.Reviews -gt [long]$reviewCount })
    if ($atRisk.Count -gt 0) {
        Confirm-FewerReviews $reviewCount $backups $atRisk @($backups | Select-Object -Skip ($copiesToKeep - 1))
    }

    # Mientras no esté comprobada, la carpeta tiene otro nombre: así no se confunde con una copia buena.
    $name = Get-Date -Format 'yyyy-MM-dd_HH-mm-ss'
    $unfinished = Join-Path $BackupsFolder "incompleta-$name"
    New-Item -ItemType Directory -Path $unfinished | Out-Null
    $dump = Join-Path $unfinished 'tutor.dump'

    # pg_dump escribe dentro del contenedor y docker cp trae el archivo. No se usa ">" porque PowerShell trata lo que
    # recibe como texto y rompe un archivo binario. --format=custom: el formato comprimido que lee pg_restore.
    $copiedInside = $true
    Invoke-Docker @('exec', $Container, 'pg_dump', '-U', 'tutor_owner', '-d', 'tutor', '--format=custom', "--file=$insideContainer") `
        'No se pudo copiar la base.'
    Invoke-Docker @('cp', '--quiet', "${Container}:$insideContainer", $dump) 'No se pudo traer la copia del contenedor.'
    Copy-Item -LiteralPath $CardsFile -Destination (Join-Path $unfinished 'cards.json')
    Set-Content -LiteralPath (Join-Path $unfinished $reviewsFile) -Value $reviewCount

    # Se comprueba el archivo que quedó en Windows, no el del contenedor. Escribir en /dev/null, que descarta todo,
    # obliga a pg_restore a leer la copia entera. Con --list leería solo el índice.
    Invoke-Docker @('cp', '--quiet', $dump, "${Container}:$insideContainer") 'No se pudo comprobar la copia.'
    Invoke-Docker @('exec', $Container, 'pg_restore', '--file=/dev/null', $insideContainer) 'La copia no se puede leer.'
    Assert-CardListIsReadable (Join-Path $unfinished 'cards.json')

    Rename-Item -LiteralPath $unfinished -NewName $name
    $unfinished = $null

    # Recién ahora, con la copia nueva comprobada, se borran las que sobran. Solo carpetas con nombre de copia.
    Get-Backups | Select-Object -Skip $copiesToKeep | Remove-Item -Recurse -Force

    Write-Host "Copia hecha y comprobada: $(Resolve-Path (Join-Path $BackupsFolder $name))"
    Write-Host "Tarjetas: $cardCount. Con progreso: $progressCount. Registros del historial: $reviewCount."
} catch {
    Write-Host "NO se hizo la copia. $($_.Exception.Message)" -ForegroundColor Red
    exit 1
} finally {
    # finally: se ejecuta siempre, haya salido bien o mal.
    if ($copiedInside) { docker exec $Container rm -f $insideContainer }
    if ($unfinished -and (Test-Path -LiteralPath $unfinished)) { Remove-Item -LiteralPath $unfinished -Recurse -Force }
}
