package uz.ttpu.noteshilt

import org.junit.Assert.assertEquals
import org.junit.Test
import uz.ttpu.noteshilt.manual.Car
import uz.ttpu.noteshilt.manual.Engine
import uz.ttpu.noteshilt.manual.HardCar

class FakeEngine(private val works: Boolean) : Engine {
    override fun start() = works
}

class CarTest {

    @Test
    fun hardCarCanOnlyBeTestedWithAWorkingEngine() {
        // No way to give HardCar a broken engine
        assertEquals("Driving", HardCar().drive())
    }

    @Test
    fun carWithBrokenEngine() {
        assertEquals("Engine broken", Car(FakeEngine(works = false)).drive())
    }

    @Test
    fun carWithWorkingEngine() {
        assertEquals("Driving", Car(FakeEngine(works = true)).drive())
    }
}
