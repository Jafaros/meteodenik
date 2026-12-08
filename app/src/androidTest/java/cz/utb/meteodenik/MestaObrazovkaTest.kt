package cz.utb.meteodenik

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.doubleClick
import androidx.test.espresso.Espresso
import android.content.pm.ActivityInfo
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Before
import org.junit.Rule
import org.junit.runner.Description
import org.junit.rules.TestWatcher
import org.junit.Test

class MestaObrazovkaTest {
    @get:Rule(order = 0)
    val compose = createAndroidComposeRule<MainActivity>()

    // Každý test pracuje se svými řádky v databázi instrumentačního zařízení.
    private val mestaTestu = listOf("Brno test", "Kromeriz test", "Jihlava test", "Otrokovice test", "Praha test", "Ostrava test", "Olomouc test", "Liberec test")
    private var zakladniPocet = 0

    @get:Rule(order = 1)
    val odstranZaznamy = object : TestWatcher() {
        override fun finished(description: Description) {
            mestaTestu.forEach { nazev ->
                val seznam = compose.onNodeWithTag("mesta_seznam")
                val smazat = compose.onNodeWithContentDescription(
                    compose.activity.getString(R.string.mesto_smazat_popis, nazev)
                )
                if (runCatching { seznam.performScrollToNode(hasText(nazev)); smazat.fetchSemanticsNode() }.isSuccess) {
                    smazat.performClick()
                }
            }
        }
    }

    @Before
    fun zalozBrno() {
        compose.onNodeWithText(text(R.string.mesto_pole_label)).performTextReplacement("Brno test")
        compose.onNodeWithText(text(R.string.mesto_pridat)).performClick()
        compose.waitForIdle()
        val plural = compose.activity.resources
        zakladniPocet = (1..100).first { pocet ->
            val popis = plural.getQuantityString(R.plurals.mesta_pocet, pocet, pocet)
            compose.onAllNodesWithText(popis).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("mesta_seznam").performScrollToNode(hasText("Brno test"))
    }

    private fun text(id: Int) = compose.activity.getString(id)
    private fun pocet(pocet: Int) = compose.activity.resources
        .getQuantityString(R.plurals.mesta_pocet, pocet, pocet)

    @Test
    fun pridaniValidaceAMazani() {
        val pole = compose.onNodeWithText(text(R.string.mesto_pole_label))
        val pridat = compose.onNodeWithText(text(R.string.mesto_pridat))
        pridat.assertIsNotEnabled()
        pole.performTextReplacement("   ")
        pridat.assertIsNotEnabled()

        // Duplicitní název musí být odmítnut i s mezerami a jinou velikostí písmen.
        pole.performTextReplacement(" bRnO test ")
        pridat.performClick()
        compose.onNodeWithText(text(R.string.mesto_duplikat)).assertIsDisplayed()
        compose.onNodeWithText(pocet(zakladniPocet)).assertIsDisplayed()
        compose.onAllNodesWithText("Brno test").assertCountEquals(1)

        val novaMesta = listOf("Otrokovice test", "Praha test", "Ostrava test", "Olomouc test", "Liberec test")
        novaMesta.forEach { nazev ->
            pole.performTextReplacement(" $nazev ")
            compose.onNodeWithText(text(R.string.mesto_duplikat)).assertDoesNotExist()
            pridat.performClick()
            pridat.assertIsNotEnabled() // Úspěšné přidání zároveň vyprázdní pole.
        }
        compose.onNodeWithText(pocet(zakladniPocet + 5)).assertIsDisplayed()

        fun smazat(nazev: String) {
            compose.onNodeWithContentDescription(
                compose.activity.getString(R.string.mesto_smazat_popis, nazev)
            ).performScrollTo().performClick()
        }
        smazat("Otrokovice test")
        compose.onNodeWithText("Otrokovice test").assertDoesNotExist()
        compose.onNodeWithText(pocet(zakladniPocet + 4)).assertIsDisplayed()
        compose.onNodeWithText("Brno test").assertIsDisplayed()
        novaMesta.drop(1).forEach(::smazat)
        compose.onNodeWithText(pocet(zakladniPocet)).assertIsDisplayed()
    }

    @Test
    fun rozepsanyNazevPrezijeObnoveniAktivity() {
        compose.onNodeWithText(text(R.string.mesto_pole_label)).performTextReplacement("Rozepsano")
        InstrumentationRegistry.getInstrumentation().runOnMainSync { compose.activity.recreate() }
        compose.waitForIdle()
        compose.onNodeWithText("Rozepsano").assertIsDisplayed()
    }

    @Test
    fun pridaneMestoATextPrezijiSkutecnouRotaci() {
        compose.onNodeWithText(text(R.string.mesto_pole_label)).performTextReplacement("Kromeriz test")
        compose.onNodeWithText(text(R.string.mesto_pridat)).performClick()
        compose.onNodeWithText(text(R.string.mesto_pole_label)).performTextReplacement("Rozepsano")
        val puvodniAktivita = compose.activity
        compose.activityRule.scenario.onActivity { activity ->
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        compose.waitUntil(10_000) { compose.activity !== puvodniAktivita }
        compose.waitForIdle()
        compose.onNodeWithText("Rozepsano").assertIsDisplayed()
        compose.onNodeWithTag("mesta_seznam").performScrollToNode(hasText("Kromeriz test"))
        compose.onNodeWithText("Kromeriz test").assertIsDisplayed()
        compose.onNodeWithText(pocet(zakladniPocet + 1)).assertIsDisplayed()
        compose.onNodeWithContentDescription(
            compose.activity.getString(R.string.mesto_smazat_popis, "Kromeriz test")
        ).performClick()
        compose.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    @Test
    fun autorOtevreVizitku() {
        compose.onNodeWithText(text(R.string.vizitka_otevrit)).performClick()
        compose.onNodeWithText(text(R.string.vizitka_jmeno)).assertIsDisplayed()
        compose.onNodeWithContentDescription(
            compose.activity.getString(R.string.vizitka_email_popis, text(R.string.vizitka_email))
        ).assertIsDisplayed()
    }

    @Test
    fun detailBrnaPrezijeRotaciAZpetObnoviSeznam() {
        compose.onNodeWithText(text(R.string.mesto_pole_label)).performTextReplacement("Koncept")
        compose.onNodeWithText("Brno test").performClick()
        compose.onNodeWithText(text(R.string.zpet)).assertIsDisplayed()
        compose.onNodeWithText("Brno test").assertIsDisplayed()
        val puvodniAktivita = compose.activity
        compose.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        compose.waitUntil(10_000) { compose.activity !== puvodniAktivita }
        compose.waitForIdle()
        compose.onNodeWithText("Brno test").assertIsDisplayed()
        compose.onNodeWithText(text(R.string.zpet)).performClick()
        compose.onNodeWithText(text(R.string.mesta_titulek)).assertIsDisplayed()
        compose.onNodeWithText("Koncept").assertIsDisplayed()
        compose.onNodeWithText("Brno test").assertIsDisplayed()
        compose.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    @Test
    fun dvojklikNevloziDvaDetailyASystemoveZpetVratiSeznam() {
        compose.onNodeWithText("Brno test").performTouchInput { doubleClick() }
        compose.onNodeWithText(text(R.string.zpet)).assertIsDisplayed()
        Espresso.pressBack()
        compose.onNodeWithText(text(R.string.mesta_titulek)).assertIsDisplayed()
        compose.onNodeWithText(pocet(zakladniPocet)).assertIsDisplayed()
    }

    @Test
    fun detailNovehoMestaPouzivaStejnyZdrojJakoSeznam() {
        compose.onNodeWithText(text(R.string.mesto_pole_label)).performTextReplacement("Jihlava test")
        compose.onNodeWithText(text(R.string.mesto_pridat)).performClick()
        compose.onNodeWithTag("mesta_seznam").performScrollToNode(hasText("Jihlava test"))
        compose.onNodeWithText("Jihlava test").performClick()
        compose.onNodeWithText("Jihlava test").assertIsDisplayed()
        compose.onNodeWithText(text(R.string.mesto_teplota_neznama)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.zpet)).performClick()
        compose.onNodeWithContentDescription(
            compose.activity.getString(R.string.mesto_smazat_popis, "Jihlava test")
        ).performScrollTo().performClick()
    }
}
