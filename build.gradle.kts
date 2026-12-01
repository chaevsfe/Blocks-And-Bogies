import java.util.zip.ZipFile

plugins {
    id("fabric-loom") version "1.10.5"
}

val modId = property("mod_id") as String
version = property("mod_version") as String
group = property("maven_group") as String
base { archivesName = property("archives_base_name") as String }

repositories {
    fun mavenProviding(url: String, vararg groups: String) {
        exclusiveContent {
            forRepositories(maven(url)).filter { groups.forEach { includeGroupAndSubgroups(it) } }
        }
    }
    mavenProviding("https://maven.parchmentmc.org", "org.parchmentmc.data")
    mavenProviding("https://maven.createmod.net", "net.createmod", "dev.engine-room")
    mavenProviding("https://mvn.devos.one/snapshots", "com.simibubi.create", "com.tterrag.registrate_fabric", "io.github.tropheusj")
    mavenProviding("https://mvn.devos.one/releases", "io.github.fabricators_of_create.Porting-Lib")
    mavenProviding("https://raw.githubusercontent.com/Fuzss/modresources/main/maven", "fuzs.forgeconfigapiport")
    mavenProviding("https://maven.jamieswhiteshirt.com/libs-release", "com.jamieswhiteshirt")
    mavenProviding("https://api.modrinth.com/maven", "maven.modrinth")
}

configurations.configureEach {
    exclude(group = "dev.engine-room.flywheel", module = "flywheel-fabric-api-1.20.1")
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    mappings(loom.layered {
        officialMojangMappings { nameSyntheticMembers = false }
        parchment("org.parchmentmc.data:parchment-${property("minecraft_version")}:${property("parchment_version")}@zip")
    })
    modImplementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
    modImplementation("com.simibubi.create:create-fabric:${property("create_fabric_version")}") {
        exclude(group = "com.simibubi.create", module = "create-fabric-sources")
    }
    modCompileOnly("maven.modrinth:create-steam-n-rails:${property("railways_version")}") {
        isTransitive = false
    }
}

sourceSets.main {
    resources.srcDir("src/generated/resources")
}

loom {
    mixin {
        defaultRefmapName = "$modId.refmap.json"
    }
    runs {
        named("server") { runDir("run/server") }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 17
}

tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

tasks.processResources {
    exclude(".cache/**")
    val props = mapOf(
        "mod_id" to modId,
        "version" to project.version,
        "minecraft_version" to project.property("minecraft_version"),
        "fabric_loader_version" to project.property("fabric_loader_version"),
        "create_version_range" to project.property("create_version_range")
    )
    inputs.properties(props)
    filesMatching(listOf("fabric.mod.json", "pack.mcmeta")) { expand(props) }
}

val licenceFiles = listOf("LICENSE", "COPYING", "ASSETS-LICENSE", "NOTICE")
tasks.jar { from(licenceFiles) }
tasks.named<Jar>("sourcesJar") { from(licenceFiles) }

val containmentPrefixes = listOf("com/weido/create_bb/")

val checkJarContainment = tasks.register("checkJarContainment") {
    description = "Fails if the remapped jar or sources jar carries a class, source or nested jar outside the mod's own package."
    group = "verification"
    val archives = files(
        tasks.named<AbstractArchiveTask>("remapJar").flatMap { it.archiveFile },
        tasks.named<AbstractArchiveTask>("remapSourcesJar").flatMap { it.archiveFile }
    )
    dependsOn("remapJar", "remapSourcesJar")
    inputs.files(archives)
    val prefixes = containmentPrefixes
    doLast {
        val offenders = mutableListOf<String>()
        archives.forEach { archive ->
            ZipFile(archive).use { zip ->
                zip.entries().toList().map { it.name }.forEach { name ->
                    val code = name.endsWith(".class") || name.endsWith(".java")
                    val nested = name.startsWith("META-INF/jars/")
                    if ((code && prefixes.none { name.startsWith(it) }) || (nested && name.endsWith(".jar"))) {
                        offenders += archive.name + " -> " + name
                    }
                }
            }
        }
        if (offenders.isNotEmpty()) {
            throw GradleException("foreign entries:\n" + offenders.joinToString("\n") { "  $it" })
        }
    }
}

tasks.named("build") { dependsOn(checkJarContainment) }

val checkObjUvRange = tasks.register("checkObjUvRange") {
    val objFiles = sourceSets.main.get().resources.matching { include("**/*.obj") }
    val root = layout.projectDirectory.asFile
    val marker = layout.buildDirectory.file("checkObjUvRange/scanned.txt")
    inputs.files(objFiles).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.file(marker)
    doLast {
        val bad = mutableListOf<String>()
        var scanned = 0
        var coordinates = 0
        for (file in objFiles.files.sorted()) {
            scanned++
            file.useLines { lines ->
                lines.forEachIndexed { index, line ->
                    val parts = line.trim().split(Regex("\\s+"))
                    if (parts.first() == "vt") {
                        coordinates++
                        val values = parts.drop(1).map { it.toDoubleOrNull() }
                        if (values.any { it == null || it.isNaN() || it < 0.0 || it > 1.0 }) {
                            bad.add("${file.relativeTo(root).invariantSeparatorsPath}:${index + 1}: ${line.trim()}")
                        }
                    }
                }
            }
        }
        if (scanned == 0) {
            throw GradleException("checkObjUvRange found no .obj files")
        }
        if (bad.isNotEmpty()) {
            throw GradleException("OBJ texture coordinates outside [0,1]:\n" + bad.joinToString("\n"))
        }
        val out = marker.get().asFile
        out.parentFile.mkdirs()
        out.writeText("$scanned files, $coordinates texture coordinates\n")
    }
}

tasks.named("check") { dependsOn(checkObjUvRange) }
