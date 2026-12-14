package com.factory.innerlogaimoodjournal

import android.view.Window
import android.view.WindowManager
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class SecureFlagTest {

    @Test
    fun `adds FLAG_SECURE when lock is enabled`() {
        val window = mockk<Window>(relaxed = true)

        applySecureFlag(window, true)

        verify { window.addFlags(WindowManager.LayoutParams.FLAG_SECURE) }
        verify(exactly = 0) { window.clearFlags(any()) }
    }

    @Test
    fun `clears FLAG_SECURE when lock is disabled`() {
        val window = mockk<Window>(relaxed = true)

        applySecureFlag(window, false)

        verify { window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
        verify(exactly = 0) { window.addFlags(any()) }
    }
}
