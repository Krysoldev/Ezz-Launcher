package io.ezz.launcher.core.minecraft.version

import io.ezz.launcher.core.minecraft.launch.LaunchArgumentBuilder
import io.ezz.launcher.core.minecraft.manifest.VersionMerger
import io.ezz.launcher.core.model.account.OfflineAccount
import io.ezz.launcher.core.model.instance.Instance
import io.ezz.launcher.core.model.minecraft.Library
import io.ezz.launcher.core.model.minecraft.Rule
import io.ezz.launcher.core.model.minecraft.VersionInfo
import io.ezz.launcher.core.storage.path.DefaultPathProvider
import okio.Path.Companion.toPath
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Comprehensive compatibility, stability, and classpath integrity test suite
 * across all Minecraft versions supported by Ezz Launcher (1.16.x through 1.26.x).
 */
class VersionMatrixCompatibilityTest {

    private lateinit var tempDir: File
    private lateinit var pathProvider: DefaultPathProvider

    // All Minecraft versions supported across all version families in Ezz Launcher
    private val allSupportedVersions = listOf(
        // 1.16.x family (Java 8)
        "1.16", "1.16.1", "1.16.2", "1.16.3", "1.16.4", "1.16.5",
        // 1.17.x family (Java 17)
        "1.17", "1.17.1",
        // 1.18.x family (Java 17)
        "1.18", "1.18.1", "1.18.2",
        // 1.19.x family (Java 17)
        "1.19", "1.19.1", "1.19.2", "1.19.3", "1.19.4",
        // 1.20.x family (Java 17 for <=1.20.4, Java 21 for 1.20.5+)
        "1.20", "1.20.1", "1.20.2", "1.20.3", "1.20.4", "1.20.5", "1.20.6",
        // 1.21.x family (Java 21)
        "1.21", "1.21.1", "1.21.2", "1.21.3", "1.21.4", "1.21.11",
        // 1.26.x snapshot/experimental family (Java 21)
        "26.1", "26.2", "26.3", "1.26", "1.26.1", "1.26.2"
    )

    @BeforeTest
    fun setUp() {
        tempDir = File(System.getProperty("java.io.tmpdir"), "ezz_version_matrix_test_${System.nanoTime()}")
        tempDir.mkdirs()
        pathProvider = DefaultPathProvider(tempDir.absolutePath.toPath())
    }

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun testVersionMergerDeduplication_OverridesOlderAsm() {
        // Reproduce the previous 1.21.4 failure:
        // Child (Fabric 0.19.5): asm 9.10.1
        // Parent (Minecraft 1.21.4): asm 9.6
        val child = VersionInfo(
            id = "fabric-loader-0.19.5-1.21.4",
            libraries = listOf(
                Library(name = "org.ow2.asm:asm:9.10.1"),
                Library(name = "org.ow2.asm:asm-analysis:9.10.1"),
                Library(name = "org.ow2.asm:asm-commons:9.10.1"),
                Library(name = "org.ow2.asm:asm-tree:9.10.1"),
                Library(name = "org.ow2.asm:asm-util:9.10.1"),
                Library(name = "net.fabricmc:sponge-mixin:0.17.4+mixin.0.8.7"),
                Library(name = "net.fabricmc:fabric-loader:0.19.5")
            )
        )

        val parent = VersionInfo(
            id = "1.21.4",
            libraries = listOf(
                Library(name = "org.ow2.asm:asm:9.6"), // Older ASM in vanilla!
                Library(name = "com.google.guava:guava:33.3.1-jre"),
                Library(name = "com.google.code.gson:gson:2.11.0")
            )
        )

        val merged = VersionMerger.merge(child, parent)

        // Verify ASM deduplication
        val asmBaseLibs = merged.libraries.filter { it.name.startsWith("org.ow2.asm:asm:") }
        assertEquals(1, asmBaseLibs.size, "Merged libraries must contain exactly ONE org.ow2.asm:asm library")
        assertEquals("org.ow2.asm:asm:9.10.1", asmBaseLibs.first().name, "Child loader's ASM must override parent's older ASM")

        // Verify total ASM libraries
        val allAsmLibs = merged.libraries.filter { it.name.startsWith("org.ow2.asm:") }
        assertEquals(5, allAsmLibs.size, "Must have exactly 5 ASM libraries from child, none from parent")
        assertTrue(allAsmLibs.none { it.name.contains("9.6") }, "Parent's older asm 9.6 must be completely excluded")
    }

    @Test
    fun testVersionMergerDeduplication_NettyGsonGuavaLog4j() {
        val child = VersionInfo(
            id = "loader-test",
            libraries = listOf(
                Library(name = "com.google.guava:guava:33.5.0-jre"),
                Library(name = "com.google.code.gson:gson:2.13.2"),
                Library(name = "io.netty:netty-buffer:4.1.118.Final"),
                Library(name = "org.apache.logging.log4j:log4j-core:2.24.2")
            )
        )

        val parent = VersionInfo(
            id = "vanilla-test",
            libraries = listOf(
                Library(name = "com.google.guava:guava:32.1.2-jre"),
                Library(name = "com.google.code.gson:gson:2.10.1"),
                Library(name = "io.netty:netty-buffer:4.1.97.Final"),
                Library(name = "org.apache.logging.log4j:log4j-core:2.19.0"),
                Library(name = "com.mojang:authlib:6.0.57")
            )
        )

        val merged = VersionMerger.merge(child, parent)

        assertEquals(1, merged.libraries.count { it.name.startsWith("com.google.guava:guava:") })
        assertEquals("com.google.guava:guava:33.5.0-jre", merged.libraries.first { it.name.startsWith("com.google.guava:guava:") }.name)

        assertEquals(1, merged.libraries.count { it.name.startsWith("com.google.code.gson:gson:") })
        assertEquals("com.google.code.gson:gson:2.13.2", merged.libraries.first { it.name.startsWith("com.google.code.gson:gson:") }.name)

        assertEquals(1, merged.libraries.count { it.name.startsWith("io.netty:netty-buffer:") })
        assertEquals("io.netty:netty-buffer:4.1.118.Final", merged.libraries.first { it.name.startsWith("io.netty:netty-buffer:") }.name)

        assertEquals(1, merged.libraries.count { it.name.startsWith("org.apache.logging.log4j:log4j-core:") })
        assertEquals("org.apache.logging.log4j:log4j-core:2.24.2", merged.libraries.first { it.name.startsWith("org.apache.logging.log4j:log4j-core:") }.name)

        // Parent unique library preserved
        assertTrue(merged.libraries.any { it.name.startsWith("com.mojang:authlib:") })
    }

    @Test
    fun testVersionMergerDeduplication_PreservesDistinctNativeClassifiers() {
        val parent = VersionInfo(
            id = "vanilla-lwjgl",
            libraries = listOf(
                Library(name = "org.lwjgl:lwjgl:3.3.3"),
                Library(name = "org.lwjgl:lwjgl:3.3.3:natives-windows"),
                Library(name = "org.lwjgl:lwjgl:3.3.3:natives-linux"),
                Library(name = "org.lwjgl:lwjgl-glfw:3.3.3"),
                Library(name = "org.lwjgl:lwjgl-glfw:3.3.3:natives-windows")
            )
        )

        val child = VersionInfo(id = "loader-empty", libraries = emptyList())
        val merged = VersionMerger.merge(child, parent)

        // All distinct classifier libraries must be preserved!
        assertEquals(5, merged.libraries.size)
        assertTrue(merged.libraries.any { it.name == "org.lwjgl:lwjgl:3.3.3" })
        assertTrue(merged.libraries.any { it.name == "org.lwjgl:lwjgl:3.3.3:natives-windows" })
        assertTrue(merged.libraries.any { it.name == "org.lwjgl:lwjgl:3.3.3:natives-linux" })
    }

    @Test
    fun testMinecraft1165LegacyLwjglResolution_Windows() {
        // Reproduce real 1.16.5 manifest structure:
        // Mojang puts macOS (3.2.1) first with rule "osx", then Windows/Linux (3.2.2) with rule "!osx"
        val parent = VersionInfo(
            id = "1.16.5",
            libraries = listOf(
                // Base ASM in vanilla
                Library(name = "org.ow2.asm:asm:9.1"),
                // LWJGL core
                Library(
                    name = "org.lwjgl:lwjgl:3.2.1",
                    rules = listOf(Rule(action = "allow", os = io.ezz.launcher.core.model.minecraft.OsRule(name = "osx")))
                ),
                Library(
                    name = "org.lwjgl:lwjgl:3.2.2",
                    rules = listOf(
                        Rule(action = "allow"),
                        Rule(action = "disallow", os = io.ezz.launcher.core.model.minecraft.OsRule(name = "osx"))
                    ),
                    downloads = io.ezz.launcher.core.model.minecraft.LibraryDownloads(
                        artifact = io.ezz.launcher.core.model.minecraft.DownloadArtifact(
                            path = "org/lwjgl/lwjgl/3.2.2/lwjgl-3.2.2.jar",
                            sha1 = "abc",
                            size = 100L,
                            url = "https://example.com/lwjgl-3.2.2.jar"
                        )
                    )
                ),
                // LWJGL core natives
                Library(
                    name = "org.lwjgl:lwjgl:3.2.2",
                    rules = listOf(
                        Rule(action = "allow"),
                        Rule(action = "disallow", os = io.ezz.launcher.core.model.minecraft.OsRule(name = "osx"))
                    ),
                    natives = mapOf("windows" to "natives-windows"),
                    downloads = io.ezz.launcher.core.model.minecraft.LibraryDownloads(
                        classifiers = mapOf(
                            "natives-windows" to io.ezz.launcher.core.model.minecraft.DownloadArtifact(
                                path = "org/lwjgl/lwjgl/3.2.2/lwjgl-3.2.2-natives-windows.jar",
                                sha1 = "def",
                                size = 200L,
                                url = "https://example.com/lwjgl-3.2.2-natives-windows.jar"
                            )
                        )
                    )
                ),
                // GLFW
                Library(
                    name = "org.lwjgl:lwjgl-glfw:3.2.1",
                    rules = listOf(Rule(action = "allow", os = io.ezz.launcher.core.model.minecraft.OsRule(name = "osx")))
                ),
                Library(
                    name = "org.lwjgl:lwjgl-glfw:3.2.2",
                    rules = listOf(
                        Rule(action = "allow"),
                        Rule(action = "disallow", os = io.ezz.launcher.core.model.minecraft.OsRule(name = "osx"))
                    ),
                    downloads = io.ezz.launcher.core.model.minecraft.LibraryDownloads(
                        artifact = io.ezz.launcher.core.model.minecraft.DownloadArtifact(
                            path = "org/lwjgl/lwjgl-glfw/3.2.2/lwjgl-glfw-3.2.2.jar",
                            sha1 = "d3ad",
                            size = 108907L,
                            url = "https://libraries.minecraft.net/org/lwjgl/lwjgl-glfw/3.2.2/lwjgl-glfw-3.2.2.jar"
                        )
                    )
                ),
                // GLFW natives
                Library(
                    name = "org.lwjgl:lwjgl-glfw:3.2.2",
                    rules = listOf(
                        Rule(action = "allow"),
                        Rule(action = "disallow", os = io.ezz.launcher.core.model.minecraft.OsRule(name = "osx"))
                    ),
                    natives = mapOf("windows" to "natives-windows"),
                    downloads = io.ezz.launcher.core.model.minecraft.LibraryDownloads(
                        classifiers = mapOf(
                            "natives-windows" to io.ezz.launcher.core.model.minecraft.DownloadArtifact(
                                path = "org/lwjgl/lwjgl-glfw/3.2.2/lwjgl-glfw-3.2.2-natives-windows.jar",
                                sha1 = "dc68",
                                size = 266648L,
                                url = "https://libraries.minecraft.net/org/lwjgl/lwjgl-glfw/3.2.2/lwjgl-glfw-3.2.2-natives-windows.jar"
                            )
                        )
                    )
                )
            )
        )

        val child = VersionInfo(
            id = "fabric-loader-0.19.5-1.16.5",
            libraries = listOf(
                Library(name = "org.ow2.asm:asm:9.10.1"),
                Library(name = "net.fabricmc:fabric-loader:0.19.5")
            )
        )

        val merged = VersionMerger.merge(child, parent)

        // 1. Verify child ASM overrides parent older ASM
        val asmBaseLibs = merged.libraries.filter { it.name.startsWith("org.ow2.asm:asm:") }
        assertEquals(1, asmBaseLibs.size)
        assertEquals("org.ow2.asm:asm:9.10.1", asmBaseLibs.first().name)

        // 2. Resolve libraries for Windows
        val resolver = io.ezz.launcher.core.minecraft.resolver.LibraryResolver(pathProvider)
        val resolved = resolver.resolveLibraries(merged, currentOs = io.ezz.launcher.core.minecraft.resolver.OperatingSystem.WINDOWS)

        val classpathLibs = resolved.filter { !it.isNative }
        val nativeLibs = resolved.filter { it.isNative }

        // Must resolve GLFW 3.2.2 jar on classpath
        assertTrue(classpathLibs.any { it.localPath.toString().contains("lwjgl-glfw-3.2.2.jar") }, "GLFW 3.2.2 must be resolved to classpath on Windows")
        // Must resolve LWJGL 3.2.2 jar on classpath
        assertTrue(classpathLibs.any { it.localPath.toString().contains("lwjgl-3.2.2.jar") }, "LWJGL 3.2.2 core must be resolved to classpath on Windows")
        // Must resolve GLFW natives-windows for native extraction
        assertTrue(nativeLibs.any { it.localPath.toString().contains("lwjgl-glfw-3.2.2-natives-windows.jar") }, "GLFW natives-windows must be resolved on Windows")
        // Must resolve LWJGL core natives-windows
        assertTrue(nativeLibs.any { it.localPath.toString().contains("lwjgl-3.2.2-natives-windows.jar") }, "LWJGL core natives-windows must be resolved on Windows")
        // Must NOT have macOS 3.2.1 on Windows
        assertFalse(classpathLibs.any { it.localPath.toString().contains("3.2.1") }, "macOS 3.2.1 must not be on Windows classpath")
    }

    @Test
    fun testAllSupportedVersionsJavaRequirements() {
        for (version in allSupportedVersions) {
            val requiredJava = JavaCompatibility.getRequiredJavaMajorVersion(version)
            val expectedMinJava = when {
                version.startsWith("1.16") -> 8
                version.startsWith("1.17") || version.startsWith("1.18") || version.startsWith("1.19") -> 17
                version.startsWith("1.20") && (version == "1.20.5" || version == "1.20.6") -> 21
                version.startsWith("1.20") -> 17
                else -> 21 // 1.21+, 1.26+
            }
            assertEquals(expectedMinJava, requiredJava, "Java requirement for $version must be $expectedMinJava")
        }
    }

    @Test
    fun testLaunchArgumentBuilderClasspathDeduplication() {
        val instance = Instance(
            id = "cp-test",
            name = "Classpath Test",
            minecraftVersion = "1.21.4"
        )

        val account = OfflineAccount(
            id = "acc-test",
            username = "Player",
            uuid = "00000000-0000-0000-0000-000000000000"
        )

        val versionInfo = VersionInfo(
            id = "1.21.4",
            mainClass = "net.minecraft.client.main.Main"
        )

        // Classpath with intentional duplicates
        val duplicatePaths = listOf(
            tempDir.resolve("libraries/asm-9.10.1.jar").absolutePath.toPath(),
            tempDir.resolve("libraries/guava-33.3.1.jar").absolutePath.toPath(),
            tempDir.resolve("libraries/asm-9.10.1.jar").absolutePath.toPath(), // Duplicate!
            tempDir.resolve("libraries/gson-2.11.0.jar").absolutePath.toPath()
        )

        val clientJar = tempDir.resolve("versions/1.21.4/1.21.4.jar").absolutePath.toPath()

        val command = LaunchArgumentBuilder.buildLaunchCommand(
            instance = instance,
            account = account,
            versionInfo = versionInfo,
            classpathEntries = duplicatePaths,
            clientJarPath = clientJar,
            nativesDir = tempDir.resolve("natives").absolutePath.toPath(),
            assetsDir = tempDir.resolve("assets").absolutePath.toPath(),
            gameDir = tempDir.resolve("gameDir").absolutePath.toPath(),
            javaBinaryPath = "java"
        )

        val cpIndex = command.indexOf("-cp")
        assertTrue(cpIndex != -1, "Command must contain -cp")
        val cpString = command[cpIndex + 1]

        val entries = cpString.split(File.pathSeparator)
        val asmCount = entries.count { it.contains("asm-9.10.1.jar") }
        assertEquals(1, asmCount, "Classpath must deduplicate duplicate paths, found $asmCount instances")
    }
}

