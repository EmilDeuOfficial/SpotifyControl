<p align="center">
  <img src="img/title_transparent.png" alt="SpotifyControl">
</p>

> ## Without Spotify Premium only a limited version works
>
> **The full mod needs Spotify Premium.** Spotify only lets Premium accounts create the app the mod logs in
> with, and its Web API only lets Premium accounts control playback. Without Premium, use **local mode**: the
> mod then steers the Spotify app on your PC through the media controls of Windows. It shows the current song
> with its cover and lyrics and can play, pause and skip, but there is no search, no playlists, no liked
> songs and no queue. Windows only.

A Fabric mod that puts a Spotify client into Minecraft. Press Ctrl + M to open a full overlay in the
Spotify colour theme, log in with your own Spotify account, browse your library, search, manage
playlists and control playback without leaving the game. A listening party feature lets other players
on the server hear the same music, either through their own Spotify account or as a live audio stream
over Simple Voice Chat.

The mod talks to the official Spotify Web API. It does not decode, download or re-host Spotify audio
in sync mode, and broadcast mode captures whatever your operating system is already playing: on
Windows straight from the speakers with nothing to install, on other systems from a loopback device
you select yourself.

The world lyrics come from [LRCLIB](https://lrclib.net), a free and open lyrics database, because the
Spotify Web API offers no lyrics. Only the track title and the first artist are sent there, and nothing
at all once Lyrics in the world is switched off in the settings.

<p align="center">
  <img src="img/ingame.png" alt="The now playing HUD and the player bar in game">
</p>

<p align="center"><sub>Now playing HUD in any corner, and the full player bar without leaving the world</sub></p>

<p align="center">
  <img src="img/lyrics.png" alt="Synced lyrics floating word by word as 3D text in the world">
</p>

<p align="center"><sub>Live lyrics: every word of the song appears in the world the moment it is sung</sub></p>

<p align="center">
  <a href="https://ko-fi.com/emildeu"><img src="https://storage.ko-fi.com/cdn/kofi3.png?v=6" alt="Support me on Ko-fi" height="60"></a>
</p>

## Features

- Full-screen overlay in the Spotify colour theme (#121212 base, #1DB954 accent) with sidebar, search,
  library, playlist detail view and a bottom player bar
- OAuth 2.0 login with PKCE, no client secret needed, tokens stored locally and refreshed automatically
- Playback control: play, pause, next, previous, seek, volume, shuffle, repeat, queue and device transfer
- Starts the Spotify desktop app minimized in the background when no device is running, so you never have to open it yourself
- Library: your playlists, Liked Songs, recently played, top tracks, and per-playlist track lists
- Queue view with the current track on top, refreshed every 5 seconds, click any entry to jump to it
- Search across tracks, playlists, albums and artists with tabs for each result type
- Playlist management: create playlists, add and remove tracks, like and unlike tracks
- Album art rendered in game with rounded corners, downloaded on demand and cached as GPU textures
- Vector icons and panel corners rasterized at native screen resolution with anti-aliasing, so nothing looks blocky at any GUI scale
- Now-playing HUD in any screen corner with track, artist and a progress bar
- World lyrics: the synced lyrics of the playing song appear word by word as 3D text in front of you,
  each word on its own block, turned towards you once and then left in place. Words never cover each
  other, step aside for terrain, come closer and smaller in forests and caves, and move further ahead
  while you sprint. They fade out when their line ends, after a set time or beyond a set count, and the font, the
  fade times and the appear and disappear animation are picked from lists with a live preview in the settings
- A lyrics mark after every title in the track lists shows which songs have synced lyrics, and a
  lyrics button next to the queue button switches the world lyrics on and off
- Lyrics in colour: 14 colours and gradients from a list with a live preview, or your own colour and gradient from
  a colour picker, independent of the interface theme. 19 animations, among them one where every letter flies in
  on its own and one with a burst of sparks
- Lyrics through blocks: with Visible through blocks on, the words are drawn over everything, so terrain, clouds,
  creatures, water and particles cannot be in front of them
- Lyrics in step: lyrics are only taken from a copy of the song that has the length of your recording, and where
  copies disagree the timing most of them share is used. If a song is still off, Ctrl + Left and Ctrl + Right move
  its lyrics by 250 ms at a time, and the mod remembers that for the song
- Listening parties in two modes: SYNC keeps every member's own Spotify player on the same track and
  position, BROADCAST streams the host's desktop audio to the party through Simple Voice Chat
- Locational broadcast option so everyone within a configurable block radius hears the host, or static
  channels so only party members hear it anywhere in the world
- On Windows, BROADCAST captures the speakers through the sound system itself, so there is no Stereo
  Mix to enable and no virtual cable to install
- Overlay renders at its own GUI scale (2 by default) so it stays compact when the game runs at scale 3 or 4
- Mod Menu integration: the Configure button opens the overlay settings, also from the title screen
- Seven languages: English, German, Russian, Spanish, French, Japanese, Chinese

<p align="center">
  <img src="img/features.png" alt="Library, search, listening party and settings">
</p>

<p align="center"><sub>Library, search, listening parties and the settings, all inside the game</sub></p>

## Setup

The mod needs a Spotify application of your own, because Spotify does not allow shipping a client ID
inside a public mod.

1. Open [developer.spotify.com/dashboard](https://developer.spotify.com/dashboard) and create an app.
2. Add `http://127.0.0.1:8888/callback` as a redirect URI. If you change `callbackPort` in the config,
   use that port instead.
3. Copy the client ID from the app page.
4. In Minecraft, press Ctrl + M, open Settings in the sidebar and paste the client ID. The Help button next to the field opens the wiki page that explains it.
5. Click Connect to Spotify. A browser tab opens, you approve the scopes, and the tab closes itself.

Spotify only lets Premium accounts create the app in step 1, and playback control needs Premium on the
account that is logged in. A friend can log in through your app instead of making their own, but you have
to add their Spotify account under User Management in your app's settings on the dashboard first. Without
that, Spotify lets them confirm the login and then refuses the account, and the mod says so. Spotify limits
how many users an app can have.

Spotify also needs a playback device, because the Web API controls a Spotify player rather than being
one. You do not have to manage that yourself: when you press play and nothing is running, the mod
starts the Spotify desktop app minimized in the background, waits for it to show up as a device and
moves playback there. Any other device (web player, phone, speaker) works too and can be picked from
the device menu in the player bar.

## Without Premium: local mode

Local mode needs no login, no client ID and no Premium. Open the Spotify desktop app, play something, press
Ctrl + M in the game and click **Free account: local mode** under the Connect button. The mod then talks to
the app through the media controls of Windows, the same ones the media keys of a keyboard use.

| In local mode | |
|---|---|
| Title, artist, cover and progress in the overlay and the HUD | yes |
| Lyrics in the world | yes |
| Play, pause, next, previous, seek, shuffle, repeat | yes, as far as your Spotify account allows it |
| Volume, like, queue, devices, search, library, playlists | no, these only exist in the Web API |
| Listening parties | broadcast mode only, sync mode needs the Web API |

It works on Windows only, and the Spotify app has to run on the same PC. Free accounts keep the limits
Spotify itself puts on them, such as ads and limited skipping. Leave it with the button on the same page or
with "Local mode (no Premium)" in the settings; an earlier login is kept.

To reach the media controls the mod starts a small PowerShell script that ships inside the jar, and saves the
covers it gets to your temporary folder. Nothing about your account is read and nothing is sent anywhere
beyond the lyrics lookup described above.

## Listening parties

SYNC mode is the default. The host reports the current track URI and position to the server, the
server forwards it to every party member, and each member's client calls the Spotify API to play the
same track at the same position on their own account. Everyone needs their own Premium account. Audio
quality is whatever Spotify normally delivers, and no audio travels through the Minecraft server.

BROADCAST mode is for parties where the other players do not have Spotify. The client reads 20 ms
frames of 48 kHz stereo audio from the host's audio source, downmixes to mono, encodes them with the
Opus encoder provided by Simple Voice Chat, and sends them to the server. The server pushes the
frames into a Simple Voice Chat audio channel.

On Windows there is nothing to install and nothing to enable. The mod asks the sound system for the
mix that is going to the speakers and captures it there, so the audio source starts on "System sound
(automatic)" and a machine that has never been set up for this simply works. The price is that this
is the whole mix: Minecraft's own sound, notification sounds and voice chat from other applications
go out with the music. Mute what you do not want to send before starting the stream.

For Spotify and nothing else, the manual device choice is still there. Install a virtual audio cable
such as VB-Audio Virtual Cable, set Spotify alone to output to it in the Windows app volume settings
and select its input in the mod; only Spotify goes through the cable, so nothing else can leak into
the party. Stereo Mix, enabled in the Sound Control Panel, is the other manual option, but it carries
the whole desktop just as the automatic capture does.

On Linux and macOS the automatic capture does not apply and broadcast mode still needs a loopback
device, an input line that carries what the machine is playing back rather than what a microphone
hears. On Linux the "Monitor of" source of PipeWire or PulseAudio works as it is, on macOS a loopback
driver such as BlackHole does. A microphone is not a substitute: pick one and the party hears your
room instead of the music, and muting yourself in the voice chat does not help, because the capture
is a second line straight from the sound system. The mod lists the loopback devices first and marks
which entries look like an output and which look like a microphone, and it warns while streaming
from a microphone rather than claiming to send desktop audio.

## Configuration

Server side, `config/spotifycontrol/server.json`:

```json
{
  "enabled": true,
  "language": "en",
  "allowListeningParties": true,
  "allowAudioBroadcast": true,
  "maxPartySize": 20,
  "broadcastRangeBlocks": 0,
  "requireSameDimension": true,
  "maxAudioKilobitsPerSecond": 96,
  "announcePartyInChat": true,
  "broadcastNowPlayingToParty": true,
  "partyIdleTimeoutSeconds": 120
}
```

| Key | Meaning |
|---|---|
| `enabled` | Master switch, same as `/spotifycontrol off` |
| `language` | Language file used for server chat messages |
| `allowListeningParties` | Allow players to open listening parties at all |
| `allowAudioBroadcast` | Allow BROADCAST mode, ignored when Simple Voice Chat is missing |
| `maxPartySize` | Host plus members |
| `broadcastRangeBlocks` | 0 sends audio only to party members through static channels, any value above 0 opens a locational channel at the host with that radius so nearby players hear it too |
| `requireSameDimension` | Skip party members who are in another dimension (static channels only) |
| `maxAudioKilobitsPerSecond` | Reported to clients as the broadcast budget |
| `announcePartyInChat` | Send join and leave lines to the party |
| `broadcastNowPlayingToParty` | Forward track metadata, required for SYNC mode |
| `partyIdleTimeoutSeconds` | Close a broadcast party after this long without audio, 0 disables |

Client side, `config/spotifycontrol/client.json`:

```json
{
  "language": "en",
  "spotifyClientId": "",
  "callbackPort": 8888,
  "requireModifierKey": true,
  "modifierKey": "CONTROL",
  "playbackPollMillis": 2000,
  "showNowPlayingHud": true,
  "hudCorner": "TOP_RIGHT",
  "hudGuiScale": 2,
  "appMargin": 10,
  "startView": "HOME",
  "smoothGraphics": true,
  "hudMargin": 4,
  "overlayGuiScale": 2,
  "pauseGameOnOverlay": false,
  "blurBackground": true,
  "overlayVolumeStep": 5,
  "autoLaunchSpotify": true,
  "minimizeSpotifyWindow": true,
  "preferredDeviceName": "",
  "captureDeviceName": "",
  "captureVolumePercent": 100,
  "muteMinecraftMusicWhileListening": true,
  "showAlbumArt": true,
  "albumArtCacheSize": 128,
  "backgroundDim": 50,
  "accentColor": 0,
  "overlayKeyCode": -1,
  "scrollingTitles": true,
  "dimUnavailableTracks": true,
  "showTrackTime": true,
  "showShuffleRepeat": true,
  "showVolumeSlider": true,
  "showQueueButton": true,
  "showDeviceButton": true,
  "showLikeButton": true,
  "hudShowAlbumArt": true,
  "hudShowProgress": true,
  "hudShowArtist": true,
  "hudOnlyWhilePlaying": false,
  "pauseOnLeave": true,
  "closeSpotifyOnQuit": true,
  "worldLyrics": true,
  "lyricsWordsPerPiece": 1,
  "lyricsMinDistance": 10,
  "lyricsMaxDistance": 20,
  "lyricsSprintExtraDistance": 15,
  "lyricsTilt": true,
  "lyricsFont": "DEFAULT",
  "lyricsBold": true,
  "lyricsFadeInMillis": 250,
  "lyricsInStyle": "FADE",
  "lyricsFadeOutMillis": 1000,
  "lyricsOutStyle": "FADE",
  "lyricsColor": "THEME",
  "lyricsCustom1Hue": 30,
  "lyricsCustom1Saturation": 85,
  "lyricsCustom1Brightness": 100,
  "lyricsCustom2Hue": 200,
  "lyricsCustom2Saturation": 85,
  "lyricsCustom2Brightness": 100,
  "lyricsSeeThrough": false,
  "lyricsOffsetMillis": 0,
  "lyricsTrackOffsets": {},
  "lyricsTextSize": 75,
  "showLyricsButton": true,
  "localMode": false,
  "lyricsKept": 40,
  "lyricsKeepMode": "LINE",
  "lyricsSeconds": 5
}
```

| Key | Meaning |
|---|---|
| `spotifyClientId` | Client ID of your own Spotify app |
| `callbackPort` | Port of the local OAuth callback server, must match the redirect URI |
| `requireModifierKey` / `modifierKey` | Modifier that has to be held with the key bindings, one of CONTROL, SHIFT, ALT, NONE |
| `playbackPollMillis` | How often the client asks Spotify for the playback state while the app or overlay is on screen, between 1000 and 5000. Polling slows to 8 s while paused and to 30 s while nothing of the mod is visible, to stay well inside Spotify's rate limit |
| `hudCorner` | TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT or BOTTOM_RIGHT |
| `hudMargin` | Distance of the small overlay from its corner, both axes |
| `appMargin` | Distance between the screen edge and the app window, both axes |
| `startView` | Page the app opens on: HOME, SEARCH, LIBRARY or LIKED |
| `smoothGraphics` | Off draws the same vector shapes at a coarse resolution with hard edges, two screen pixels per block |
| `overlayGuiScale` | GUI scale the overlay renders at, independent of the game setting: 2 keeps it compact on 1080p and 1440p, 0 follows the game scale, never larger than the game scale |
| `pauseGameOnOverlay` | Pause singleplayer while the overlay is open |
| `autoLaunchSpotify` | Start the Spotify desktop app when you press play and no device is running, then move playback to it |
| `minimizeSpotifyWindow` | Start it minimized so it does not cover the game |
| `preferredDeviceName` | Device to prefer when several are available. Empty picks a computer, then the device that is already playing; speakers, TVs and speaker groups are only used when named here |
| `captureDeviceName` | Audio source for BROADCAST mode, picked in the overlay settings, empty for the automatic speaker capture on Windows |
| `captureVolumePercent` | Gain applied before Opus encoding, 0 to 200 |
| `muteMinecraftMusicWhileListening` | Stop the vanilla music manager while Spotify is playing |
| `albumArtCacheSize` | Number of album covers kept as GPU textures |
| `backgroundDim` | How strongly the game behind the overlay is darkened, 0 to 100 |
| `accentColor` | Accent palette: 0 green, 1 blue, 2 purple, 3 orange, 4 pink, 5 red |
| `hudGuiScale` | Gui scale the HUD renders at, same steps as `overlayGuiScale` |
| `overlayKeyCode` | GLFW code of the key that opens the overlay, -1 keeps the game's key binding |
| `scrollingTitles` | Slide titles that do not fit back and forth instead of cutting them off |
| `dimUnavailableTracks` | Grey out and block tracks Spotify reports as unplayable in your country |
| `showTrackTime`, `showShuffleRepeat`, `showVolumeSlider`, `showQueueButton`, `showDeviceButton`, `showLikeButton` | Individual parts of the player bar, all switchable in the overlay settings |
| `hudShowAlbumArt`, `hudShowProgress`, `hudShowArtist`, `hudOnlyWhilePlaying` | Parts and behaviour of the small now playing overlay |
| `pauseOnLeave` | Pause Spotify when leaving a world or server |
| `closeSpotifyOnQuit` | Close the Spotify desktop app when Minecraft closes |
| `worldLyrics` | Show the lyrics of the playing song as 3D text in the world. Looks lyrics up on LRCLIB |
| `lyricsWordsPerPiece` | How many words share one block |
| `lyricsMinDistance` / `lyricsMaxDistance` | Range in front of you, in blocks, where new words appear |
| `lyricsSprintExtraDistance` | Added to both distances while sprinting, on foot or flying |
| `lyricsTilt` | Tilt each word slightly at random, sideways and towards you |
| `lyricsFont` / `lyricsBold` | Font of the words and whether they are bold. `DEFAULT`, `UNIFONT`, `GALACTIC` and `ILLAGER` come with Minecraft, the last two being ciphers that cannot be read. The rest are bundled with the mod: `PACIFICO`, `LOBSTER`, `CAVEAT`, `MARKER`, `BANGERS`, `BEBAS`, `LUCKY`, `BLACKOPS`, `CREEPSTER`, `RIGHTEOUS`, `AUDIOWIDE`, `ORBITRON`, `TYPEWRITER`, `TERMINAL` and `PIXEL` |
| `lyricsFadeInMillis` / `lyricsFadeOutMillis` | How long a word takes to appear and to disappear, in milliseconds, 0 for instantly |
| `lyricsInStyle` / `lyricsOutStyle` | What a word does while it appears and disappears, on top of fading: `FADE`, `GROW`, `ZOOM`, `POP`, `ELASTIC`, `RISE`, `DROP`, `BOUNCE`, `SLIDE`, `SWOOP`, `ROLL`, `SPIN`, `FLIP`, `SWING`, `SHAKE`, `WAVE`, `ZIGZAG`, `LETTERS` (every letter flies in and out on its own) or `SPARKS` (a burst of sparks) |
| `lyricsTextSize` | Text size in percent |
| `lyricsColor` | Colour of the words, apart from the theme: `THEME`, `WHITE`, `GOLD`, `ROSE`, `SKY`, `MINT`, the gradients `LAVA`, `OCEAN`, `SUNSET`, `CANDY`, `AURORA` and `RAINBOW`, or `CUSTOM` and `CUSTOM_GRADIENT`, which are made from the two colours below |
| `lyricsCustom1Hue` / `lyricsCustom1Saturation` / `lyricsCustom1Brightness` | The first custom colour, hue in degrees, saturation and brightness in percent. Picked with the colour field in the settings |
| `lyricsCustom2Hue` / `lyricsCustom2Saturation` / `lyricsCustom2Brightness` | The second colour, the end of `CUSTOM_GRADIENT` |
| `lyricsSeeThrough` | Draw the words over the picture, so nothing in the world is in front of them, the way they show through blocks. They are turned towards you and keep their place in the world; on 1.21.9 to 1.21.11 it is rebuilt from your view, so it can drift a little while you walk |
| `lyricsOffsetMillis` | Moves all lyrics earlier (positive) or later (negative), in milliseconds |
| `lyricsTrackOffsets` | Song to milliseconds, set with Ctrl + Left and Ctrl + Right while the song plays. Added to `lyricsOffsetMillis` |
| `showLyricsButton` | Show the lyrics button next to the queue button |
| `localMode` | Steer the Spotify app on this PC through the Windows media controls, for accounts without Premium |
| `lyricsKeepMode` | When words fade out: LINE when their line ends, COUNT beyond `lyricsKept` words, SECONDS after `lyricsSeconds` |
| `lyricsKept` / `lyricsSeconds` | Word count and lifetime used by the modes above |

Tokens live in `config/spotifycontrol/tokens.json`. Delete the file or use Log out in the overlay
settings to disconnect the account.

<p align="center">
  <img src="img/colours.png" alt="The same view in six accent colours">
</p>

<p align="center"><sub>Six accent palettes, switched in the settings without a restart</sub></p>

## Key bindings

All bindings are rebindable in the vanilla Controls screen under the SpotifyControl category. With
`requireModifierKey` on, the configured modifier has to be held as well.

| Binding | Default | Action |
|---|---|---|
| Open Spotify overlay | Ctrl + M | Open the overlay |
| Play / Pause | Ctrl + K | Toggle playback |
| Next track | Ctrl + . | Skip forward |
| Previous track | Ctrl + , | Skip back |
| Volume up | Ctrl + Page Up | Raise volume by `overlayVolumeStep` |
| Volume down | Ctrl + Page Down | Lower volume by `overlayVolumeStep` |
| Toggle now-playing HUD | Ctrl + H | Show or hide the HUD |
| Lyrics earlier (this song) | Ctrl + Left | Show the lyrics of the playing song 250 ms earlier |
| Lyrics later (this song) | Ctrl + Right | Show the lyrics of the playing song 250 ms later |

## Permissions

| Permission | Description | Default |
|---|---|---|
| Permission level 2 (OP) | `/spotifycontrol on`, `off`, `reload` | OP |
| Permission level 0 | `/spotifycontrol status` and all `party` subcommands | Everyone |

Permissions use the vanilla permission levels 0 to 4. For per-node control, use the
[Fabric Permissions API](https://github.com/lucko/fabric-permissions-api) or LuckPerms Fabric.

## Commands

| Command | Description |
|---|---|
| `/spotifycontrol on` | Enable the mod globally |
| `/spotifycontrol off` | Disable the mod globally and close all parties |
| `/spotifycontrol status` | Show current state, party count, listener count and voice chat status |
| `/spotifycontrol reload` | Reload the server config and push it to all clients |
| `/spotifycontrol party start [sync\|broadcast]` | Open a listening party, SYNC when no mode is given |
| `/spotifycontrol party stop` | Close your listening party |
| `/spotifycontrol party join <host>` | Join another player's listening party |
| `/spotifycontrol party leave` | Leave the party you are in |
| `/spotifycontrol party invite <player>` | Send an invite line to a player |

Alias: `/sc`, full command: `/spotifycontrol`

## Supported versions

Two jars cover 1.21 through 1.21.11 and 26.1 through 26.4. Minecraft broke the client API six times during that line, so
the mod carries one implementation per generation and picks the right one when it starts.

| Minecraft | Implementation | What changed in that generation |
|---|---|---|
| 1.21, 1.21.1 | `platform.impl.a` | Baseline |
| 1.21.2 to 1.21.4 | `platform.impl.b` | `GuiGraphics.blit` takes a `RenderType` factory |
| 1.21.5 | `platform.impl.c` | `DynamicTexture` needs a label supplier |
| 1.21.6 to 1.21.8 | `platform.impl.d` | Render pipelines, `Matrix3x2fStack` replaces `PoseStack` |
| 1.21.9, 1.21.10 | `platform.impl.e` | Input events became records, key bindings need a `KeyMapping.Category` |
| 1.21.11 | `platform.impl.f` | `ResourceLocation` renamed to `Identifier`, `Util` moved, permission sets |
| 26.1, 26.1.1, 26.1.2 | `platform.impl.g` | Unobfuscated, Java 25, `GuiGraphics` became `GuiGraphicsExtractor` |
| 26.2 | `platform.impl.g` | The open screen moved into `Gui`, entity types moved to `EntityTypes` |
| 26.3 | `platform.impl.g` | SDL instead of GLFW: new key and mouse button numbers |
| 26.4 | `platform.impl.g` | Textures and screen drawing reworked |

Each implementation is two classes. Everything else, roughly 60 classes, is shared and compiles to
byte-identical code on every generation. The 1.21 line is one file, `SpotifyControl_1.3_1.21.x_BETA.jar`.

The 26.x releases have a jar of their own, `SpotifyControl_1.3_26.x_BETA.jar`, because from 26.1 on
Minecraft ships unobfuscated and needs Java 25. It carries one variant each for 26.1.x, 26.2, 26.3 and
26.4 inside it, and Fabric Loader picks the one that fits the game.

## Requirements

| | |
|---|---|
| Minecraft | 1.21 to 1.21.11 (the `1.21.x` jar), 26.1 to 26.4 (the `26.x` jar) |
| Fabric Loader | 0.16+ |
| Fabric API | Latest for your Minecraft version |
| Java | 21+ for 1.21.x, 25+ for 26.x |
| Simple Voice Chat | 2.5+, optional, only for BROADCAST mode |
| Mod Menu | Optional, adds a Configure button |
| Spotify | Premium for the full mod. Without it only local mode, on Windows |

Forge, NeoForge and Quilt are not supported.

## Installation

1. Install Fabric Loader 0.16 or newer.
2. Drop Fabric API into `mods/`.
3. Drop one jar into `mods/`: `SpotifyControl_1.3_1.21.x_BETA.jar` for Minecraft 1.21 to 1.21.11, or
   `SpotifyControl_1.3_26.x_BETA.jar` for Minecraft 26.1 to 26.4.
4. For listening parties, install the mod on the server as well. For BROADCAST mode, install Simple
   Voice Chat on both sides.
5. Start the game once, then follow the Setup section.

## How it works

Authentication uses the OAuth 2.0 authorization code flow with PKCE. The client generates a verifier,
opens the Spotify consent page through `Util.getPlatform().openUri`, and runs a
`com.sun.net.httpserver.HttpServer` bound to 127.0.0.1 for the single callback request. Access tokens
are refreshed on demand inside `SpotifyApi.raw`, which also retries once on HTTP 401 and honours the
`Retry-After` header on HTTP 429. All API traffic runs on one daemon thread so the render thread never
blocks on a network call.

Rendering avoids texture atlases and ships no icon PNGs. Every icon is a signed distance field
composed in `IconShapes` from circles, capsules, boxes, arcs and triangles. `RasterCache` evaluates
the field at the exact pixel size the icon will occupy on screen (GUI size times GUI scale), turns the
distance into anti-aliased coverage, encodes the result as an in-memory PNG and hands it to
`NativeImage.read`, which is the one image entry point that stayed stable across the whole 1.21 line.
The texture is then drawn at a one-to-one pixel mapping, so there is no resampling and no blur.
Rounded panels use the same trick for their four corners and straight fills for the rest, and album
art gets its rounded corners from inverted corner masks drawn on top. Album art itself is decoded
with `NativeImage.read` and registered as a `DynamicTexture`. Minecraft changed that part of the client API six times during the 1.21 line, so
every call that moved sits behind the `PlatformApi` interface. Six implementations live in
`src/platform-a` through `src/platform-f`, each compiled against its own Minecraft version, and the
universal jar bundles all six of them side by side. On first use `Platform`
reads the Minecraft version from Fabric Loader and loads the matching implementation by name. The
other five are never class-loaded, so their incompatible bytecode is never verified.

That split only works because the remaining code is genuinely version-independent. Of the 69 distinct
Minecraft methods the shared classes call, 66 keep the same intermediary name and descriptor across
all twelve releases. The three that do not, `GuiGraphics.drawString` (return type changed),
`ServerPlayer.sendSystemMessage` (renamed) and `ServerPlayer.level` (return type changed), go through
the platform layer as well. With those wrapped, the shared classes compile to byte-identical output on
every generation, which the build verifies by diffing the remapped jars.

Party state travels over three custom payloads registered with `PayloadTypeRegistry`. The host's
client sends `now_playing` whenever the track changes or every five seconds, the server fans it out to
party members, and members in SYNC mode call the Spotify API to match track and position when the
drift exceeds 2.5 seconds. In BROADCAST mode the client encodes 960-sample Opus frames with the
encoder from the Simple Voice Chat client API and sends them as `audio_frame` packets. The server
relays each frame straight into a `StaticAudioChannel` per listener, or into one
`LocationalAudioChannel` at the host position when `broadcastRangeBlocks` is above 0. Simple Voice
Chat classes are only touched behind a `FabricLoader.isModLoaded("voicechat")` check, so the mod runs
normally without it.

## Building

```bash
./build-universal.ps1
```

This compiles the mod once per API generation (1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10 and 1.21.11)
into `build/generations/` and merges the six results into `versions/v1.3/SpotifyControl_1.3_1.21.x.jar`:
the shared classes come from the first build, the `platform.impl.*` package from each. The two steps
by hand are `./gradlew build stageGenerationJar -Pmc=<version>` per generation and `./gradlew
universalJar` for the merge. A plain `./gradlew build -Pmc=1.21.8` still produces a development jar
for one version in `build/libs/`, useful for running the game from the IDE.

The 26.x jar is a build of its own in `mc26/`, with its own Gradle wrapper and Java 25:

```bash
./mc26/build-all.ps1
```

It compiles the sources in `src/` once per 26.x release line, rewriting the names Minecraft changed on
the way, adds the platform implementation in `mc26/src`, and packs the four results into
`versions/v1.3/SpotifyControl_1.3_26.x.jar`.

`versions.properties` is the build matrix: one line per Minecraft version, carrying the Fabric API
version and the platform source set. Adding a new Minecraft version means adding a line there, a new
source set only if that release broke another client API, and an entry in `generationRepresentatives`
in `build.gradle.kts` if it opened a new generation.

## Source

[github.com/EmilDeuOfficial/SpotifyControl](https://github.com/EmilDeuOfficial/SpotifyControl)

## Credits

The extra lyrics fonts are bundled unmodified from the [Google Fonts](https://github.com/google/fonts)
repository: Pacifico, Lobster, Caveat, Bangers, Bebas Neue, Black Ops One, Creepster, Righteous, Audiowide, Orbitron, VT323 and Press Start 2P under the SIL Open Font
License 1.1, and Permanent Marker, Luckiest Guy and Special Elite under the Apache License 2.0. The license texts are in the `licenses`
folder of the jar.

## License

[MIT with the Commons Clause](https://github.com/EmilDeuOfficial/SpotifyControl/blob/main/LICENSE): you may
use, change and share the mod for free, but you may not sell it, neither as it is nor changed. Releases up to
1.2 were published under plain MIT. Bundled fonts keep their own licenses.

Spotify is a trademark of Spotify AB, which is not affiliated with this project.
