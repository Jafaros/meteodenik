package cz.utb.meteodenik

import androidx.lifecycle.ViewModelStore
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.ui.mesta.MestaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MestaViewModelTest {
    @Test
    fun zmenaDatANastaveniSeProjeviBezDalsiObnovy() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repository = FakeMeteoRepository()
            val vm = MestaViewModel(repository, FakeNastaveni())
            store.put("mesta", vm)
            val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
            runCurrent()

            val radek = MestoSPocasim(Mesto(1, "Zlín"), null)
            repository.mesta.value = listOf(radek)
            vm.prepniJednotku()
            runCurrent()

            assertEquals(listOf(radek), vm.uiState.value.mesta)
            assertEquals(JednotkaTeploty.FAHRENHEIT, vm.uiState.value.jednotka)
            assertEquals(1, repository.pocetObnov)
            collector.cancel()
        } finally {
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }
}
