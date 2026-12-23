package com.kevin.glasslauncher.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class AppSourceTest {
    private fun app(pkg: String, label: String, leanback: Boolean, activity: String = ".Main") =
        AppEntry(pkg, pkg + activity, label, leanback)

    @Test
    fun leanbackWinsOverLauncherForSamePackage() {
        val merged = mergeApps(
            leanback = listOf(app("a.tv", "Alpha", true, ".TvMain")),
            launcher = listOf(app("a.tv", "Alpha phone", false)),
            selfPackage = "me",
        )
        assertEquals(listOf(app("a.tv", "Alpha", true, ".TvMain")), merged)
    }

    @Test
    fun launcherOnlyAppsAreKeptAsIconApps() {
        val merged = mergeApps(emptyList(), listOf(app("b.phone", "Beta", false)), "me")
        assertEquals(false, merged.single().isLeanback)
    }

    @Test
    fun selfIsRemovedAndResultSortedByLabelIgnoringCase() {
        val merged = mergeApps(
            leanback = listOf(app("z", "zeta", true), app("me", "Glass", true), app("y", "Beta", true)),
            launcher = listOf(app("x", "alpha", false)),
            selfPackage = "me",
        )
        assertEquals(listOf("alpha", "Beta", "zeta"), merged.map { it.label })
    }

    @Test
    fun duplicateEntriesInOneListCollapse() {
        val merged = mergeApps(listOf(app("a", "A", true), app("a", "A", true)), emptyList(), "me")
        assertEquals(1, merged.size)
    }

    @Test
    fun keyIsPackageSlashActivity() {
        assertEquals("a/a.Main", app("a", "A", true).key)
    }
}

class TwoAppSelectionTest {
    private val video = AppEntry(YOUTUBE_TV, "Main", "YouTube", true)
    private val phone = AppEntry("phone", "Main", "Phone", false)
    private val tv = AppEntry(TCL_BROWSER, "Main", "Browser", true)
    private val apps = listOf(phone, tv, video, AppEntry("extra", "Main", "YouTube", true))

    @Test fun tvBroReplacesBrowseHereInEitherDiscoveryOrder() {
        val bro = AppEntry(TV_BRO, "Main", "TV Bro", true)
        val both = apps + bro
        assertEquals(listOf(video, bro), selectTvApps(both))
        assertEquals(listOf(video, bro), selectTvApps(both.reversed()))
        assertEquals(listOf(video, bro), selectTvApps(both - tv))
        assertEquals(listOf(bro), selectTvApps(both - video))
        assertEquals(listOf(video, tv), selectTvApps(both - bro))
    }

    @Test fun onlyVerifiedPackagesInStableOrder() {
        assertEquals(listOf(video, tv), selectTvApps(apps))
        assertEquals(listOf(video, tv), selectTvApps(apps.reversed()))
    }

    @Test fun missingAppsNeverExposeUnrelatedPackages() {
        assertEquals(listOf(video), selectTvApps(apps - tv))
        assertEquals(listOf(tv), selectTvApps(apps - video))
        assertEquals(emptyList<AppEntry>(), selectTvApps(apps - video - tv))
    }
}
