package cz.utb.meteodenik

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import cz.utb.meteodenik.ui.detail.DetailObsah
import cz.utb.meteodenik.ui.detail.DetailUiState
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DetailObsahTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun neexistujiciIdZobraziChybuAStaleUmozniZpet() {
        val stav = DetailUiState()
        var zpet = false
        compose.setContent {
            MeteoDenikTheme { DetailObsah(stav, onZpet = { zpet = true }) }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.onNodeWithText(context.getString(R.string.mesto_nezname)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.zpet)).performClick()
        assertTrue(zpet)
    }

}
