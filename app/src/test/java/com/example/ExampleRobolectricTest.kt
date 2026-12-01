package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.pearos.ui.apps.evaluateMathExpression
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("PearOS", appName)
    }

    @Test
    fun `calculator expression parser evaluates arithmetic accurately`() {
        assertEquals(14.0, evaluateMathExpression("2+3×4")!!, 0.0001)
        assertEquals(20.0, evaluateMathExpression("(2+3)×4")!!, 0.0001)
        assertEquals(2.5, evaluateMathExpression("5÷2")!!, 0.0001)
        assertNull(evaluateMathExpression("5÷0"))
    }
}
