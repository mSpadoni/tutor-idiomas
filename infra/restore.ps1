<#
Recupera una copia hecha con backup.ps1: reemplaza la base y la lista de tarjetas por las de la copia.
Lo que hay ahora se pierde, así que antes pide confirmación. La app tiene que estar apagada.

Uso: .\infra\restore.ps1                               la copia más reciente
     .\infra\restore.ps1 -Backup 2027-01-15_18-30-00   una copia en particular
-Container y -CardsFile son para recuperarla en otra base, como una de prueba, y van juntos.

Este archivo se guarda en UTF-8 con BOM: sin esa marca, PowerShell 5.1 lee mal los acentos.
#>
param(
    [string]$Backup,
    [string]$Container = 'tutor-idiomas-postgres-1',
    [string]$CardsFile = "$PSScriptRoot\..\content\cards.json",
    [string]$BackupsFolder = "$PSScriptRoot\..\backups"
)

# Stop: ante un error de PowerShell, no sigue con la línea siguiente.
$ErrorActionPreference = 'Stop'
$insideContainer = '/tmp/tutor-restore.dump'
$newCardsFile = "$CardsFile.nueva"
$copiedInside = $false
$createdDatabase = $false
# Le dice a PostgreSQL que muestre solo advertencias y errores, y no cada "no existe, sigo".
$onlyWarnings = 'PGOPTIONS=--client-min-messages=warning'

# Ejecuta docker y se detiene con ese mensaje si falla. Hace falta porque PowerShell sigue de largo cuando
# falla un programa externo.
function Invoke-Docker([string[]]$Arguments, [string]$Problem) {
    docker @Arguments
    # $LASTEXITCODE: el número con el que terminó el último programa. 0 quiere decir que salió bien.
    if ($LASTEXITCODE -ne 0) { throw $Problem }
}

# Ejecuta instrucciones SQL, todas o ninguna, desde la base "postgres": a "tutor" no se le puede cambiar el
# nombre mientras se la está usando.
function Invoke-Sql([string[]]$Statements, [string]$Problem) {
    $arguments = @('exec', '-e', $onlyWarnings, $Container, 'psql', '-U', 'tutor_owner', '-d', 'postgres', '-At', '-v', 'ON_ERROR_STOP=1', '--quiet')
    if ($Statements.Count -gt 1) { $arguments += '--single-transaction' }
    foreach ($statement in $Statements) { $arguments += '-c', $statement }
    Invoke-Docker $arguments $Problem
}

try {
    # Sin esto, al recuperar en una base de prueba se reemplazaría la lista real.
    if ($PSBoundParameters.ContainsKey('Container') -ne $PSBoundParameters.ContainsKey('CardsFile')) {
        throw 'Para recuperar en otra base, indicá los dos parámetros: -Container y -CardsFile.'
    }

    $names = @(Get-ChildItem -Path $BackupsFolder -Directory -ErrorAction SilentlyContinue |
        Where-Object Name -Match '^\d{4}-\d\d-\d\d_\d\d-\d\d-\d\d$' |
        Sort-Object Name -Descending | ForEach-Object Name)
    if ($names.Count -eq 0) { throw "No hay ninguna copia en $BackupsFolder." }
    if (-not $Backup) { $Backup = $names[0] }
    if ($Backup -notin $names) { throw "No existe la copia $Backup. Las que hay son: $($names -join ', ')." }
    $dump = Join-Path $BackupsFolder "$Backup\tutor.dump"
    $cardsCopy = Join-Path $BackupsFolder "$Backup\cards.json"

    if ((docker inspect --format '{{.State.Running}}' $Container) -ne 'true') {
        throw "El contenedor $Container no está encendido. Abrí Docker y ejecutá: docker compose -f infra/docker-compose.yml up -d --wait"
    }

    # Se comprueba entera antes de preguntar: escribir en /dev/null, que descarta todo, obliga a leerla completa.
    $copiedInside = $true
    Invoke-Docker @('cp', '--quiet', $dump, "${Container}:$insideContainer") 'No se pudo leer la copia.'
    Invoke-Docker @('exec', $Container, 'pg_restore', '--file=/dev/null', $insideContainer) 'La copia no se puede leer.'
    try {
        $cards = Get-Content -LiteralPath $cardsCopy -Raw -Encoding UTF8 | ConvertFrom-Json
    } catch {
        throw "La lista de tarjetas de la copia no se puede leer: $cardsCopy"
    }
    if (@($cards).Count -eq 0) { throw 'La lista de tarjetas de la copia está vacía.' }

    Write-Host "Copia que se va a recuperar: $Backup"
    Write-Host "Se reemplazan la base del contenedor $Container y la lista $CardsFile."
    Write-Host 'Lo que tienen ahora se pierde, también lo que estudiaste después de esa copia.'
    if ((Read-Host 'Para seguir, escribí RECUPERAR') -ne 'RECUPERAR') {
        Write-Host 'No se cambió nada.'
        exit 0
    }

    # La copia se carga en una base aparte. Hasta el cambio de nombres, la actual sigue entera.
    $notReady = 'No se pudo preparar la base nueva. Puede que la base todavía esté arrancando: esperá unos segundos y probá de nuevo. No se cambió nada.'
    Invoke-Sql @('DROP DATABASE IF EXISTS tutor_restoring') $notReady
    Invoke-Sql @('CREATE DATABASE tutor_restoring') $notReady
    $createdDatabase = $true
    Invoke-Docker @('exec', $Container, 'pg_restore', '-U', 'tutor_owner', '-d', 'tutor_restoring', '--exit-on-error', $insideContainer) `
        'Falló la carga de la copia. La base y la lista siguen como estaban.'
    Copy-Item -LiteralPath $cardsCopy -Destination $newCardsFile

    $connections = Invoke-Sql @("SELECT count(*) FROM pg_stat_activity WHERE datname = 'tutor'") 'No se pudo consultar la base.'
    if ($connections -ne '0') {
        throw "La base tiene $connections conexiones abiertas. Apagá la app y cualquier programa que la use, y probá de nuevo. No se cambió nada."
    }
    # La base anterior queda con otro nombre hasta que la nueva ocupó su lugar.
    Invoke-Sql @('DROP DATABASE IF EXISTS tutor_replaced') 'No se pudo borrar una base vieja. No se cambió nada.'
    Invoke-Sql @('ALTER DATABASE tutor RENAME TO tutor_replaced', 'ALTER DATABASE tutor_restoring RENAME TO tutor') `
        'No se pudo reemplazar la base. La base y la lista siguen como estaban.'
    try {
        Move-Item -LiteralPath $newCardsFile -Destination $CardsFile -Force
    } catch {
        throw "La base ya es la de la copia, pero la lista no se pudo reemplazar. Copiá a mano $cardsCopy en $CardsFile."
    }
    Invoke-Sql @('DROP DATABASE tutor_replaced') 'La copia se recuperó, pero no se pudo borrar la base anterior, tutor_replaced.'

    $countRows = 'SELECT (SELECT count(*) FROM word_card), (SELECT count(*) FROM card_progress), (SELECT count(*) FROM review_record)'
    $rows = Invoke-Docker @('exec', $Container, 'psql', '-U', 'tutor_owner', '-d', 'tutor', '-At', '-F', ' ', '-c', $countRows) `
        'La copia se recuperó, pero no se pudieron contar sus filas.'
    $cardCount, $progressCount, $reviewCount = $rows -split ' '
    Write-Host "Copia recuperada: $Backup"
    Write-Host "Tarjetas: $cardCount. Con progreso: $progressCount. Registros del historial: $reviewCount."
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
} finally {
    # finally: se ejecuta siempre, haya salido bien o mal.
    if ($copiedInside) {
        docker exec $Container rm -f $insideContainer
    }
    # Solo si se llegó a crear: con la base arrancando no hay nada que borrar, y psql repetiría su error.
    if ($createdDatabase) {
        docker exec -e $onlyWarnings $Container psql -U tutor_owner -d postgres --quiet -c 'DROP DATABASE IF EXISTS tutor_restoring'
    }
    if (Test-Path -LiteralPath $newCardsFile) { Remove-Item -LiteralPath $newCardsFile }
}
