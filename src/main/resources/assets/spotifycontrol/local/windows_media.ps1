# Local mode: talks to the Spotify desktop app through the media controls of Windows, the same ones
# the media keys of a keyboard use. No account, no client id and no Premium involved.
#
# Writes one line of JSON about what Spotify is playing twice a second and reads commands, one per
# line, from standard input. Ends when standard input is closed, so it never outlives the game.
$ErrorActionPreference = 'Stop'
$utf8 = New-Object System.Text.UTF8Encoding($false)
$out = New-Object System.IO.StreamWriter([Console]::OpenStandardOutput(), $utf8)
$out.AutoFlush = $true

function Send($value) { $out.WriteLine((ConvertTo-Json -InputObject $value -Compress)) }

try {
    Add-Type -AssemblyName System.Runtime.WindowsRuntime
    $asTask = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
            $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and
            $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]
    function Await($operation, $type) {
        $task = $asTask.MakeGenericMethod($type).Invoke($null, @($operation))
        if (-not $task.Wait(3000)) { throw 'timeout' }
        $task.Result
    }
    # Bound by hand: PowerShell cannot pick the overload for a Windows Runtime object it got back
    # from a task, and then no cover is ever read.
    $asStream = [System.IO.WindowsRuntimeStreamExtensions].GetMethods() | Where-Object {
        $_.Name -eq 'AsStreamForRead' -and $_.GetParameters().Count -eq 1 } | Select-Object -First 1
    $managerType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime]
    $propertiesType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties, Windows.Media.Control, ContentType = WindowsRuntime]
    $streamType = [Windows.Storage.Streams.IRandomAccessStreamWithContentType, Windows.Storage.Streams, ContentType = WindowsRuntime]
    $manager = Await ($managerType::RequestAsync()) $managerType
} catch {
    Send @{ error = "$_" }
    exit 1
}

$artFolder = Join-Path ([System.IO.Path]::GetTempPath()) 'spotifycontrol-art'
New-Item -ItemType Directory -Force $artFolder | Out-Null
# Covers of earlier sessions make room.
Get-ChildItem $artFolder -Filter *.img | Sort-Object LastWriteTime -Descending | Select-Object -Skip 50 |
    Remove-Item -Force -ErrorAction SilentlyContinue
$artKey = ''
$artPath = ''
$artTries = 0
# Not [Console]::In: that one reads synchronously even through ReadLineAsync, which would stop the
# loop until a command arrives.
$commands = New-Object System.IO.StreamReader([Console]::OpenStandardInput(), $utf8)
$pending = $commands.ReadLineAsync()

function Current {
    $manager.GetSessions() | Where-Object { $_.SourceAppUserModelId -match 'Spotify' } | Select-Object -First 1
}

function Run($session, $line) {
    $parts = $line.Split(' ')
    $boolean = [bool]
    switch ($parts[0]) {
        'toggle' { Await ($session.TryTogglePlayPauseAsync()) $boolean | Out-Null }
        'pause' { Await ($session.TryPauseAsync()) $boolean | Out-Null }
        'next' { Await ($session.TrySkipNextAsync()) $boolean | Out-Null }
        'previous' { Await ($session.TrySkipPreviousAsync()) $boolean | Out-Null }
        'seek' { Await ($session.TryChangePlaybackPositionAsync([long]$parts[1] * 10000)) $boolean | Out-Null }
        'shuffle' { Await ($session.TryChangeShuffleActiveAsync($parts[1] -eq 'true')) $boolean | Out-Null }
        'repeat' {
            $mode = switch ($parts[1]) { 'track' { 1 } 'context' { 2 } default { 0 } }
            Await ($session.TryChangeAutoRepeatModeAsync($mode)) $boolean | Out-Null
        }
    }
}

while ($true) {
    try {
        $session = Current
        while ($pending.IsCompleted) {
            $line = $pending.Result
            if ($null -eq $line) { exit 0 }
            $pending = $commands.ReadLineAsync()
            if ($session) { try { Run $session $line } catch { } }
        }
        if (-not $session) {
            Send @{ running = $false }
        } else {
            $properties = Await ($session.TryGetMediaPropertiesAsync()) $propertiesType
            $playback = $session.GetPlaybackInfo()
            $timeline = $session.GetTimelineProperties()
            $playing = "$($playback.PlaybackStatus)" -eq 'Playing'
            $position = $timeline.Position.TotalMilliseconds
            # Windows holds the position as of its last update, so the time since then belongs to it.
            if ($playing) {
                $age = ([DateTimeOffset]::Now - $timeline.LastUpdatedTime).TotalMilliseconds
                if ($age -gt 0 -and $age -lt 3600000) { $position += $age }
            }
            $duration = $timeline.EndTime.TotalMilliseconds
            if ($duration -gt 0 -and $position -gt $duration) { $position = $duration }

            $key = "$($properties.Artist)|$($properties.Title)|$($properties.AlbumTitle)"
            if ($key -ne $artKey) { $artKey = $key; $artPath = ''; $artTries = 0 }
            # Read again for the first few seconds: Spotify renames the song before it swaps the
            # picture, so the first one can still be that of the song before.
            if ($properties.Thumbnail -and $artTries -lt 8) {
                $artTries++
                try {
                    $source = Await ($properties.Thumbnail.OpenReadAsync()) $streamType
                    $reader = $asStream.Invoke($null, @($source))
                    $memory = New-Object System.IO.MemoryStream
                    $reader.CopyTo($memory)
                    if ($memory.Length -gt 0) {
                        $sha = [System.Security.Cryptography.SHA1]::Create()
                        # Named after the picture itself, so a changed picture is a new address.
                        $bytes = $memory.ToArray()
                        $name = [BitConverter]::ToString($sha.ComputeHash($bytes)).Replace('-', '')
                        $file = Join-Path $artFolder "$name.img"
                        if (-not (Test-Path $file)) { [System.IO.File]::WriteAllBytes($file, $bytes) }
                        $artPath = $file
                    }
                    $reader.Dispose()
                } catch { }
            }

            Send @{
                running  = $true
                playing  = $playing
                title    = "$($properties.Title)"
                artist   = "$($properties.Artist)"
                album    = "$($properties.AlbumTitle)"
                position = [long]$position
                duration = [long]$duration
                shuffle  = [bool]$playback.IsShuffleActive
                repeat   = "$($playback.AutoRepeatMode)"
                art      = $artPath
            }
        }
    } catch {
        Send @{ running = $false; problem = "$_" }
    }
    [System.Threading.Thread]::Sleep(500)
}
