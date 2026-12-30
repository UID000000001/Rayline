package com.mediasieve.app.data.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tagName: String,
    val title: String,
    val releaseNotes: String,
    val releasePageUrl: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSizeBytes: Long,
    val publishedAt: String
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(
        val currentVersion: String,
        val latest: ReleaseInfo
    ) : UpdateCheckResult()

    data class UpToDate(
        val currentVersion: String,
        val latestTag: String
    ) : UpdateCheckResult()

    data class Error(val message: String) : UpdateCheckResult()
}

/**
 * Pure Kotlin semantic version comparison helper (unit-testable).
 */
object UpdateVersionComparator {

    fun parseCoreParts(version: String): List<Int> {
        val cleaned = version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        if (cleaned.isBlank()) return listOf(0)
        return cleaned.split(".").map { part ->
            part.filter { it.isDigit() }.toIntOrNull() ?: 0
        }
    }

    /**
     * Returns > 0 if [remoteVersion] is newer than [currentVersion],
     * 0 if equal, < 0 if older.
     */
    fun compareVersions(remoteVersion: String, currentVersion: String): Int {
        val remoteParts = parseCoreParts(remoteVersion)
        val currentParts = parseCoreParts(currentVersion)
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r.compareTo(c)
        }
        // If core numbers match, a stable release beats a pre-release (e.g., 1.2.0 > 1.2.0-beta)
        val remoteHasPre = remoteVersion.contains("-")
        val currentHasPre = currentVersion.contains("-")
        return when {
            !remoteHasPre && currentHasPre -> 1
            remoteHasPre && !currentHasPre -> -1
            else -> 0
        }
    }

    fun isNewer(remoteVersion: String, currentVersion: String): Boolean {
        return compareVersions(remoteVersion, currentVersion) > 0
    }
}

/**
 * Checks GitHub public Releases for newer Rayline versions using a 3-tier zero-403 cascade:
 * 1. GitHub REST API (full metadata & exact APK file size)
 * 2. GitHub Releases Atom feed (zero API rate limit, full title/date/notes)
 * 3. GitHub Web releases/latest JSON + 302 Location redirect (zero API rate limit)
 *
 * Strictly read-only, zero telemetry, invoked only when user explicitly taps "Check Updates".
 */
object UpdateChecker {

    private const val REPO_BASE = "https://github.com/UID000000001/Rayline"
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/UID000000001/Rayline/releases/latest"
    private const val RELEASES_ATOM_URL = "$REPO_BASE/releases.atom"
    private const val WEB_LATEST_RELEASE_URL = "$REPO_BASE/releases/latest"

    suspend fun checkLatestRelease(currentVersion: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        var lastError: String? = null

        // Tier 1: GitHub REST API (gives exact APK size + markdown body when IP is not rate-limited)
        when (val apiOutcome = fetchViaRestApi(currentVersion)) {
            is FetchOutcome.Success -> return@withContext buildVersionResult(currentVersion, apiOutcome.release)
            is FetchOutcome.NoReleases -> return@withContext UpdateCheckResult.UpToDate(currentVersion, "v$currentVersion")
            is FetchOutcome.Failure -> lastError = apiOutcome.reason
        }

        // Tier 2: GitHub Releases Atom Feed (bypasses api.github.com 60/hr IP rate-limit HTTP 403)
        when (val atomOutcome = fetchViaAtomFeed(currentVersion)) {
            is FetchOutcome.Success -> return@withContext buildVersionResult(currentVersion, atomOutcome.release)
            is FetchOutcome.NoReleases -> return@withContext UpdateCheckResult.UpToDate(currentVersion, "v$currentVersion")
            is FetchOutcome.Failure -> lastError = atomOutcome.reason
        }

        // Tier 3: GitHub Web releases/latest JSON / 302 Location redirect (zero API quota)
        when (val webOutcome = fetchViaWebLatest(currentVersion)) {
            is FetchOutcome.Success -> return@withContext buildVersionResult(currentVersion, webOutcome.release)
            is FetchOutcome.NoReleases -> return@withContext UpdateCheckResult.UpToDate(currentVersion, "v$currentVersion")
            is FetchOutcome.Failure -> lastError = webOutcome.reason
        }

        UpdateCheckResult.Error(
            lastError ?: "无法连接 GitHub，请检查网络或点击「发布历史」手动查看"
        )
    }

    private sealed class FetchOutcome {
        data class Success(val release: ReleaseInfo) : FetchOutcome()
        data object NoReleases : FetchOutcome()
        data class Failure(val reason: String) : FetchOutcome()
    }

    private fun buildVersionResult(currentVersion: String, release: ReleaseInfo): UpdateCheckResult {
        return if (UpdateVersionComparator.isNewer(release.tagName, currentVersion)) {
            UpdateCheckResult.UpdateAvailable(currentVersion, release)
        } else {
            UpdateCheckResult.UpToDate(currentVersion, release.tagName)
        }
    }

    private fun fetchViaRestApi(currentVersion: String): FetchOutcome {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Rayline-Android/$currentVersion")
            }
            val code = connection.responseCode
            if (code == 404) return FetchOutcome.NoReleases
            if (code !in 200..299) {
                return FetchOutcome.Failure("GitHub API 返回 HTTP $code")
            }
            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val release = parseReleaseJson(body)
                ?: return FetchOutcome.Failure("解析 GitHub API 版本信息失败")
            FetchOutcome.Success(release)
        } catch (e: Exception) {
            FetchOutcome.Failure("无法连接 GitHub（${e.javaClass.simpleName}），请检查网络或点击「发布历史」查看")
        } finally {
            connection?.disconnect()
        }
    }

    private fun fetchViaAtomFeed(currentVersion: String): FetchOutcome {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(RELEASES_ATOM_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = 8_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/atom+xml, application/xml, text/xml")
                setRequestProperty("User-Agent", "Rayline-Android/$currentVersion")
            }
            val code = connection.responseCode
            if (code == 404) return FetchOutcome.NoReleases
            if (code !in 200..299) {
                return FetchOutcome.Failure("GitHub Releases Atom 返回 HTTP $code")
            }
            val xml = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val release = parseReleasesAtomXml(xml)
                ?: return FetchOutcome.Failure("解析 Releases Atom 信息失败")
            FetchOutcome.Success(release)
        } catch (e: Exception) {
            FetchOutcome.Failure("无法连接 GitHub（${e.javaClass.simpleName}），请检查网络或点击「发布历史」查看")
        } finally {
            connection?.disconnect()
        }
    }

    private fun fetchViaWebLatest(currentVersion: String): FetchOutcome {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(WEB_LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 8_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "Rayline-Android/$currentVersion")
            }
            val code = connection.responseCode
            if (code in 300..399) {
                val location = connection.getHeaderField("Location").orEmpty()
                val tag = extractTagFromReleaseUrl(location)
                if (!tag.isNullOrBlank()) {
                    return FetchOutcome.Success(buildMinimalReleaseInfo(tag))
                }
            }
            if (code in 200..299) {
                val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val tag = parseWebLatestJsonTag(body)
                    ?: extractTagFromReleaseUrl(connection.url.toString())
                if (!tag.isNullOrBlank()) {
                    return FetchOutcome.Success(buildMinimalReleaseInfo(tag))
                }
            }
            FetchOutcome.Failure("GitHub 返回状态码 HTTP $code，请稍后重试或点击「发布历史」查看")
        } catch (e: Exception) {
            FetchOutcome.Failure("无法连接 GitHub（${e.javaClass.simpleName}），请检查网络或点击「发布历史」查看")
        } finally {
            connection?.disconnect()
        }
    }

    private fun buildMinimalReleaseInfo(
        tag: String,
        title: String? = null,
        notes: String? = null,
        publishedAt: String = ""
    ): ReleaseInfo {
        val cleanTag = tag.trim()
        val apkName = "Rayline-$cleanTag.apk"
        return ReleaseInfo(
            tagName = cleanTag,
            title = title?.takeIf { it.isNotBlank() } ?: "折光归序 Rayline $cleanTag",
            releaseNotes = notes?.takeIf { it.isNotBlank() } ?: "请点击下方按钮下载新版本 APK 或前往 Release 页面查看完整更新说明。",
            releasePageUrl = "$REPO_BASE/releases/tag/$cleanTag",
            apkDownloadUrl = "$REPO_BASE/releases/download/$cleanTag/$apkName",
            apkFileName = apkName,
            apkSizeBytes = 0L,
            publishedAt = publishedAt
        )
    }

    internal fun parseReleaseJson(jsonText: String): ReleaseInfo? {
        return runCatching {
            val obj = JSONObject(jsonText)
            val tag = obj.optString("tag_name").trim()
            if (tag.isBlank()) return@runCatching null

            val title = obj.optString("name").ifBlank { "折光归序 Rayline $tag" }
            val notes = obj.optString("body").ifBlank { "查看 GitHub Release 页面了解本次更新详情。" }
            val htmlUrl = obj.optString("html_url").ifBlank {
                "$REPO_BASE/releases/tag/$tag"
            }
            val publishedAt = obj.optString("published_at").take(10)

            var apkUrl: String? = null
            var apkName: String? = null
            var apkSize = 0L
            val assets = obj.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkName = name
                        apkUrl = asset.optString("browser_download_url").takeIf { it.isNotBlank() }
                        apkSize = asset.optLong("size", 0L)
                        break
                    }
                }
            }

            ReleaseInfo(
                tagName = tag,
                title = title,
                releaseNotes = notes,
                releasePageUrl = htmlUrl,
                apkDownloadUrl = apkUrl,
                apkFileName = apkName,
                apkSizeBytes = apkSize,
                publishedAt = publishedAt
            )
        }.getOrNull()
    }

    internal fun parseReleasesAtomXml(xml: String): ReleaseInfo? {
        val entryMatch = Regex("<entry>(.*?)</entry>", RegexOption.DOT_MATCHES_ALL).find(xml)
            ?: return null
        val entry = entryMatch.groupValues[1]

        val linkHref = Regex("""<link[^>]*href="([^"]+/releases/tag/[^"]+)"[^>]*/?>""")
            .find(entry)?.groupValues?.get(1)
        val idTag = Regex("""<id>.*?/([^/<]+)</id>""").find(entry)?.groupValues?.get(1)
        val tag = extractTagFromReleaseUrl(linkHref.orEmpty())
            ?: idTag?.trim()?.takeIf { it.isNotBlank() }
            ?: return null

        val rawTitle = Regex("<title[^>]*>(.*?)</title>", RegexOption.DOT_MATCHES_ALL)
            .find(entry)?.groupValues?.get(1)?.let(::decodeXmlEntities)?.trim()
        val updated = Regex("<updated>(.*?)</updated>")
            .find(entry)?.groupValues?.get(1)?.trim()?.take(10).orEmpty()
        val rawContent = Regex("<content[^>]*>(.*?)</content>", RegexOption.DOT_MATCHES_ALL)
            .find(entry)?.groupValues?.get(1)
            ?.let(::decodeXmlEntities)
            ?.let(::stripHtmlToPlainText)

        return buildMinimalReleaseInfo(
            tag = tag,
            title = rawTitle,
            notes = rawContent,
            publishedAt = updated
        )
    }

    internal fun parseWebLatestJsonTag(jsonText: String): String? {
        return runCatching {
            JSONObject(jsonText).optString("tag_name").trim().takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    internal fun extractTagFromReleaseUrl(url: String): String? {
        val marker = "/releases/tag/"
        val idx = url.indexOf(marker)
        if (idx < 0) return null
        return url.substring(idx + marker.length)
            .substringBefore("?")
            .substringBefore("#")
            .trim()
            .takeIf { it.isNotBlank() }
    }

    private fun decodeXmlEntities(text: String): String {
        return text
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&amp;", "&")
    }

    private fun stripHtmlToPlainText(html: String): String {
        return html
            .replace(Regex("<li[^>]*>", RegexOption.IGNORE_CASE), "\n• ")
            .replace(Regex("</(p|div|h[1-6]|li|tr|ul|ol)>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }
}
