package com.cinemacamera.app

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FilmCatalogTest {

    private fun resolveAssetsFilmsDir(): File {
        val candidates = listOf(
            File("src/main/assets/films"),
            File("app/src/main/assets/films"),
        )
        return candidates.firstOrNull { File(it, "catalog.json").exists() }
            ?: error("Could not locate assets/films/catalog.json from ${File(".").absolutePath}")
    }

    @Test
    fun catalogHas68VerifiedStocksAndValidFol1Luts() {
        val filmsDir = resolveAssetsFilmsDir()
        val catalogFile = File(filmsDir, "catalog.json")
        val stocks = FilmCatalogParser.parseCatalogJson(catalogFile.readText())

        assertEquals(68, stocks.size)
        assertEquals(68, stocks.map { it.key }.toSet().size)
        assertEquals((0..67).toList(), stocks.map { it.index })

        for (stock in stocks) {
            val lutFile = File(filmsDir, stock.lutFile)
            assertTrue("Missing LUT ${lutFile.path}", lutFile.exists())
            val bytes = lutFile.readBytes()
            assertEquals(FilmCatalogParser.EXPECTED_LUT_FILE_BYTES, bytes.size)

            val payload = FilmCatalogParser.extractLutPayload(bytes, stock.lookHash)
            assertNotNull("Invalid FOL1 header/hash for ${stock.key}", payload)
            assertEquals(FilmCatalogParser.LUT_PAYLOAD_BYTES, payload!!.size)
        }
    }

    @Test
    fun extractLutPayload_rejectsCorruptMagicOrMismatchedHash() {
        val dummy = ByteArray(FilmCatalogParser.EXPECTED_LUT_FILE_BYTES)
        dummy[0] = 'X'.code.toByte()
        assertNull(FilmCatalogParser.extractLutPayload(dummy, null))

        dummy[0] = 'F'.code.toByte()
        dummy[1] = 'O'.code.toByte()
        dummy[2] = 'L'.code.toByte()
        dummy[3] = '1'.code.toByte()
        // Hash bytes are 0, so passing non-zero expected hash rejects cleanly
        assertNull(FilmCatalogParser.extractLutPayload(dummy, 0x12345678L))
    }

    @Test
    fun thirdPartyLicenseFilesExistAlongsideAssets() {
        val filmsDir = resolveAssetsFilmsDir()
        listOf(
            "THIRD_PARTY.md",
            "SPEKTRAFILM_LICENSE.txt",
            "SPEKTRAFILM_CHANGELOG.txt",
            "BARLOW_OFL.txt",
        ).forEach { name ->
            val f = File(filmsDir, name)
            assertTrue("Missing attribution/license file ${f.path}", f.exists() && f.length() > 100)
        }
    }
}
