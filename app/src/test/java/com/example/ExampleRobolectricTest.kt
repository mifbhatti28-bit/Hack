package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.SsrfValidator
import com.example.core.UrlValidationResult
import com.example.data.LinuxSandbox
import com.example.data.SecurityToolsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.InetAddress

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Cyber AI Pro", appName)
    }

    @Test
    fun `ssrf validator blocks private and loopback targets`() {
        assertTrue(SsrfValidator.validatePublicUrl("http://localhost/admin") is UrlValidationResult.Invalid)
        assertTrue(SsrfValidator.validatePublicUrl("ftp://example.com") is UrlValidationResult.Invalid)
        assertTrue(SsrfValidator.isDisallowedAddress(InetAddress.getByName("127.0.0.1")))
        assertTrue(SsrfValidator.isDisallowedAddress(InetAddress.getByName("169.254.169.254")))
        assertTrue(SsrfValidator.isDisallowedAddress(InetAddress.getByName("10.0.0.5")))
        assertTrue(SsrfValidator.isDisallowedAddress(InetAddress.getByName("192.168.1.1")))
        assertFalse(SsrfValidator.isDisallowedAddress(InetAddress.getByName("8.8.8.8")))
        assertFalse(SsrfValidator.isValidPublicDomain("bad;whoami.com"))
        assertTrue(SsrfValidator.isValidPublicDomain("example.com"))
    }

    @Test
    fun `password analyzer evaluates strength locally`() {
        val weak = SecurityToolsEngine.analyzePasswordLocally("12345")
        assertTrue(weak.estimatedEntropyBits < 40)
        assertTrue(weak.recommendations.isNotEmpty())

        val strong = SecurityToolsEngine.analyzePasswordLocally("G9!kP#7mQ2\$xV8zR4@wL")
        assertTrue(strong.estimatedEntropyBits >= 80)
    }

    @Test
    fun `linux sandbox stays isolated and handles core commands`() {
        val sandbox = LinuxSandbox()
        val (pwdOut, pwdErr) = sandbox.execute("pwd")
        assertFalse(pwdErr)
        assertEquals("/home/operator", pwdOut)

        val (_, rmErr) = sandbox.execute("rm -rf /")
        assertTrue(rmErr)
    }
}
