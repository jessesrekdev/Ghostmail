package com.jessedev.ghostmail

import com.jessedev.ghostmail.data.provider.OtpExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OtpExtractorTest {

    @Test
    fun testExtractOtpWithPrefix() {
        val subject = "Your verification code: 829401"
        val body = "Hello, please use 829401 to complete your signup."
        val otp = OtpExtractor.extract(subject, body)
        assertEquals("829401", otp)
    }

    @Test
    fun testExtract6DigitStandalone() {
        val subject = "Security Alert"
        val body = "Your one-time code is 492015. It expires in 10 minutes."
        val otp = OtpExtractor.extract(subject, body)
        assertEquals("492015", otp)
    }

    @Test
    fun testExtract4DigitPin() {
        val subject = "Confirm your device"
        val body = "Enter PIN: 5831 to unlock."
        val otp = OtpExtractor.extract(subject, body)
        assertEquals("5831", otp)
    }

    @Test
    fun testNoOtp() {
        val subject = "Newsletter issue #42"
        val body = "Here is the weekly update about our tech stack and recent changes."
        val otp = OtpExtractor.extract(subject, body)
        assertNull(otp)
    }

    @Test
    fun testExtractLinks() {
        val body = "Click here to verify: https://example.com/verify?token=abc123xyz or view https://example.com/login"
        val links = OtpExtractor.extractLinks(body)
        assertEquals(2, links.size)
        assertTrue(links.contains("https://example.com/verify?token=abc123xyz"))
        assertTrue(links.contains("https://example.com/login"))
    }
}
