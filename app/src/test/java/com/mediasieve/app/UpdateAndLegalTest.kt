package com.mediasieve.app

import com.mediasieve.app.data.legal.LegalDocType
import com.mediasieve.app.data.legal.LegalDocuments
import com.mediasieve.app.data.update.UpdateChecker
import com.mediasieve.app.data.update.UpdateVersionComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateAndLegalTest {

    @Test
    fun `semantic version comparator correctly detects newer, equal, and older releases`() {
        assertTrue(UpdateVersionComparator.isNewer("v1.2.0", "1.1.0"))
        assertTrue(UpdateVersionComparator.isNewer("v1.10.0", "1.2.0"))
        assertTrue(UpdateVersionComparator.isNewer("2.0.0", "v1.9.9"))
        assertTrue(UpdateVersionComparator.isNewer("v1.2.1", "1.2.0"))
        assertTrue(UpdateVersionComparator.isNewer("1.2.0", "1.2.0-beta1"))

        assertFalse(UpdateVersionComparator.isNewer("v1.2.0", "1.2.0"))
        assertFalse(UpdateVersionComparator.isNewer("v1.1.0", "1.2.0"))
        assertFalse(UpdateVersionComparator.isNewer("1.2.0-rc1", "1.2.0"))
    }

    @Test
    fun `atom feed and web redirect fallback parsers extract tag, notes, and apk download url`() {
        val sampleAtom = """
            <?xml version="1.0" encoding="UTF-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <entry>
                <id>tag:github.com,2008:Repository/1507461402/v1.5.3</id>
                <updated>2026-12-30T08:00:00Z</updated>
                <link rel="alternate" type="text/html" href="https://github.com/UID000000001/Rayline/releases/tag/v1.5.3"/>
                <title>折光归序 Rayline v1.5.3</title>
                <content type="html">&lt;h2&gt;更新内容&lt;/h2&gt;&lt;ul&gt;&lt;li&gt;修复更新检测 403&lt;/li&gt;&lt;/ul&gt;</content>
              </entry>
            </feed>
        """.trimIndent()

        val parsed = UpdateChecker.parseReleasesAtomXml(sampleAtom)
        assertNotNull(parsed)
        assertEquals("v1.5.3", parsed!!.tagName)
        assertEquals("2026-12-30", parsed.publishedAt)
        assertEquals(
            "https://github.com/UID000000001/Rayline/releases/download/v1.5.3/Rayline-v1.5.3.apk",
            parsed.apkDownloadUrl
        )
        assertTrue(parsed.releaseNotes.contains("修复更新检测 403"))

        assertEquals(
            "v1.5.3",
            UpdateChecker.extractTagFromReleaseUrl("https://github.com/UID000000001/Rayline/releases/tag/v1.5.3")
        )
    }

    @Test
    fun `legal documents and repository links are non-empty and properly populated`() {
        assertTrue(LegalDocuments.REPO_URL == "https://github.com/UID000000001/Rayline")
        assertTrue(LegalDocuments.AUTHOR_URL.startsWith("https://github.com/"))
        assertTrue(LegalDocuments.CONSENT_SUMMARY.contains("折光归序（Rayline）"))
        LegalDocType.entries.forEach { doc ->
            val content = LegalDocuments.contentFor(doc)
            assertTrue("Legal doc ${doc.name} should have substantial text", content.length > 200)
            assertTrue("Legal doc ${doc.name} should mention 折光归序（Rayline）", content.contains("折光归序（Rayline）"))
        }
    }
}
