package uz.ttpu.noteshilt.demo

import dagger.hilt.android.scopes.ActivityRetainedScoped
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject
import javax.inject.Singleton

// Q9: a chain of constructor injection. Creation order: C, B, A
class C @Inject constructor() {
    init { println("created C") }
}

class B @Inject constructor(c: C) {
    init { println("created B") }
}

class A @Inject constructor(b: B) {
    init { println("created A") }
}

// Q16: four classes that count how many times they are created
object Counter {
    val counts = mutableMapOf<String, Int>()
    fun add(name: String) {
        counts[name] = (counts[name] ?: 0) + 1
        println("$name created ${counts[name]} time(s)")
    }
}

class NoScope @Inject constructor() {
    init { Counter.add("NoScope") }
}

@Singleton
class SingletonThing @Inject constructor() {
    init { Counter.add("Singleton") }
}

@ActivityRetainedScoped
class RetainedThing @Inject constructor() {
    init { Counter.add("ActivityRetained") }
}

@ViewModelScoped
class VmThing @Inject constructor() {
    init { Counter.add("ViewModelScoped") }
}
