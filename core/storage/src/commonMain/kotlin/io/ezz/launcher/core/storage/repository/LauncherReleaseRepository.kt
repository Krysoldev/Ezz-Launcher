package io.ezz.launcher.core.storage.repository

import io.ezz.launcher.core.network.client.HttpClientFactory
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable
data class LauncherReleaseDto(
    val id: String = "",
    val version: String = "",
    val title: String? = null,
    val platform: String = "windows",
    val downloadUrl: String? = null,
    val installerUrl: String? = null,
    val exeUrl: String? = null,
    val githubUrl: String? = null,
    val sha256: String? = null,
    val fileSize: Long? = null,
    val releaseNotes: String? = null,
    val isLatest: Boolean = false,
    val isRequired: Boolean = false,
    val isActive: Boolean = true,
    val publishedAt: String? = null,
    val createdAt: String? = null
)

interface LauncherReleaseRepository {
    val latestRelease: StateFlow<LauncherReleaseDto?>
    suspend fun getLatestRelease(platform: String = "windows"): LauncherReleaseDto?
    suspend fun getAllReleases(platform: String = "windows"): List<LauncherReleaseDto>
    suspend fun checkForUpdates(currentVersion: String, platform: String = "windows"): UpdateCheckResult
}

data class UpdateCheckResult(
    val hasUpdate: Boolean,
    val isRequired: Boolean,
    val currentVersion: String,
    val latestRelease: LauncherReleaseDto?
)

class GitHubLauncherReleaseRepository(
    private val httpClient: HttpClient = HttpClientFactory.create(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : LauncherReleaseRepository {

    companion object {
        private const val REPO_OWNER = "Krysoldev"
        private const val REPO_NAME = "Ezz-Launcher"
        private val SHA256_REGEX = Regex("""SHA-?256:\s*([a-fA-F0-9]{64})""", RegexOption.IGNORE_CASE)
    }

    private val json = Json { ignoreUnknownKeys = true }
    private val _latestRelease = MutableStateFlow<LauncherReleaseDto?>(null)
    override val latestRelease: StateFlow<LauncherReleaseDto?> = _latestRelease.asStateFlow()

    override suspend fun getLatestRelease(platform: String): LauncherReleaseDto? = withContext(dispatcher) {
        try {
            val response = httpClient.get("https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest") {
                header("Accept", "application/vnd.github.v3+json")
                header("User-Agent", "EzzLauncher")
            }
            if (!response.status.isSuccess()) return@withContext _latestRelease.value
            val jsonObject = json.parseToJsonElement(response.bodyAsText()) as? JsonObject
                ?: return@withContext _latestRelease.value
            val release = mapGitHubRelease(jsonObject, isLatest = true, platform = platform) ?: return@withContext _latestRelease.value
            _latestRelease.value = release
            release
        } catch (e: Throwable) {
            println("[GitHubLauncherReleaseRepository] GitHub latest release check failed: ${e.message}")
            _latestRelease.value
        }
    }

    override suspend fun getAllReleases(platform: String): List<LauncherReleaseDto> = withContext(dispatcher) {
        try {
            val response = httpClient.get("https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases") {
                header("Accept", "application/vnd.github.v3+json")
                header("User-Agent", "EzzLauncher")
            }
            if (!response.status.isSuccess()) return@withContext emptyList()
            val array = json.parseToJsonElement(response.bodyAsText()) as? JsonArray ?: return@withContext emptyList()
            array.mapIndexedNotNull { index, elem ->
                val obj = elem as? JsonObject ?: return@mapIndexedNotNull null
                mapGitHubRelease(obj, isLatest = index == 0, platform = platform)
            }
        } catch (e: Throwable) {
            println("[GitHubLauncherReleaseRepository] GitHub releases fetch failed: ${e.message}")
            emptyList()
        }
    }

    override suspend fun checkForUpdates(currentVersion: String, platform: String): UpdateCheckResult = withContext(dispatcher) {
        val latest = getLatestRelease(platform)
        if (latest == null) {
            return@withContext UpdateCheckResult(
                hasUpdate = false,
                isRequired = false,
                currentVersion = currentVersion,
                latestRelease = null
            )
        }

        val hasUpdate = isNewerVersion(latest.version, currentVersion)
        UpdateCheckResult(
            hasUpdate = hasUpdate,
            isRequired = hasUpdate && latest.isRequired,
            currentVersion = currentVersion,
            latestRelease = latest
        )
    }

    private fun mapGitHubRelease(
        jsonObject: JsonObject,
        isLatest: Boolean,
        platform: String
    ): LauncherReleaseDto? {
        val tagName = (jsonObject["tag_name"] as? JsonPrimitive)?.content ?: return null
        val version = tagName.removePrefix("v").trim()
        val title = (jsonObject["name"] as? JsonPrimitive)?.content ?: "Ezz Launcher $version"
        val releaseNotes = (jsonObject["body"] as? JsonPrimitive)?.content
        val publishedAt = (jsonObject["published_at"] as? JsonPrimitive)?.content
        val createdAt = (jsonObject["created_at"] as? JsonPrimitive)?.content
        val htmlUrl = (jsonObject["html_url"] as? JsonPrimitive)?.content

        val assets = (jsonObject["assets"] as? JsonArray) ?: emptyList()
        var installerUrl: String? = null
        var exeUrl: String? = null
        var downloadUrl: String? = null
        var fileSize: Long? = null

        for (asset in assets) {
            val assetObj = asset as? JsonObject ?: continue
            val name = (assetObj["name"] as? JsonPrimitive)?.content ?: ""
            val browserDownloadUrl = (assetObj["browser_download_url"] as? JsonPrimitive)?.content
            val size = (assetObj["size"] as? JsonPrimitive)?.content?.toLongOrNull()

            if (name.contains("Setup", ignoreCase = true) && name.endsWith(".exe", ignoreCase = true)) {
                installerUrl = browserDownloadUrl
                if (downloadUrl == null) {
                    downloadUrl = browserDownloadUrl
                    fileSize = size
                }
            } else if (name.endsWith(".exe", ignoreCase = true)) {
                exeUrl = browserDownloadUrl
                if (downloadUrl == null) {
                    downloadUrl = browserDownloadUrl
                    fileSize = size
                }
            }
        }

        val sha256 = releaseNotes?.let { SHA256_REGEX.find(it)?.groupValues?.getOrNull(1) }

        return LauncherReleaseDto(
            id = "github-$tagName",
            version = version,
            title = title,
            platform = platform,
            downloadUrl = downloadUrl ?: installerUrl ?: exeUrl,
            installerUrl = installerUrl,
            exeUrl = exeUrl,
            githubUrl = htmlUrl,
            sha256 = sha256,
            fileSize = fileSize,
            releaseNotes = releaseNotes,
            isLatest = isLatest,
            isRequired = false,
            isActive = true,
            publishedAt = publishedAt,
            createdAt = createdAt
        )
    }

    internal fun isNewerVersion(latest: String, current: String): Boolean {
        val cleanLatest = latest.trim().removePrefix("v").substringBefore("-")
        val cleanCurrent = current.trim().removePrefix("v").substringBefore("-")
        if (cleanLatest.equals(cleanCurrent, ignoreCase = true)) return false

        val latestParts = cleanLatest.split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = cleanCurrent.split(".").mapNotNull { it.toIntOrNull() }
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }
}
