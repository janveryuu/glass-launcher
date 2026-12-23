package com.kevin.glasslauncher.glass

import com.kevin.glasslauncher.BuildConfig
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Unit tests run with the app module as the working directory.
class WallpaperCatalogTest {
    @Test
    fun idsAreUnique() {
        val ids = WallpaperCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun everyPhotoHasItsAssetAndACreditRow() {
        val credits = File("../docs/wallpaper-credits.md").readText()
        for (photo in WallpaperCatalog.photos) {
            assertTrue("missing ${photo.asset}", File(if (photo.id == "911-studio") "private-assets" else "src/main/assets", photo.asset).isFile)
            assertTrue("no credit row for ${photo.id}", "| ${photo.id}.jpg |" in credits)
            assertTrue("empty credit for ${photo.id}", photo.credit.isNotBlank())
        }
    }

    @Test
    fun everyBundledPhotoIsInTheCatalog() {
        val listed = WallpaperCatalog.photos.map { it.asset.substringAfter('/') }.toSet()
        val files = File("src/main/assets/wallpapers").list().orEmpty().toSet()
        val personal = if (BuildConfig.STUDIO_WALLPAPER) setOf("911-studio.jpg") else emptySet()
        assertEquals(listed, files + personal)
    }

    @Test
    fun everyCategoryHasAWallpaper() {
        val used = WallpaperCatalog.all.map { it.category }.toSet()
        val categories = WallpaperCategory.entries.toSet()
        assertEquals(if (BuildConfig.STUDIO_WALLPAPER) categories else categories - WallpaperCategory.Cars, used)
    }
}
