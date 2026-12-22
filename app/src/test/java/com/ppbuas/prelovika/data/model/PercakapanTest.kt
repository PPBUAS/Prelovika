package com.ppbuas.prelovika.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class PercakapanTest {

    @Test
    fun id_untukPasanganYangSama_selaluSama() {
        assertEquals(Percakapan.buatId("b1", "u2"), Percakapan.buatId("b1", "u2"))
        assertEquals("b1_u2", Percakapan.buatId("b1", "u2"))
    }

    @Test
    fun id_untukPembeliBerbeda_berbeda() {
        assertNotEquals(Percakapan.buatId("b1", "u2"), Percakapan.buatId("b1", "u3"))
    }
}
