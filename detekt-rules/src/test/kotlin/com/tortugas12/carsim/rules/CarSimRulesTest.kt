package com.tortugas12.carsim.rules

import io.gitlab.arturbosch.detekt.test.TestConfig
import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class CarSimRulesTest {
    @Test
    fun `a file at the limit passes and one line more fails`() {
        val rule = FileTooLong(TestConfig("maxLines" to "3"))
        assertEquals(0, rule.lint("val a = 1\nval b = 2\nval c = 3\n").size)
        assertEquals(1, rule.lint("val a = 1\nval b = 2\nval c = 3\nval d = 4\n").size)
    }

    @Test
    fun `android imports fail inside the physics and game modules`() {
        listOf("sim", "game", "game.race").forEach {
            val code = "package com.tortugas12.carsim.$it\nimport android.util.Log\nimport androidx.compose.ui.Modifier"
            assertEquals(it, 2, PlatformCodeInCore(TestConfig()).lint(code).size)
        }
    }

    @Test
    fun `android imports are fine elsewhere and lookalike names are fine anywhere`() {
        val app = "package com.tortugas12.carsim.app\nimport android.util.Log"
        val lookalike = "package com.tortugas12.carsim.sim\nimport androids.Dream"
        assertEquals(0, PlatformCodeInCore(TestConfig()).lint(app).size)
        assertEquals(0, PlatformCodeInCore(TestConfig()).lint(lookalike).size)
    }

    @Test
    fun `compose functions have their own limit`() {
        val rule = LongComposable(TestConfig("maxLines" to "4"))
        val body = "{\n    val a = 1\n    val b = 2\n    val c = 3\n}"
        assertEquals(1, rule.lint("@Composable\nfun Screen() $body").size)
        assertEquals(0, rule.lint("fun plain() $body").size)
        assertEquals(0, rule.lint("@Composable\nfun Screen() {\n    val a = 1\n}").size)
    }

    @Test
    fun `a suppression needs a reason`() {
        val bare = "@Suppress(\"MagicNumber\")\nval a = 42"
        val explained = "// Reason: a table of measured values.\n$bare"
        assertEquals(1, UnexplainedSuppression(TestConfig()).lint(bare).size)
        assertEquals(0, UnexplainedSuppression(TestConfig()).lint(explained).size)
    }
}
