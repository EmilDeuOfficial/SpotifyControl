package de.emilo.spotifycontrol.spotify;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.emilo.spotifycontrol.SpotifyControl;
import de.emilo.spotifycontrol.spotify.model.PlaybackState;
import de.emilo.spotifycontrol.spotify.model.Track;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;

/**
 * The Spotify desktop app on this PC, reached through the media controls of Windows.
 *
 * <p>This is what local mode runs on. It needs no account, client id or Premium: it reads and
 * steers the running app the way the media keys of a keyboard do, so it offers what those offer -
 * what is playing, play, pause, skip, seek, shuffle and repeat. Lists, search and the queue only
 * exist in the Web API and are not available here.</p>
 *
 * <p>Java cannot call the Windows media API itself, so a small PowerShell script that ships with
 * the mod does, and the two talk over its input and output.</p>
 */
final class LocalSpotify {

    private static final String SCRIPT = "/assets/spotifycontrol/local/windows_media.ps1";
    /** A helper that ended or never answered is not started again more often than this. */
    private static final long RESTART_MILLIS = 15_000L;

    /** What the script last said, and when it arrived. */
    record Snapshot(boolean running, PlaybackState state, long arrivedNanos) {
    }

    private static final Snapshot NOTHING = new Snapshot(false, PlaybackState.IDLE, 0L);

    private Process process;
    private OutputStream commands;
    private long startedAtMillis;
    private volatile Snapshot snapshot = NOTHING;

    static boolean supported() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    Snapshot snapshot() {
        return snapshot;
    }

    /** Starts the helper if it is not running. Cheap to call every tick. */
    synchronized void start() {
        if (process != null && process.isAlive()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - startedAtMillis < RESTART_MILLIS) {
            return;
        }
        startedAtMillis = now;
        snapshot = NOTHING;
        try {
            Path script = Path.of(System.getProperty("java.io.tmpdir"), "spotifycontrol-media.ps1");
            try (InputStream source = LocalSpotify.class.getResourceAsStream(SCRIPT)) {
                if (source == null) {
                    throw new IOException("the helper script is missing from the jar");
                }
                Files.copy(source, script, StandardCopyOption.REPLACE_EXISTING);
            }
            Process started = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive",
                    "-ExecutionPolicy", "Bypass", "-File", script.toString())
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            process = started;
            commands = started.getOutputStream();
            Thread reader = new Thread(() -> read(started), "SpotifyControl-Local");
            reader.setDaemon(true);
            reader.start();
        } catch (IOException e) {
            SpotifyControl.LOGGER.warn("Local mode could not start its helper", e);
        }
    }

    /** Ends the helper. Closing its input is what tells it to leave. */
    synchronized void stop() {
        startedAtMillis = 0L;
        snapshot = NOTHING;
        if (process == null) {
            return;
        }
        try {
            commands.close();
        } catch (IOException e) {
            process.destroy();
        }
        process = null;
        commands = null;
    }

    /** Sends one command, such as "toggle", "next" or "seek 61000". */
    synchronized void send(String command) {
        if (commands == null) {
            return;
        }
        try {
            commands.write((command + "\n").getBytes(StandardCharsets.UTF_8));
            commands.flush();
        } catch (IOException e) {
            SpotifyControl.LOGGER.debug("The local mode helper no longer takes commands", e);
        }
    }

    private void read(Process source) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(source.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                synchronized (this) {
                    // A line still on the way from a helper that has been stopped must not come back.
                    if (process != source) {
                        return;
                    }
                }
                try {
                    snapshot = parse(JsonParser.parseString(line).getAsJsonObject());
                } catch (RuntimeException e) {
                    SpotifyControl.LOGGER.debug("Unreadable line from the local mode helper: {}", line);
                }
            }
        } catch (IOException e) {
            SpotifyControl.LOGGER.debug("The local mode helper ended", e);
        }
    }

    private static Snapshot parse(JsonObject json) {
        if (json.has("error")) {
            SpotifyControl.LOGGER.warn("Local mode is not available: {}", json.get("error").getAsString());
        }
        if (!json.has("running") || !json.get("running").getAsBoolean()) {
            return new Snapshot(false, PlaybackState.IDLE, System.nanoTime());
        }
        String title = json.get("title").getAsString();
        if (title.isEmpty()) {
            return new Snapshot(true, PlaybackState.IDLE, System.nanoTime());
        }
        String artist = json.get("artist").getAsString();
        String art = json.get("art").getAsString();
        // Windows names no id. Title and artist stand in for one, which is what tells a new song
        // apart and what the lyrics of a song are remembered under.
        String uri = "local:" + Integer.toHexString((title + "\n" + artist).hashCode());
        Track track = new Track(uri, "", title, artist, List.of(new Track.Credit("", artist)),
                json.get("album").getAsString(), art.isEmpty() ? "" : Path.of(art).toUri().toString(),
                json.get("duration").getAsLong(), false, true);
        String repeat = switch (json.get("repeat").getAsString()) {
            case "Track" -> "track";
            case "List" -> "context";
            default -> "off";
        };
        PlaybackState state = new PlaybackState(true, json.get("playing").getAsBoolean(), track,
                json.get("position").getAsLong(), json.get("shuffle").getAsBoolean(), repeat, -1, "",
                "Spotify", "");
        return new Snapshot(true, state, System.nanoTime());
    }
}
