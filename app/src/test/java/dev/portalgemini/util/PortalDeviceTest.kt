package dev.portalgemini.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PortalDeviceTest {
    private fun detect(model: String, device: String, w: Int = 0, h: Int = 0, manufacturer: String = "Facebook") =
        PortalDevice.detect(manufacturer, model, device, "${device}_prod", w, h)

    @Test
    fun `Portal Go is detected by codename and model`() {
        assertEquals(PortalDevice.PORTAL_GO, detect("PortalGo", "terry", 1280, 800))
        assertEquals(PortalDevice.PORTAL_GO, detect("Unknown", "panam"))
        assertEquals(PortalDevice.PORTAL_GO, detect("Portal Go", "unknown"))
    }

    @Test
    fun `Portal+ generations are told apart by codename or panel size`() {
        assertEquals(PortalDevice.PORTAL_PLUS_GEN2, detect("Portal+", "cipher"))
        assertEquals(PortalDevice.PORTAL_PLUS_GEN2, detect("Portal+", "unknown", 2160, 1440))
        assertEquals(PortalDevice.PORTAL_PLUS_GEN2, detect("Portal Plus", "unknown", 1440, 2160))
        assertEquals(PortalDevice.PORTAL_PLUS_GEN1, detect("Portal+", "ohana", 1920, 1080))
        assertEquals(PortalDevice.PORTAL_PLUS_GEN1, detect("Portal+", "aloha", 1080, 1920))
    }

    @Test
    fun `other Portals and non-Portal devices`() {
        assertEquals(PortalDevice.PORTAL_MINI, detect("Portal Mini", "omni", 1280, 800))
        assertEquals(PortalDevice.PORTAL_TV, detect("Portal TV", "ripley"))
        assertEquals(PortalDevice.PORTAL_OTHER, detect("Portal", "unknown"))
        assertEquals(PortalDevice.NOT_PORTAL, detect("Pixel 8", "shiba", manufacturer = "Google"))
    }

    @Test
    fun `only swivel and dual-orientation models follow rotation`() {
        assertTrue(PortalDevice.PORTAL_GO.hasFixedLandscapeStand)
        assertTrue(PortalDevice.PORTAL_PLUS_GEN2.hasFixedLandscapeStand)
        assertTrue(PortalDevice.PORTAL_TV.hasFixedLandscapeStand)
        assertFalse(PortalDevice.PORTAL_PLUS_GEN1.hasFixedLandscapeStand)
        assertFalse(PortalDevice.PORTAL_MINI.hasFixedLandscapeStand)
    }
}
