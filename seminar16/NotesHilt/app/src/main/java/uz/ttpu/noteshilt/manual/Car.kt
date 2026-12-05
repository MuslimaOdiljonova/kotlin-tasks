package uz.ttpu.noteshilt.manual

// Q1: the same car written in two ways
interface Engine {
    fun start(): Boolean
}

class PetrolEngine : Engine {
    override fun start() = true
}

// Creates its own engine: a test can not give it a broken one
class HardCar {
    private val engine = PetrolEngine()
    fun drive(): String = if (engine.start()) "Driving" else "Engine broken"
}

// Receives the engine: a test can pass a fake
class Car(private val engine: Engine) {
    fun drive(): String = if (engine.start()) "Driving" else "Engine broken"
}
