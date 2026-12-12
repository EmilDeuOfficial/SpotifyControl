// Build for Minecraft 26.x. A build of its own, because from 26.1 on the game ships unobfuscated:
// no mappings, no remapping, Java 25. The sources are the ones of the 1.21 build in ../src, with the
// names Minecraft changed rewritten on the way, plus the 26.x platform implementation in src/java.
plugins {
    id("net.fabricmc.fabric-loom") version "1.20.2"
}

val minecraftVersion = (findProperty("mc") ?: "26.1") as String
val fabricApi = mapOf(
    "26.1" to "0.145.1+26.1",
    "26.1.1" to "0.145.4+26.1.1",
    "26.1.2" to "0.155.4+26.1.2",
    "26.2" to "0.161.1+26.2",
    "26.3" to "0.169.0+26.3",
    "26.4" to "0.169.3+26.4"
)[minecraftVersion] ?: throw GradleException("Unknown Minecraft version $minecraftVersion")

val modVersion = Regex("mod_version=(.+)").find(file("../gradle.properties").readText())!!.groupValues[1].trim()
version = "$modVersion+$minecraftVersion"
base.archivesName.set("SpotifyControl")

repositories {
    maven("https://maven.maxhenkel.de/repository/public") { name = "Max Henkel" }
    maven("https://maven.terraformersmc.com/releases") { name = "TerraformersMC" }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    implementation("net.fabricmc:fabric-loader:0.20.1")
    implementation("net.fabricmc.fabric-api:fabric-api:$fabricApi")
    compileOnly("de.maxhenkel.voicechat:voicechat-api:2.5.31")
    compileOnly("com.terraformersmc:modmenu:18.1.0-beta.2")
}

// 26.1.x share one variant, every later minor release changed enough to need its own. The variants
// travel together in one jar, see universalJar below.
val minor = minecraftVersion.split(".")[1].toInt()
val jarLabel = if (minor == 1) "26.1.x" else "26.$minor"
val minecraftDependency = if (minor == 1) ">=26.1 <26.2" else "~26.$minor"

// What Minecraft renamed, applied to the sources on the way into the build. Each release adds to
// what the one before changed.
val rewrites = mutableListOf<Pair<Regex, (MatchResult) -> String>>()
fun rewrite(pattern: String, replacement: (MatchResult) -> String) {
    rewrites.add(Regex(pattern) to replacement)
}
rewrite("\\bGuiGraphics\\b") { "GuiGraphicsExtractor" }
rewrite("\\b(searchBox|newPlaylistBox|clientIdBox|portBox)\\.render\\(") { "${it.groupValues[1]}.extractRenderState(" }
rewrite("\\.displayClientMessage\\((.*), true\\);") { ".sendOverlayMessage(${it.groupValues[1]});" }
rewrite("playC2S\\(\\)") { "serverboundPlay()" }
rewrite("playS2C\\(\\)") { "clientboundPlay()" }
if (minor >= 2) {
    // The open screen and the hidden interface moved from the client and its options into Gui.
    rewrite("\\bclient\\.screen\\b") { "client.gui.screen()" }
    rewrite("(Minecraft\\.getInstance\\(\\)|\\bclient)\\.setScreen\\(") { "${it.groupValues[1]}.gui.setScreen(" }
    rewrite("\\bclient\\.options\\.hideGui\\b") { "client.gui.hud.isHidden()" }
    rewrite("\\bEntityType\\.TEXT_DISPLAY\\b") { "net.minecraft.world.entity.EntityTypes.TEXT_DISPLAY" }
}
if (minor >= 3) {
    // GLFW is gone. The game names the keys itself and numbers them differently.
    val renamed = mapOf(
        "ENTER" to "RETURN", "KP_ENTER" to "NUMPADENTER", "LEFT_CONTROL" to "LCONTROL",
        "RIGHT_CONTROL" to "RCONTROL", "LEFT_SHIFT" to "LSHIFT", "RIGHT_SHIFT" to "RSHIFT",
        "LEFT_ALT" to "LALT", "RIGHT_ALT" to "RALT", "PAGE_UP" to "PAGEUP", "PAGE_DOWN" to "PAGEDOWN",
        "F25" to "F12"
    )
    rewrite("import org\\.lwjgl\\.glfw\\.GLFW;") { "import com.mojang.blaze3d.platform.InputConstants;" }
    rewrite("GLFW\\.glfwGetKeyName\\(code, 0\\)") { "InputConstants.Type.KEYSYM.getOrCreate(code).getDisplayName().getString()" }
    rewrite("GLFW\\.GLFW_KEY_(\\w+)") { "InputConstants.KEY_" + (renamed[it.groupValues[1]] ?: it.groupValues[1]) }
    rewrite("isKeyDown\\(client\\.getWindow\\(\\), key\\)") { "isKeyDown(key)" }
    rewrite("InputConstants\\.Type\\.KEYSYM, ") { "" }
    rewrite("InputConstants\\.Type\\.KEYSYM\\b") { "InputConstants.Type.KEYBOARD" }
    rewrite("\\bevent\\.scancode\\(\\)") { "event.keycode()" }
    rewrite("Util\\.getPlatform\\(\\)\\.openUri\\(") { "com.mojang.blaze3d.Blaze3D.openUri(" }
}
if (minor >= 4) {
    rewrite("import net\\.minecraft\\.client\\.renderer\\.RenderPipelines;") { "" }
    rewrite("\\bRenderPipelines\\.GUI_TEXTURED\\b") { "net.minecraft.client.gui.GuiPipeline.TEXTURED" }
    rewrite("\\bCommands\\.(LEVEL_\\w+)") { "net.minecraft.commands.CommandPermissionLevels.${it.groupValues[1]}" }
    // Screens and widgets take only the extractor now, which carries the cursor and the frame time.
    rewrite("\\b(searchBox|newPlaylistBox|clientIdBox|portBox)\\.extractRenderState\\(graphics, mouseX, mouseY, partialTick\\)") { "${it.groupValues[1]}.extractRenderState(graphics)" }
    rewrite("void (extractRenderState|extractBackground)\\(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick\\)") { "void ${it.groupValues[1]}(GuiGraphicsExtractor graphics)" }
    rewrite("\\boverlay\\.render\\(graphics, mouseX, mouseY, partialTick\\)") { "overlay.render(graphics, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks())" }
    rewrite("\\(graphics, delta\\) -> renderer\\.accept\\(graphics\\)") { "graphics -> renderer.accept(graphics)" }
    rewrite("\\bextractPanorama\\(graphics, partialTick\\)") { "extractPanorama(graphics)" }
    rewrite("new KeyEvent\\(keyCode, scanCode, modifiers\\)") { "new KeyEvent(keyCode, scanCode, modifiers, false)" }
}

fun rewritten(name: String, source: String) = tasks.register<Sync>(name) {
    from(source)
    into(layout.buildDirectory.dir(name))
    filteringCharset = "UTF-8"
    // The rewrite rules live in this script, which Gradle does not see as an input of the copy.
    outputs.upToDateWhen { false }
    filter { line: String ->
        rewrites.fold(line) { text, (pattern, replacement) -> pattern.replace(text, replacement) }
    }
}

val sharedSources = rewritten("shared-sources", "../src/main/java")
val platformSources = rewritten("platform-sources", "src/java")

sourceSets.main {
    java.setSrcDirs(listOf(sharedSources, platformSources,
        if (minor >= 4) "src/textures-provider" else "src/textures-dynamic"))
    resources.setSrcDirs(listOf("../src/main/resources"))
}

tasks.processResources {
    filteringCharset = "UTF-8"
    inputs.property("version", project.version)
    inputs.property("minecraft_dependency", minecraftDependency)
    filesMatching("fabric.mod.json") {
        expand(mapOf("version" to "$modVersion+$jarLabel", "minecraft_dependency" to minecraftDependency))
        filter { line: String ->
            line.replace("\"java\": \">=21\"", "\"java\": \">=25\"")
        }
    }
    filesMatching("spotifycontrol.mixins.json") {
        filter { line: String? ->
            if (line == null || line.contains("\"refmap\"")) "" else line.replace("JAVA_21", "JAVA_25")
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.encoding = "UTF-8"
}

// One variant per release line, kept side by side until universalJar packs them.
val variantDir = layout.projectDirectory.dir("variants")
val variantLabels = listOf("26.1.x", "26.2", "26.3", "26.4")

tasks.jar {
    archiveFileName.set("SpotifyControl-$jarLabel.jar")
    destinationDirectory.set(variantDir)
}

// The jar players install: it carries every variant inside it (jar in jar), and Fabric Loader picks
// the one whose Minecraft range fits the game. Merging the classes themselves is not possible, the
// variants are compiled against different names and different key codes.
val bundleModJson = tasks.register("bundleModJson") {
    val output = layout.buildDirectory.file("bundle/fabric.mod.json")
    inputs.property("modVersion", modVersion)
    outputs.file(output)
    doLast {
        val nested = variantLabels.joinToString(",\n") { "    { \"file\": \"META-INF/jars/SpotifyControl-$it.jar\" }" }
        val target = output.get().asFile
        target.parentFile.mkdirs()
        target.writeText("""{
  "schemaVersion": 1,
  "id": "spotifycontrol_26",
  "version": "$modVersion",
  "name": "SpotifyControl for 26.x",
  "description": "Carries SpotifyControl for every Minecraft 26.x release. The loader picks the matching one.",
  "authors": ["EmilDeuOfficial"],
  "license": "LicenseRef-MIT-Commons-Clause",
  "environment": "*",
  "jars": [
$nested
  ],
  "depends": {
    "minecraft": ">=26.1 <26.5",
    "spotifycontrol": "*"
  },
  "custom": { "modmenu": { "badges": ["library"] } }
}
""")
    }
}

tasks.register<Jar>("universalJar") {
    val files = variantLabels.map { variantDir.file("SpotifyControl-$it.jar").asFile }
    from(bundleModJson)
    from("../LICENSE")
    from(files) { into("META-INF/jars") }
    archiveFileName.set("SpotifyControl_${modVersion}_26.x.jar")
    destinationDirectory.set(layout.projectDirectory.dir("../versions/v$modVersion"))
    doFirst {
        val missing = files.filterNot { it.exists() }
        if (missing.isNotEmpty()) {
            throw GradleException("Build every variant first (build-all.ps1), missing: ${missing.joinToString { it.name }}")
        }
    }
}
